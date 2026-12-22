package net.gobies.apothecary.network;

import net.gobies.apothecary.Apothecary;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Apothecary.MOD_ID)
public class PacketHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static PayloadRegistrar INSTANCE;

    @SubscribeEvent
    public static void registerMessages(RegisterPayloadHandlersEvent event) {
        INSTANCE = event.registrar(PROTOCOL_VERSION);
        INSTANCE.playToClient(DamageNumberPacket.TYPE, DamageNumberPacket.STREAM_CODEC, DamageNumberPacket::handle);
    }

    public static void sendNear(CustomPacketPayload message, ServerLevel level, double x, double y, double z, double range) {
        PacketDistributor.sendToPlayersNear(level, null, x, y, z, range, message);
    }
}