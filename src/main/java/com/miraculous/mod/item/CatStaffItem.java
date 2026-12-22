package com.miraculous.mod.item;

import com.miraculous.mod.MiraculousRepairTracker;
import net.minecraft.block.BlockState;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class CatStaffItem extends Item {
    public CatStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity user = context.getPlayer();
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();

        if (user != null && user.isSneaking()) {
            BlockState state = world.getBlockState(pos);
            if (!world.isClient() && state.getHardness(world, pos) >= 0) {
                MiraculousRepairTracker.recordDamage(world, pos, state);
                world.breakBlock(pos, false, user);
                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(ParticleTypes.EXPLOSION,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            4, 0.3, 0.3, 0.3, 0.05);
                    serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            20, 0.4, 0.4, 0.4, 0.12);
                }
                world.playSound(null, pos, SoundEvents.ENTITY_WITHER_BREAK_BLOCK, SoundCategory.PLAYERS, 1.0f, 0.8f);
                user.sendMessage(Text.translatable("message.miraculous.cataclysm").formatted(Formatting.DARK_GREEN, Formatting.BOLD), true);
                user.getItemCooldownManager().set(context.getStack(), 20 * 20);
            }
            return ActionResult.SUCCESS;
        }
        return super.useOnBlock(context);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (user.isSneaking()) {
            if (!world.isClient()) {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 20 * 10, 2));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 10, 2));
                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            user.getX(), user.getY() + 1.0, user.getZ(),
                            28, 0.6, 0.8, 0.6, 0.08);
                }
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 0.45f, 1.6f);
                user.sendMessage(Text.translatable("message.miraculous.cataclysm").formatted(Formatting.DARK_GREEN, Formatting.BOLD), true);
                user.getItemCooldownManager().set(stack, 20 * 25);
            }
            return ActionResult.SUCCESS;
        } else {
            Vec3d look = user.getRotationVec(1.0f);
            user.setVelocity(look.x * 1.15, 0.95, look.z * 1.15);
            user.velocityModified = true;
            user.fallDistance = 0;

            if (!world.isClient()) {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 45, 0, false, false, false));
                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                            user.getX(), user.getY() + 0.5, user.getZ(),
                            14, 0.4, 0.3, 0.4, 0.1);
                }
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.7f, 1.4f);
                user.getItemCooldownManager().set(stack, 30);
            }
            return ActionResult.SUCCESS;
        }
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.hasStatusEffect(StatusEffects.STRENGTH)) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 1));
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.translatable("tooltip.miraculous.cat_staff.1").formatted(Formatting.GREEN));
        textConsumer.accept(Text.translatable("tooltip.miraculous.cat_staff.2").formatted(Formatting.DARK_GREEN));
    }
}
