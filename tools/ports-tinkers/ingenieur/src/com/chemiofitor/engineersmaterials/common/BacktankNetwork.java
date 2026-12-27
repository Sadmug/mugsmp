package com.chemiofitor.engineersmaterials.common;

import com.chemiofitor.engineersmaterials.EngineersMaterials;
import com.chemiofitor.engineersmaterials.index.CTModifiers;
import modernmods.modernfoundry.library.tools.capability.inventory.ToolInventoryCapability;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class BacktankNetwork {
    private record OpenMount() implements CustomPacketPayload {
        static final Type<OpenMount> TYPE = new Type<>(EngineersMaterials.location("backtank"));
        static final StreamCodec<RegistryFriendlyByteBuf, OpenMount> CODEC = StreamCodec.unit(new OpenMount());

        @Override
        public Type<OpenMount> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(OpenMount.TYPE, OpenMount.CODEC, (message, context) -> open(context.player()));
    }

    public static void requestOpen() {
        PacketDistributor.sendToServer(new OpenMount());
    }

    private static void open(Player player) {
        if (!player.isAlive() || player.isSpectator() || player.containerMenu != player.inventoryMenu) return;
        var chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!DivingEquipment.active(chest, CTModifiers.BACKTANK_MOUNT.id)) return;
        var tool = ToolStack.from(chest);
        if (DivingEquipment.mountSlot(tool) >= 0) {
            ToolInventoryCapability.tryOpenContainer(chest, tool, player, EquipmentSlot.CHEST);
        }
    }
}
