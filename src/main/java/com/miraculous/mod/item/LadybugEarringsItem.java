package com.miraculous.mod.item;

import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class LadybugEarringsItem extends Item {
    private static final int TRANSFORM_DURATION = 20 * 180;

    public LadybugEarringsItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient()) {
            if (user.isSneaking()) {
                user.removeStatusEffect(StatusEffects.SPEED);
                user.removeStatusEffect(StatusEffects.JUMP_BOOST);
                user.removeStatusEffect(StatusEffects.REGENERATION);
                user.removeStatusEffect(StatusEffects.RESISTANCE);
                removeSuitIfWearing(user);
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.3f);
                user.sendMessage(Text.translatable("message.miraculous.ladybug_detransform").formatted(Formatting.GRAY), true);
            } else {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, TRANSFORM_DURATION, 1, false, false, true));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, TRANSFORM_DURATION, 1, false, false, true));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, TRANSFORM_DURATION, 0, false, false, true));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, TRANSFORM_DURATION, 0, false, false, true));
                equipSuitSafely(user);

                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(ParticleTypes.HEART,
                            user.getX(), user.getY() + 1.1, user.getZ(),
                            22, 0.6, 0.8, 0.6, 0.06);
                }
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.4f);
                user.sendMessage(Text.translatable("message.miraculous.ladybug_transform").formatted(Formatting.RED, Formatting.BOLD), true);
                user.getItemCooldownManager().set(stack, 30);
            }
        }
        return ActionResult.SUCCESS;
    }

    private void equipSuitSafely(PlayerEntity user) {
        if (user.getEquippedStack(EquipmentSlot.HEAD).isEmpty()) user.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.LADYBUG_HELMET));
        if (user.getEquippedStack(EquipmentSlot.CHEST).isEmpty()) user.equipStack(EquipmentSlot.CHEST, new ItemStack(ModItems.LADYBUG_CHESTPLATE));
        if (user.getEquippedStack(EquipmentSlot.LEGS).isEmpty()) user.equipStack(EquipmentSlot.LEGS, new ItemStack(ModItems.LADYBUG_LEGGINGS));
        if (user.getEquippedStack(EquipmentSlot.FEET).isEmpty()) user.equipStack(EquipmentSlot.FEET, new ItemStack(ModItems.LADYBUG_BOOTS));
    }

    private void removeSuitIfWearing(PlayerEntity user) {
        if (user.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.LADYBUG_HELMET)) user.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
        if (user.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.LADYBUG_CHESTPLATE)) user.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
        if (user.getEquippedStack(EquipmentSlot.LEGS).isOf(ModItems.LADYBUG_LEGGINGS)) user.equipStack(EquipmentSlot.LEGS, ItemStack.EMPTY);
        if (user.getEquippedStack(EquipmentSlot.FEET).isOf(ModItems.LADYBUG_BOOTS)) user.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.translatable("tooltip.miraculous.ladybug_earrings.1").formatted(Formatting.RED));
        textConsumer.accept(Text.translatable("tooltip.miraculous.ladybug_earrings.2").formatted(Formatting.GRAY));
    }
}
