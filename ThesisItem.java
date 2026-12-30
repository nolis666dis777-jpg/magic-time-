package com.arcanescience.item;

import com.arcanescience.Discipline;
import com.arcanescience.ModContent;
import com.arcanescience.Network;
import com.arcanescience.PsionData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Reading a thesis teaches one discipline. */
public class ThesisItem extends Item {
    private final Discipline discipline;

    public ThesisItem(Discipline discipline, Properties properties) {
        super(properties);
        this.discipline = discipline;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }
        PsionData data = player.getData(ModContent.PSION.get());
        if (!data.dreamed()) {
            player.displayClientMessage(Component.translatable("message.arcanescience.gibberish"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (data.knows(discipline)) {
            player.displayClientMessage(Component.translatable("message.arcanescience.already_known"), true);
            return InteractionResultHolder.fail(stack);
        }
        data.learn(discipline);
        stack.consume(1, player);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.4F);
        player.displayClientMessage(Component.translatable("message.arcanescience.learned",
                Component.translatable(discipline.translationKey())), true);
        Network.sync(serverPlayer);
        return InteractionResultHolder.consume(stack);
    }
}
