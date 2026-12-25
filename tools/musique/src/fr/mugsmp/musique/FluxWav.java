package fr.mugsmp.musique;

import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import com.google.gson.JsonObject;
import com.sedmelluq.discord.lavaplayer.natives.aac.AacDecoder;

/**
 * Télécharge le morceau par bouts de dix secondes et le rend en WAV, qu'Etched sait lire.
 * Si le réseau traîne, on joue du silence : bloquer ici gèlerait tous les sons du jeu.
 */
public final class FluxWav extends InputStream {
    private static final int AVANCE = 4;

    private final JsonObject piste;
    private final Proxy proxy;
    private final Executor fils;
    private final CompletableFuture<byte[]>[] bouts;
    private volatile List<String> adresses;
    private final AacDecoder decodeur = new AacDecoder();
    private final int canaux;
    private final ShortBuffer pcm;

    private byte[] sortie;
    private int lu, bout, trame;
    private List<byte[]> trames = List.of();
    private boolean ferme;

    @SuppressWarnings("unchecked")
    public FluxWav(JsonObject piste, Proxy proxy, Executor fils) throws IOException {
        this.piste = piste;
        this.proxy = proxy;
        this.fils = fils;
        try {
            adresses = ApiSoundCloud.segments(piste, proxy);
            bouts = new CompletableFuture[adresses.size() - 1];
            int[] r = Mp4.reglages(ApiSoundCloud.octets(adresses.get(0), proxy));
            canaux = r[2];
            if (decodeur.configure(r[0], r[1], r[2]) != 0) throw new IOException("Le décodeur refuse ce son");
            prevoir();
            trames = Mp4.trames(attendre(bouts[0]));
            bout = 1;
            // Le décodeur annonce la taille exacte de ses trames : le tampon doit faire cette taille, pas plus.
            AacDecoder.StreamInfo info = null;
            while (info == null && trame < trames.size()) {
                donner(trames.get(trame++));
                info = decodeur.resolveStreamInfo();
            }
            if (info == null || info.channels != canaux) throw new IOException("Son AAC illisible");
            pcm = ByteBuffer.allocateDirect(info.frameSize * canaux * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
            decodeur.decode(pcm, false);
            sortie = entete(info.sampleRate, canaux, Math.max(ApiSoundCloud.nombre(piste, "duration"), bouts.length * 10_000L) + 2000);
        } catch (IOException | RuntimeException | Error e) {
            decodeur.close();
            throw e;
        }
    }

    private static byte[] attendre(CompletableFuture<byte[]> f) throws IOException {
        try {
            return f.join();
        } catch (java.util.concurrent.CompletionException e) {
            throw new IOException("Téléchargement impossible", e.getCause());
        }
    }

    private static byte[] entete(int frequence, int canaux, long ms) {
        int trame = canaux * 2;
        int taille = (int) Math.min(ms * frequence / 1000 * trame, 0x7fffff00L);
        taille -= taille % trame;
        return ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
                .put("RIFF".getBytes()).putInt(taille + 36).put("WAVEfmt ".getBytes()).putInt(16)
                .putShort((short) 1).putShort((short) canaux).putInt(frequence).putInt(frequence * trame)
                .putShort((short) trame).putShort((short) 16).put("data".getBytes()).putInt(taille).array();
    }

    private void prevoir() {
        for (int i = bout; i < Math.min(bouts.length, bout + AVANCE); i++) {
            if (bouts[i] == null) {
                int n = i;
                bouts[i] = CompletableFuture.supplyAsync(() -> telecharger(n), fils);
            }
        }
    }

    private byte[] telecharger(int n) {
        for (int essai = 0; ; essai++) {
            List<String> l = adresses;
            try {
                return ApiSoundCloud.octets(l.get(n + 1), proxy);
            } catch (IOException e) {
                if (essai >= 2) throw new java.util.concurrent.CompletionException(e);
                try {
                    // Les adresses expirent pendant les longs morceaux : on en redemande.
                    if (e instanceof ApiSoundCloud.Refus) {
                        List<String> neuf = ApiSoundCloud.segments(piste, proxy);
                        if (neuf.size() == l.size()) adresses = neuf;
                    }
                } catch (IOException ignore) {
                    // L'essai suivant dira si c'est définitif.
                }
            }
        }
    }

    private void donner(byte[] t) {
        ByteBuffer in = ByteBuffer.allocateDirect(t.length);
        in.put(t).flip();
        decodeur.fill(in);
    }

    /** Prépare la suite du son ; false à la fin du morceau. */
    private boolean suite() throws IOException {
        while (true) {
            if (trame < trames.size()) {
                donner(trames.get(trame++));
                pcm.clear();
                if (!decodeur.decode(pcm, false)) continue;
                pcm.clear();
                sortie = new byte[pcm.remaining() * 2];
                ByteBuffer.wrap(sortie).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm);
                lu = 0;
                return true;
            }
            if (bout >= bouts.length) return false;
            prevoir();
            if (!bouts[bout].isDone()) {
                sortie = new byte[4096 * canaux];
                lu = 0;
                return true;
            }
            trames = Mp4.trames(attendre(bouts[bout]));
            bouts[bout++] = CompletableFuture.completedFuture(null);
            trame = 0;
        }
    }

    @Override
    public synchronized int read(byte[] b, int off, int len) throws IOException {
        if (ferme) return -1;
        if (len == 0) return 0;
        if (lu >= sortie.length && !suite()) return -1;
        int n = Math.min(len, sortie.length - lu);
        System.arraycopy(sortie, lu, b, off, n);
        lu += n;
        return n;
    }

    @Override
    public int read() throws IOException {
        byte[] b = new byte[1];
        return read(b, 0, 1) < 0 ? -1 : b[0] & 255;
    }

    @Override
    public synchronized void close() {
        if (ferme) return;
        ferme = true;
        decodeur.close();
        for (var f : bouts) if (f != null) f.cancel(false);
    }
}
