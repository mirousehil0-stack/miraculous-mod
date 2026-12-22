package com.miraculous.mod.item;

import com.miraculous.mod.MiraculousMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public class ModItemGroups {
    public static final ItemGroup MIRACULOUS_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            MiraculousMod.id("miraculous_group"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemGroup.miraculous.main"))
                    .icon(() -> new ItemStack(ModItems.LADYBUG_EARRINGS))
                    .entries((displayContext, entries) -> {
                        entries.add(ModItems.KWAMI_ESSENCE);
                        entries.add(ModItems.LADYBUG_EARRINGS);
                        entries.add(ModItems.CAT_RING);
                        entries.add(ModItems.LADYBUG_YOYO);
                        entries.add(ModItems.CAT_STAFF);
                        entries.add(ModItems.MIRACULOUS_LADYBUG);
                        entries.add(ModItems.LADYBUG_MACARON);
                        entries.add(ModItems.CAMEMBERT_CHEESE);
                        entries.add(ModItems.LADYBUG_HELMET);
                        entries.add(ModItems.LADYBUG_CHESTPLATE);
                        entries.add(ModItems.LADYBUG_LEGGINGS);
                        entries.add(ModItems.LADYBUG_BOOTS);
                        entries.add(ModItems.CAT_NOIR_HELMET);
                        entries.add(ModItems.CAT_NOIR_CHESTPLATE);
                        entries.add(ModItems.CAT_NOIR_LEGGINGS);
                        entries.add(ModItems.CAT_NOIR_BOOTS);
                    })
                    .build()
    );

    public static void registerItemGroups() {
        MiraculousMod.LOGGER.info("Registering item groups for " + MiraculousMod.MOD_ID);
    }
}
