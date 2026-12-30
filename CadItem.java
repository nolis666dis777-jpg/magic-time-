package com.arcanescience.item;

import com.arcanescience.ModContent;
import com.arcanescience.Network;
import com.arcanescience.PsionData;
import com.arcanescience.Spell;
import com.arcanescience.SpellCaster;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Casting Assistant Device. Hold use to load the activation sequence; the spell fires when it
 * finishes. Sneak-use switches to the next spell.
 */
public class CadItem extends Item {
    public CadItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        PsionData data = player.getData(ModContent.PSION.get());

        if (player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer serverPlayer) {
                data.selectNext();
                Spell selected = data.selectedSpell();
                player.displayClientMessage(selected == null
                        ? Component.translatable("message.arcanescience.no_spells")
                        : Component.translatable(selected.translationKey()), true);
                Network.sync(serverPlayer);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        Spell spell = data.selectedSpell();
        if (spell == null || data.psions() < spell.cost) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable(spell == null
                        ? "message.arcanescience.no_spells"
                        : "message.arcanescience.no_psions"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        if (entity instanceof Player player) {
            Spell spell = player.getData(ModContent.PSION.get()).selectedSpell();
            if (spell != null) return spell.activationTicks;
        }
        return 20;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel server) || remaining % 3 != 0) return;
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8 + remaining * 0.1;
            server.sendParticles(ParticleTypes.ENCHANT, entity.getX() + Math.cos(angle), entity.getY() + 0.2,
                    entity.getZ() + Math.sin(angle), 1, 0, 0, 0, 0);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            PsionData data = player.getData(ModContent.PSION.get());
            Spell spell = data.selectedSpell();
            if (spell != null && data.psions() >= spell.cost) {
                if (SpellCaster.cast(spell, player.serverLevel(), player)) {
                    data.spend(spell.cost);
                    player.getCooldowns().addCooldown(this, spell.cooldownTicks);
                    level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                            SoundSource.PLAYERS, 1.0F, 1.2F);
                    Network.sync(player);
                } else {
                    player.displayClientMessage(Component.translatable("message.arcanescience.fizzle"), true);
                }
            }
        }
        return stack;
    }
}
