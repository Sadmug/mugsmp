package mrthomas20121.thermalweaponry.util;

import mrthomas20121.thermalweaponry.init.TinkersWeaponryEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import modernmods.hilt.data.loadable.primitive.IntLoadable;
import modernmods.hilt.data.loadable.record.RecordLoadable;
import modernmods.modernfoundry.library.json.LevelingValue;
import modernmods.modernfoundry.library.modifiers.ModifierEntry;
import modernmods.modernfoundry.library.modifiers.ModifierHooks;
import modernmods.modernfoundry.library.modifiers.hook.combat.MeleeDamageModifierHook;
import modernmods.modernfoundry.library.modifiers.hook.combat.MeleeHitModifierHook;
import modernmods.modernfoundry.library.modifiers.modules.ModifierModule;
import modernmods.modernfoundry.library.module.HookProvider;
import modernmods.modernfoundry.library.module.ModuleHook;
import modernmods.modernfoundry.library.tools.context.ToolAttackContext;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;

import java.util.List;

/**
 * Bashing module, the more you hit an entity, the more damage you do
 * @param boost bonus de dégâts par coup enchaîné
 * @param effectDuration the duration of the effect, default: 80
 * @param maxEffectLevel the max level reached, default: 8
 */
public record BashingModule(LevelingValue boost, int effectDuration, int maxEffectLevel) implements ModifierModule, MeleeDamageModifierHook, MeleeHitModifierHook {

    private static final List<ModuleHook<?>> HOOKS = HookProvider.<BashingModule>defaultHooks(ModifierHooks.MELEE_DAMAGE, ModifierHooks.MELEE_HIT);

    public static final RecordLoadable<BashingModule> LOADER = RecordLoadable.create(
            LevelingValue.LOADABLE.defaultField("boost", LevelingValue.eachLevel(0.08f), false, BashingModule::boost),
            IntLoadable.FROM_ZERO.requiredField("effectDuration", BashingModule::effectDuration),
            IntLoadable.FROM_ZERO.requiredField("maxEffectLevel", BashingModule::maxEffectLevel), BashingModule::new);

    @Override
    public RecordLoadable<? extends ModifierModule> getLoader() {
        return LOADER;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return HOOKS;
    }

    // L'original multipliait les dégâts par 0 au deuxième coup puis jusqu'à 10 :
    // ici, chaque coup enchaîné ajoute « boost » aux dégâts, jusqu'à maxEffectLevel coups.
    private static int coups(Player player) {
        MobEffectInstance instance = player.getEffect(TinkersWeaponryEffects.bashing);
        return instance == null ? 0 : instance.getAmplifier() + 1;
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        Player player = context.getPlayerAttacker();
        return player == null ? damage : damage * (1 + boost.compute(Math.min(coups(player), maxEffectLevel)));
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        Player player = context.getPlayerAttacker();
        if (player != null && !context.isExtraAttack()) {
            int coups = Math.min(coups(player) + 1, maxEffectLevel);
            player.addEffect(new MobEffectInstance(TinkersWeaponryEffects.bashing, effectDuration, coups - 1, false, false));
        }
    }
}
