package mrthomas20121.thermalweaponry.init;

import mrthomas20121.thermalweaponry.TinkersWeaponry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import modernmods.modernfoundry.common.TinkerEffect;

public class TinkersWeaponryEffects {

    public static DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, TinkersWeaponry.MOD_ID);

    public static final DeferredHolder<MobEffect, TinkerEffect> bashing = MOB_EFFECTS.register("bashing", () -> new TinkerEffect(MobEffectCategory.NEUTRAL, 0x0EA7A5, true));
}
