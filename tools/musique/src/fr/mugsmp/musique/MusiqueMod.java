package fr.mugsmp.musique;

import gg.moonflower.etched.api.sound.download.SoundSourceManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod("mugsmp_musique")
public final class MusiqueMod {
    public MusiqueMod(IEventBus bus) {
        bus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(() -> SoundSourceManager.registerSource(new SourceYoutube())));
    }
}
