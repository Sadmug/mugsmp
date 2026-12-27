package com.chemiofitor.engineersmaterials.common.modifier;

import com.chemiofitor.engineersmaterials.common.CompressedAir;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import modernmods.modernfoundry.library.json.predicate.tool.HasModifierPredicate;
import modernmods.modernfoundry.library.json.predicate.tool.ToolContextPredicate;
import modernmods.modernfoundry.library.modifiers.modules.build.ModifierRequirementsModule;
import com.chemiofitor.engineersmaterials.index.CTModifiers;
import java.util.List;
import modernmods.modernfoundry.library.modifiers.ModifierEntry;
import modernmods.modernfoundry.tools.entity.ModifiableArrow;
import modernmods.modernfoundry.library.modifiers.ModifierHooks;
import modernmods.modernfoundry.library.modifiers.entity.ProjectileWithKnockback;
import modernmods.modernfoundry.library.modifiers.hook.ranged.ProjectileLaunchModifierHook;
import modernmods.modernfoundry.library.modifiers.hook.special.sling.SlingForceModifierHook;
import modernmods.modernfoundry.library.modifiers.hook.special.sling.SlingLaunchModifierHook;
import modernmods.modernfoundry.library.modifiers.impl.NoLevelsModifier;
import modernmods.modernfoundry.library.module.ModuleHookMap;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;
import modernmods.modernfoundry.library.tools.nbt.ModDataNBT;
import modernmods.modernfoundry.tools.data.ModifierIds;

import javax.annotation.Nullable;

public class PneumaticBoostModifier extends NoLevelsModifier implements SlingForceModifierHook,
        SlingLaunchModifierHook, ProjectileLaunchModifierHook.NoShooter {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hooks) {
        hooks.addModule(ModifierRequirementsModule.builder()
                .modifierKey(CTModifiers.PNEUMATIC_BOOST.id)
                .requirement(ToolContextPredicate.LOADER.or(List.of(
                        HasModifierPredicate.hasModifier(ModifierIds.flinging, 1),
                        HasModifierPredicate.hasModifier(ModifierIds.springing, 1),
                        HasModifierPredicate.hasModifier(ModifierIds.bonking, 1),
                        HasModifierPredicate.hasModifier(ModifierIds.punch, 1))))
                .build());
        hooks.addHook(this, ModifierHooks.SLING_FORCE);
        hooks.addHook(this, ModifierHooks.SLING_LAUNCH);
        hooks.addHook(this, ModifierHooks.PROJECTILE_LAUNCH);
    }

    @Override
    public int getPriority() {
        return DEFAULT_PRIORITY - 10; // Punch sets the base knockback first.
    }

    private static int cost(ModifierEntry source) {
        var id = source.getId();
        if (ModifierIds.bonking.equals(id)) return 8;
        if (ModifierIds.flinging.equals(id) || ModifierIds.springing.equals(id)) return 5;
        return 0;
    }

    @Override
    public float modifySlingForce(IToolStackView tool, ModifierEntry modifier, LivingEntity holder,
                                  LivingEntity target, ModifierEntry source, float force, float multiplier) {
        int cost = cost(source);
        if (force <= 0 || !CompressedAir.available(holder, cost)) return force;
        return force * (ModifierIds.bonking.equals(source.getId()) ? 1.5f : 1.3f);
    }

    @Override
    public void afterSlingLaunch(IToolStackView tool, ModifierEntry modifier, LivingEntity holder,
                                 LivingEntity target, ModifierEntry source, float force, float multiplier, Vec3 angle) {
        if (force > 0) CompressedAir.spend(holder, cost(source));
    }

    @Override
    public void onProjectileShoot(IToolStackView tool, ModifierEntry modifier, @Nullable LivingEntity shooter,
                                  ItemStack ammo, Projectile projectile, @Nullable AbstractArrow arrow,
                                  ModDataNBT data, boolean primary) {
        if (!primary || shooter == null || tool.getModifier(ModifierIds.punch).getLevel() <= 0) return;
        if (!(projectile instanceof ModifiableArrow) && !(projectile instanceof ProjectileWithKnockback)) return;
        if (!CompressedAir.spend(shooter, 3)) return;
        // Même calcul que l'amélioration Punch du port, avec un niveau de plus.
        if (projectile instanceof ModifiableArrow modifiable) {
            modifiable.setKnockback(tool.getModifier(ModifierIds.punch).getLevel() + 1);
        } else {
            ((ProjectileWithKnockback) projectile).addKnockback(1);
        }
    }
}
