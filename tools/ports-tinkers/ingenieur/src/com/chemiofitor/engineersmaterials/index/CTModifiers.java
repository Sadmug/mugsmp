package com.chemiofitor.engineersmaterials.index;

import modernmods.modernfoundry.TConstruct;
import com.chemiofitor.engineersmaterials.EngineersMaterials;
import com.chemiofitor.engineersmaterials.common.modifier.*;
import modernmods.modernfoundry.library.modifiers.Modifier;
import modernmods.modernfoundry.library.modifiers.ModifierId;
import modernmods.modernfoundry.library.modifiers.util.ModifierDeferredRegister;
import modernmods.modernfoundry.library.modifiers.util.StaticModifier;

import java.util.function.Supplier;

public enum CTModifiers {

    PNEUMATIC_BOOST("pneumatic_boost", PneumaticBoostModifier::new),
    DIVING_MASK("diving_mask", modernmods.modernfoundry.library.modifiers.impl.NoLevelsModifier::new),
    BACKTANK_MOUNT("backtank_mount"),
    GOGGLES("goggles", GogglesModifier::new),
    WRENCH("wrench", WrenchModifier::new),
    EXTENDO("extendo"),
    DIVING_WEIGHTS("diving_weights", DivingWeightsModifier::new),
    AUTOCRUSH("autocrush", AutoCrushModifier::new),
    ;
    public final ModifierId id;
    public final StaticModifier<? extends Modifier> modifier;

    CTModifiers(String id) {
        this.id = new ModifierId(EngineersMaterials.MODID, id);
        this.modifier = new StaticModifier<>(this.id);
    }

    CTModifiers(String id, Supplier<Modifier> modifier) {
        this.id = new ModifierId(EngineersMaterials.MODID, id);
        this.modifier = Registry.MODIFIERS.register(id, modifier);
    }

    private static class Registry {
        private static final ModifierDeferredRegister MODIFIERS = ModifierDeferredRegister.create(EngineersMaterials.MODID);
    }

    /** Le port envoie ModifierRegistrationEvent sur son propre bus, pas sur le nôtre. */
    public static void register() {
        Registry.MODIFIERS.register(TConstruct.getModBus());
    }
}
