package mrthomas20121.thermalweaponry.util;

import modernmods.hilt.data.predicate.entity.LivingEntityPredicate;

public class TinkersWeaponryEntityPredicate {

    public static LivingEntityPredicate HAS_ARMOR = LivingEntityPredicate.simple(entity -> entity.getArmorValue() > 0);
}
