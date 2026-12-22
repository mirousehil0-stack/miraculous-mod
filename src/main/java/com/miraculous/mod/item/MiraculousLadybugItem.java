package com.miraculous.mod.item;

import com.miraculous.mod.MiraculousRepairTracker;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * Restores blocks destroyed by Cataclysm, Creepers, TNT, and other explosions
 * within a 32-block radius, while healing nearby players and clearing negative effects!
 */
public class MiraculousLadybugItem extends Item {
    private static final double WAVE_RADIUS = 32.0;
    private static final DustParticleEffect PINK_MAGIC = new DustParticleEffect(0xFF4073, 1.4f);

    public MiraculousLadybugItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient()) {
            int restored = MiraculousRepairTracker.restoreNearby(world, user.getBlockPos(), WAVE_RADIUS);

            Box area = new Box(user.getBlockPos()).expand(WAVE_RADIUS);
            for (PlayerEntity nearby : world.getEntitiesByClass(PlayerEntity.class, area, p -> true)) {
                nearby.setHealth(nearby.getMaxHealth());
                nearby.removeStatusEffect(StatusEffects.WITHER);
                nearby.removeStatusEffect(StatusEffects.POISON);
                nearby.removeStatusEffect(StatusEffects.SLOWNESS);
                nearby.removeStatusEffect(StatusEffects.WEAKNESS);
            }

            if (world instanceof ServerWorld serverWorld) {
                for (int ring = 1; ring <= 4; ring++) {
                    double r = ring * 3.5;
                    for (int a = 0; a < 24; a++) {
                        double angle = (Math.PI * 2 * a) / 24.0;
                        double x = user.getX() + Math.cos(angle) * r;
                        double z = user.getZ() + Math.sin(angle) * r;
                        serverWorld.spawnParticles(PINK_MAGIC, x, user.getY() + 1.0, z, 2, 0.1, 0.4, 0.1, 0.02);
                    }
                }
                serverWorld.spawnParticles(ParticleTypes.HEART, user.getX(), user.getY() + 1.5, user.getZ(), 20, 2.0, 1.0, 2.0, 0.05);
            }

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.35f);

            if (restored > 0) {
                user.sendMessage(Text.translatable("message.miraculous.miraculous_ladybug_repaired", restored).formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), true);
            } else {
                user.sendMessage(Text.translatable("message.miraculous.miraculous_ladybug").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), true);
            }

            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.translatable("tooltip.miraculous.miraculous_ladybug.1").formatted(Formatting.LIGHT_PURPLE));
    }
}
