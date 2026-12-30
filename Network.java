package com.arcanescience;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Network {
    public record Sync(PsionData data) implements CustomPacketPayload {
        public static final Type<Sync> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(ArcaneScience.MODID, "sync"));
        public static final StreamCodec<ByteBuf, Sync> STREAM_CODEC =
                ByteBufCodecs.fromCodec(PsionData.CODEC).map(Sync::new, Sync::data);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Sync.TYPE, Sync.STREAM_CODEC,
                (payload, context) -> context.player().setData(ModContent.PSION.get(), payload.data()));
    }

    public static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new Sync(player.getData(ModContent.PSION.get()).copy()));
    }
}
