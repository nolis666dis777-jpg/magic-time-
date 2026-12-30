package com.arcanescience;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

/** What each spell does. Every method returns false if there was nothing to act on. */
public final class SpellCaster {
    private static final double RANGE = 20;

    /** Deliberately limited to cheap materials so nothing valuable can be created. */
    private static final Map<Block, Block> TRANSMUTATIONS = Map.of(
            Blocks.COBBLESTONE, Blocks.GRAVEL,
            Blocks.GRAVEL, Blocks.SAND,
            Blocks.SAND, Blocks.CLAY,
            Blocks.STONE, Blocks.ANDESITE,
            Blocks.COBBLED_DEEPSLATE, Blocks.TUFF,
            Blocks.DIRT, Blocks.MUD);

    public static boolean cast(Spell spell, ServerLevel level, ServerPlayer player) {
        return switch (spell) {
            case SELF_ACCELERATION -> selfAcceleration(level, player);
            case WEIGHT_REDUCTION -> weightReduction(level, player);
            case GRAVITY_PRESS -> gravityPress(level, player);
            case REPULSION -> repulsion(level, player);
            case FLASH_FREEZE -> flashFreeze(level, player);
            case THERMAL_OSCILLATION -> thermal(level, player);
            case CONVERGENCE -> convergence(level, player);
            case DISPERSAL -> dispersal(level, player);
            case TRANSMUTATION -> transmutation(level, player);
            case CATALYSIS -> catalysis(level, player);
            case DISCHARGE -> discharge(level, player);
            case INFORMATION_SIGHT -> informationSight(level, player);
            case PSION_BULLET -> psionBullet(level, player);
        };
    }

    // Acceleration and weight

    private static boolean selfAcceleration(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        push(player, look.scale(1.8).add(0, 0.2, 0));
        player.resetFallDistance();
        effect(player, MobEffects.SLOW_FALLING, 40, 0);
        burst(level, ParticleTypes.CLOUD, player.position(), 20);
        return true;
    }

    private static boolean weightReduction(ServerLevel level, ServerPlayer player) {
        effect(player, MobEffects.SLOW_FALLING, 600, 0);
        effect(player, MobEffects.JUMP, 600, 2);
        burst(level, ParticleTypes.END_ROD, player.position(), 20);
        return true;
    }

    private static boolean gravityPress(ServerLevel level, ServerPlayer player) {
        LivingEntity target = lookedAtEntity(player);
        if (target == null) return false;
        push(target, new Vec3(0, -2.0, 0));
        target.hurt(level.damageSources().indirectMagic(player, player), 8.0F);
        effect(target, MobEffects.MOVEMENT_SLOWDOWN, 100, 3);
        burst(level, ParticleTypes.REVERSE_PORTAL, target.position(), 40);
        return true;
    }

    // Movement and oscillation

    private static boolean repulsion(ServerLevel level, ServerPlayer player) {
        List<LivingEntity> targets = nearby(level, player, player.position(), 6);
        for (LivingEntity target : targets) {
            Vec3 away = target.position().subtract(player.position()).normalize();
            push(target, away.scale(1.6).add(0, 0.5, 0));
        }
        burst(level, ParticleTypes.POOF, player.position(), 40);
        return !targets.isEmpty();
    }

    private static boolean flashFreeze(ServerLevel level, ServerPlayer player) {
        LivingEntity target = lookedAtEntity(player);
        if (target != null) {
            target.setTicksFrozen(target.getTicksRequiredToFreeze() + 200);
            target.hurt(level.damageSources().freeze(), 4.0F);
            effect(target, MobEffects.MOVEMENT_SLOWDOWN, 100, 2);
            burst(level, ParticleTypes.SNOWFLAKE, target.position(), 40);
            return true;
        }
        BlockHitResult hit = lookedAtBlock(player, true);
        if (hit == null) return false;
        BlockPos center = hit.getBlockPos();
        boolean changed = false;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 0, 2))) {
            if (!mayEdit(level, player, pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.WATER) && state.getFluidState().isSource()) {
                changed |= level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
            } else if (state.is(Blocks.LAVA) && state.getFluidState().isSource()) {
                changed |= level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
            }
        }
        if (changed) burst(level, ParticleTypes.SNOWFLAKE, Vec3.atCenterOf(center), 40);
        return changed;
    }

    private static boolean thermal(ServerLevel level, ServerPlayer player) {
        LivingEntity target = lookedAtEntity(player);
        if (target != null) {
            target.igniteForSeconds(6);
            target.hurt(level.damageSources().indirectMagic(player, player), 3.0F);
            burst(level, ParticleTypes.FLAME, target.position(), 30);
            return true;
        }
        BlockHitResult hit = lookedAtBlock(player, true);
        if (hit == null) return false;
        BlockPos pos = hit.getBlockPos();
        boolean changed = smeltDroppedItems(level, hit.getLocation());
        if (mayEdit(level, player, pos)) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.ICE)) {
                changed |= level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
            } else if (state.getFluidState().is(Fluids.WATER) && state.is(Blocks.WATER)) {
                changed |= level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            } else if (state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)) {
                changed |= level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
        if (changed) burst(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, hit.getLocation(), 15);
        return changed;
    }

    private static boolean smeltDroppedItems(ServerLevel level, Vec3 where) {
        boolean smelted = false;
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(where, where).inflate(2))) {
            ItemStack input = entity.getItem();
            Optional<RecipeHolder<SmeltingRecipe>> recipe = level.getRecipeManager()
                    .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level);
            if (recipe.isEmpty()) continue;
            ItemStack result = recipe.get().value().getResultItem(level.registryAccess());
            int total = result.getCount() * input.getCount();
            while (total > 0) {
                int size = Math.min(total, result.getMaxStackSize());
                level.addFreshEntity(new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(),
                        result.copyWithCount(size)));
                total -= size;
            }
            entity.discard();
            smelted = true;
        }
        return smelted;
    }

    // Convergence and dispersion

    private static boolean convergence(ServerLevel level, ServerPlayer player) {
        Vec3 point = player.pick(RANGE, 0, false).getLocation();
        List<Entity> targets = level.getEntities(player, new AABB(point, point).inflate(6),
                e -> e instanceof ItemEntity || e instanceof LivingEntity);
        for (Entity target : targets) {
            push(target, point.subtract(target.position()).scale(0.25).add(0, 0.15, 0));
        }
        burst(level, ParticleTypes.PORTAL, point, 60);
        return !targets.isEmpty();
    }

    private static boolean dispersal(ServerLevel level, ServerPlayer player) {
        BlockHitResult hit = lookedAtBlock(player, false);
        if (hit == null) return false;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0 || hardness > 5 || !mayEdit(level, player, pos)) return false;
        if (NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled()) return false;
        burst(level, ParticleTypes.WHITE_ASH, Vec3.atCenterOf(pos), 40);
        return level.destroyBlock(pos, true, player);
    }

    // Absorption and release

    private static boolean transmutation(ServerLevel level, ServerPlayer player) {
        BlockHitResult hit = lookedAtBlock(player, false);
        if (hit == null) return false;
        BlockPos pos = hit.getBlockPos();
        Block result = TRANSMUTATIONS.get(level.getBlockState(pos).getBlock());
        if (result == null || !mayEdit(level, player, pos)) return false;
        burst(level, ParticleTypes.WITCH, Vec3.atCenterOf(pos), 30);
        return level.setBlockAndUpdate(pos, result.defaultBlockState());
    }

    private static boolean catalysis(ServerLevel level, ServerPlayer player) {
        BlockHitResult hit = lookedAtBlock(player, false);
        if (hit == null || !mayEdit(level, player, hit.getBlockPos())) return false;
        boolean grew = BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, hit.getBlockPos());
        if (grew) burst(level, ParticleTypes.HAPPY_VILLAGER, Vec3.atCenterOf(hit.getBlockPos()), 20);
        return grew;
    }

    private static boolean discharge(ServerLevel level, ServerPlayer player) {
        LivingEntity first = lookedAtEntity(player);
        if (first == null) return false;
        zap(level, player, first, 7.0F);
        nearby(level, player, first.position(), 4).stream()
                .filter(e -> e != first)
                .limit(3)
                .forEach(e -> zap(level, player, e, 4.0F));
        return true;
    }

    private static void zap(ServerLevel level, ServerPlayer player, LivingEntity target, float damage) {
        target.hurt(level.damageSources().indirectMagic(player, player), damage);
        burst(level, ParticleTypes.ELECTRIC_SPARK, target.position(), 30);
    }

    // Perception and non-systematic

    private static boolean informationSight(ServerLevel level, ServerPlayer player) {
        nearby(level, player, player.position(), 32).forEach(e -> effect(e, MobEffects.GLOWING, 200, 0));
        effect(player, MobEffects.NIGHT_VISION, 300, 0);
        return true;
    }

    /** Raw psions: breaks the magic on a target and interrupts what it was doing. */
    private static boolean psionBullet(ServerLevel level, ServerPlayer player) {
        LivingEntity target = lookedAtEntity(player);
        if (target == null) return false;
        target.removeAllEffects();
        target.hurt(level.damageSources().indirectMagic(player, player), 3.0F);
        effect(target, MobEffects.WEAKNESS, 100, 1);
        if (target instanceof Mob mob) mob.setTarget(null);
        burst(level, ParticleTypes.SOUL_FIRE_FLAME, target.position(), 20);
        return true;
    }

    // Helpers

    private static LivingEntity lookedAtEntity(ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = player.pick(RANGE, 0, false).getLocation();
        AABB box = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end, box,
                e -> e instanceof LivingEntity && e.isAlive() && e.isPickable(), start.distanceToSqr(end));
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    private static BlockHitResult lookedAtBlock(ServerPlayer player, boolean fluids) {
        HitResult hit = player.pick(RANGE, 0, fluids);
        return hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK ? block : null;
    }

    private static List<LivingEntity> nearby(ServerLevel level, ServerPlayer caster, Vec3 center, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                e -> e != caster && e.isAlive());
    }

    private static boolean mayEdit(ServerLevel level, ServerPlayer player, BlockPos pos) {
        return player.mayBuild() && level.mayInteract(player, pos);
    }

    private static void push(Entity entity, Vec3 velocity) {
        entity.setDeltaMovement(velocity);
        entity.hurtMarked = true;
    }

    private static void effect(LivingEntity target,
            net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int ticks, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, ticks, amplifier));
    }

    private static void burst(ServerLevel level, ParticleOptions particle, Vec3 pos, int count) {
        level.sendParticles(particle, pos.x, pos.y + 0.5, pos.z, count, 0.5, 0.5, 0.5, 0.05);
    }
}
