package com.miraculous.mod.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class LadybugYoyoItem extends Item {
    private static final int STORAGE_SIZE = 27;
    private static final double GRAPPLE_RANGE = 32.0;

    private static final DustParticleEffect RED_STRING = new DustParticleEffect(0xF2142E, 1.15f);
    private static final DustParticleEffect WHITE_STRING = new DustParticleEffect(0xFFFFFF, 0.75f);

    private static final Item[] LUCKY_CHARM_REWARDS = {
            Items.GOLDEN_APPLE,
            Items.ENDER_PEARL,
            Items.SHIELD,
            Items.COBWEB,
            Items.FIREWORK_ROCKET
    };

    public LadybugYoyoItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity user = context.getPlayer();
        if (user != null && user.isSneaking()) {
            if (!context.getWorld().isClient()) {
                openYoyoStorage(user, context.getStack());
            }
            return ActionResult.SUCCESS;
        }
        return super.useOnBlock(context);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (hand == Hand.OFF_HAND) {
            if (!world.isClient()) {
                openYoyoStorage(user, stack);
            }
            return ActionResult.SUCCESS;
        }

        if (user.isSneaking()) {
            if (!world.isClient()) {
                Item reward = LUCKY_CHARM_REWARDS[world.getRandom().nextInt(LUCKY_CHARM_REWARDS.length)];
                ItemStack gift = new ItemStack(reward, reward == Items.FIREWORK_ROCKET ? 4 : 1);
                user.getInventory().offerOrDrop(gift);
                user.getInventory().offerOrDrop(new ItemStack(ModItems.MIRACULOUS_LADYBUG, 1));

                user.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 20 * 15, 1));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 20 * 8, 1));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 20 * 8, 1));

                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(ParticleTypes.ENCHANT,
                            user.getX(), user.getY() + 1.2, user.getZ(),
                            35, 0.7, 0.9, 0.7, 0.4);
                }
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 0.6f, 1.5f);
                user.sendMessage(Text.translatable("message.miraculous.lucky_charm").formatted(Formatting.RED, Formatting.BOLD), true);
                user.getItemCooldownManager().set(stack, 20 * 25);
            }
            return ActionResult.SUCCESS;
        } else {
            Vec3d start = user.getEyePos();
            Vec3d look = user.getRotationVec(1.0f);
            Vec3d maxEnd = start.add(look.multiply(GRAPPLE_RANGE));

            BlockHitResult hit = world.raycast(new RaycastContext(
                    start, maxEnd, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user
            ));

            Vec3d target = (hit.getType() == HitResult.Type.BLOCK) ? hit.getPos() : start.add(look.multiply(14.0));
            Vec3d delta = target.subtract(start);
            double dist = delta.length();
            Vec3d dir = dist > 0.001 ? delta.normalize() : look;

            double speed = (hit.getType() == HitResult.Type.BLOCK) ? Math.min(2.15, Math.max(1.1, dist * 0.14)) : 1.35;
            user.setVelocity(dir.x * speed, Math.max(0.45, dir.y * speed + 0.18), dir.z * speed);
            user.velocityModified = true;
            user.fallDistance = 0;

            if (!world.isClient() && world instanceof ServerWorld serverWorld) {
                Vec3d handOrigin = user.getEntityPos().add(0, user.getStandingEyeHeight() - 0.25, 0);
                double stringLen = target.distanceTo(handOrigin);
                int steps = Math.max(8, (int) (stringLen * 3));
                for (int i = 1; i <= steps; i++) {
                    double t = (double) i / steps;
                    Vec3d p = handOrigin.lerp(target, t);
                    serverWorld.spawnParticles(i % 2 == 0 ? RED_STRING : WHITE_STRING,
                            p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }
                serverWorld.spawnParticles(ParticleTypes.CRIT, target.x, target.y, target.z, 10, 0.2, 0.2, 0.2, 0.08);
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 50, 0, false, false, false));
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ENTITY_FISHING_BOBBER_THROW, SoundCategory.PLAYERS, 1.0f, 1.25f);
                user.getItemCooldownManager().set(stack, 18);
            }
            return ActionResult.SUCCESS;
        }
    }

    private void openYoyoStorage(PlayerEntity player, ItemStack yoyoStack) {
        SimpleInventory inv = new SimpleInventory(STORAGE_SIZE) {
            @Override
            public void onClose(PlayerEntity p) {
                super.onClose(p);
                DefaultedList<ItemStack> saved = DefaultedList.ofSize(STORAGE_SIZE, ItemStack.EMPTY);
                for (int i = 0; i < STORAGE_SIZE; i++) {
                    ItemStack s = this.getStack(i);
                    saved.set(i, s.isOf(ModItems.LADYBUG_YOYO) ? ItemStack.EMPTY : s);
                }
                yoyoStack.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(saved));
            }
        };

        ContainerComponent existing = yoyoStack.get(DataComponentTypes.CONTAINER);
        if (existing != null) {
            DefaultedList<ItemStack> loaded = DefaultedList.ofSize(STORAGE_SIZE, ItemStack.EMPTY);
            existing.copyTo(loaded);
            for (int i = 0; i < STORAGE_SIZE; i++) {
                inv.setStack(i, loaded.get(i));
            }
        }

        player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.PLAYERS, 0.7f, 1.35f);
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, playerInventory, inv),
                Text.translatable("container.miraculous.yoyo")
        ));
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 1));
        attacker.getEntityWorld().playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.9f, 1.3f);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.translatable("tooltip.miraculous.ladybug_yoyo.1").formatted(Formatting.RED));
        textConsumer.accept(Text.translatable("tooltip.miraculous.ladybug_yoyo.2").formatted(Formatting.GOLD));
        textConsumer.accept(Text.translatable("tooltip.miraculous.ladybug_yoyo.3").formatted(Formatting.AQUA));
    }
}
