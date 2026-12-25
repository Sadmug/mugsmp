package fr.mugsmp.musique;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** Lecture minimale du MP4 fragmenté de SoundCloud (une seule piste AAC). */
final class Mp4 {
    private static final int[] FREQUENCES = {96000, 88200, 64000, 48000, 44100, 32000, 24000, 22050, 16000, 12000, 11025, 8000, 7350};

    private Mp4() {}

    /** Type d'AAC, fréquence et nombre de canaux. */
    static int[] reglages(byte[] entete) throws IOException {
        for (int i = 4; i + 8 < entete.length; i++) {
            if (entete[i] != 'e' || entete[i + 1] != 's' || entete[i + 2] != 'd' || entete[i + 3] != 's') continue;
            ByteBuffer b = ByteBuffer.wrap(entete, i + 8, entete.length - i - 8);
            try {
                while (b.remaining() > 2) {
                    int tag = b.get() & 255, n = 0, o;
                    do { o = b.get() & 255; n = n << 7 | o & 127; } while ((o & 128) != 0);
                    if (tag == 3) { b.getShort(); if (b.get() != 0) break; }
                    else if (tag == 4) b.position(b.position() + 13);
                    else if (tag == 5) {
                        int v = (b.get() & 255) << 8 | b.get() & 255, type = v >> 11, f = v >> 7 & 15, c = v >> 3 & 15;
                        if (type != 2 || f >= FREQUENCES.length || c < 1 || c > 2) throw new IOException("Son AAC non pris en charge");
                        return new int[] {type, FREQUENCES[f], c};
                    } else b.position(b.position() + n);
                }
            } catch (java.nio.BufferUnderflowException | IllegalArgumentException e) {
                break;
            }
        }
        throw new IOException("En-tête MP4 illisible");
    }

    /** Découpe un segment en trames AAC. */
    static List<byte[]> trames(byte[] segment) throws IOException {
        List<byte[]> l = new ArrayList<>();
        List<Integer> tailles = new ArrayList<>();
        try {
            boites(ByteBuffer.wrap(segment), new int[1], tailles, l);
        } catch (java.nio.BufferUnderflowException | IllegalArgumentException | IndexOutOfBoundsException | NegativeArraySizeException e) {
            throw new IOException("Segment MP4 abîmé", e);
        }
        return l;
    }

    private static void boites(ByteBuffer b, int[] defaut, List<Integer> tailles, List<byte[]> sortie) throws IOException {
        while (b.remaining() >= 8) {
            int debut = b.position();
            long n = b.getInt() & 0xffffffffL;
            int type = b.getInt();
            if (n == 1) n = b.getLong();
            if (n == 0) n = b.limit() - debut;
            if (n < b.position() - debut || debut + n > b.limit()) throw new IOException("Boîte MP4 abîmée");
            ByteBuffer c = b.duplicate();
            c.limit((int) (debut + n));
            switch (type) {
                case 0x6d6f6f66 -> { tailles.clear(); boites(c, defaut, tailles, sortie); }   // moof
                case 0x74726166 -> boites(c, defaut, tailles, sortie);                        // traf
                case 0x74666864 -> {                                                          // tfhd
                    int d = c.getInt();
                    c.getInt();
                    if ((d & 1) != 0) c.getLong();
                    if ((d & 2) != 0) c.getInt();
                    if ((d & 8) != 0) c.getInt();
                    if ((d & 16) != 0) defaut[0] = c.getInt();
                }
                case 0x7472756e -> {                                                          // trun
                    int d = c.getInt(), nb = c.getInt();
                    if ((d & 1) != 0) c.getInt();
                    if ((d & 4) != 0) c.getInt();
                    for (int i = 0; i < nb; i++) {
                        if ((d & 0x100) != 0) c.getInt();
                        tailles.add((d & 0x200) != 0 ? c.getInt() : defaut[0]);
                        if ((d & 0x400) != 0) c.getInt();
                        if ((d & 0x800) != 0) c.getInt();
                    }
                }
                case 0x6d646174 -> {                                                          // mdat
                    for (int t : tailles) {
                        if (t < 0 || t > c.remaining()) throw new IOException("Trame AAC abîmée");
                        byte[] x = new byte[t];
                        c.get(x);
                        sortie.add(x);
                    }
                    tailles.clear();
                }
                default -> { }
            }
            b.position((int) (debut + n));
        }
    }
}
