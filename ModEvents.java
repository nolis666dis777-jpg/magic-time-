package com.arcanescience;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class ModEvents {
    /** The dream: the first full sleep while carrying a psion shard. */
    public static void onWakeUp(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isSleepingLongEnough()) return;
        PsionData data = player.getData(ModContent.PSION.get());
        if (data.dreamed() || player.getInventory().countItem(ModContent.PSION_SHARD.get()) == 0) return;

        data.setDreamed();
        DreamJournal.give(player);
        player.sendSystemMessage(Component.translatable("message.arcanescience.dream"));
        Network.sync(player);
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 0) return;
        PsionData data = player.getData(ModContent.PSION.get());
        if (data.psions() < data.maxPsions()) {
            data.regenerate(2);
            Network.sync(player);
        }
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event);
    }

    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event);
    }

    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event);
    }

    private static void sync(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Network.sync(player);
    }
}
