package com.miraculous.mod.item;

import com.miraculous.mod.MiraculousMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public class MiraculousFoodItem extends Item {
    private final boolean isMacaron;

    public MiraculousFoodItem(Settings settings, boolean isMacaron) {
        super(settings);
        this.isMacaron = isMacaron;
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient() && user instanceof PlayerEntity player) {
            if (isMacaron) {
                player.getItemCooldownManager().remove(MiraculousMod.id("ladybug_yoyo"));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0));
                player.sendMessage(Text.translatable("message.miraculous.tikki_fed").formatted(Formatting.LIGHT_PURPLE), true);
            } else {
                player.getItemCooldownManager().remove(MiraculousMod.id("cat_staff"));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 100, 0));
                player.sendMessage(Text.translatable("message.miraculous.plagg_fed").formatted(Formatting.GREEN), true);
            }
        }
        return super.finishUsing(stack, world, user);
    }
}
