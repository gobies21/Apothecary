package net.gobies.apothecary.network;

import net.gobies.apothecary.config.ClientConfig;
import net.gobies.apothecary.particle.DamageNumberParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record DamageNumberPacket(int entityId, float amount, int typeId) {

    public static void encode(DamageNumberPacket msg, FriendlyByteBuf buffer) {
        buffer.writeVarInt(msg.entityId);
        buffer.writeFloat(msg.amount);
        buffer.writeVarInt(msg.typeId);
    }

    public static DamageNumberPacket decode(FriendlyByteBuf buffer) {
        return new DamageNumberPacket(buffer.readVarInt(), buffer.readFloat(), buffer.readVarInt());
    }

    public static void handle(DamageNumberPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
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