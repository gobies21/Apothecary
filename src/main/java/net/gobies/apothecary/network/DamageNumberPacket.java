package net.gobies.apothecary.network;

import net.gobies.apothecary.Apothecary;
import net.gobies.apothecary.config.ClientConfig;
import net.gobies.apothecary.particle.DamageNumberParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record DamageNumberPacket(int entityId, float amount, int typeId) implements CustomPacketPayload {
    public static final Type<DamageNumberPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "damage"));
    public static final StreamCodec<FriendlyByteBuf, DamageNumberPacket> STREAM_CODEC = StreamCodec.ofMember(DamageNumberPacket::encode, DamageNumberPacket::decode);

    public static void encode(DamageNumberPacket msg, FriendlyByteBuf buffer) {
        buffer.writeVarInt(msg.entityId);
        buffer.writeFloat(msg.amount);
        buffer.writeVarInt(msg.typeId);
    }

    public static DamageNumberPacket decode(FriendlyByteBuf buffer) {
        return new DamageNumberPacket(buffer.readVarInt(), buffer.readFloat(), buffer.readVarInt());
    }

    public static void handle(DamageNumberPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> handleClient(msg));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void handleClient(DamageNumberPacket msg) {
        if (!ClientConfig.ENABLE_DAMAGE_NUMBERS.get()) return;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;

        if (mc.player != null && mc.options.getCameraType().isFirstPerson() && msg.entityId == mc.player.getId()) {
            return;
        }

        if (DamageNumberParticle.merge(msg.entityId, msg.amount, msg.typeId)) return;

        Entity target = level.getEntity(msg.entityId);
        if (target == null) return;

        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.75;
        double z = target.getZ();
        mc.particleEngine.add(new DamageNumberParticle(level, x, y, z, msg.entityId, target.getBbWidth(), msg.amount, msg.typeId));
    }
}