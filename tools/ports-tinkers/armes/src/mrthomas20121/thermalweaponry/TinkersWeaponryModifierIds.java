package mrthomas20121.thermalweaponry;

import modernmods.modernfoundry.library.modifiers.ModifierId;

public class TinkersWeaponryModifierIds {

    public static ModifierId LENGTHY = create("lengthy");
    public static ModifierId BASHING = create("bashing");

    public static ModifierId create(String name) {
        return new ModifierId(TinkersWeaponry.MOD_ID, name);
    }
}
