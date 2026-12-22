package com.miraculous.mod.item;

import com.miraculous.mod.MiraculousMod;
import net.minecraft.item.Item;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.SoundEvents;

import java.util.Map;

public class ModArmorMaterials {
    public static final TagKey<Item> KWAMI_REPAIR = TagKey.of(RegistryKeys.ITEM, MiraculousMod.id("kwami_repair"));

    public static final RegistryKey<EquipmentAsset> LADYBUG_ASSET =
            RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, MiraculousMod.id("ladybug"));
    public static final RegistryKey<EquipmentAsset> CAT_NOIR_ASSET =
            RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, MiraculousMod.id("cat_noir"));

    public static final ArmorMaterial LADYBUG_ARMOR = new ArmorMaterial(
            25,
            Map.of(
                    EquipmentType.BOOTS, 3,
                    EquipmentType.LEGGINGS, 6,
                    EquipmentType.CHESTPLATE, 8,
                    EquipmentType.HELMET, 3,
                    EquipmentType.BODY, 8
            ),
            15,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
            1.5f,
            0.0f,
            KWAMI_REPAIR,
            LADYBUG_ASSET
    );

    public static final ArmorMaterial CAT_NOIR_ARMOR = new ArmorMaterial(
            25,
            Map.of(
                    EquipmentType.BOOTS, 3,
                    EquipmentType.LEGGINGS, 6,
                    EquipmentType.CHESTPLATE, 8,
                    EquipmentType.HELMET, 3,
                    EquipmentType.BODY, 8
            ),
            15,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
            1.5f,
            0.0f,
            KWAMI_REPAIR,
            CAT_NOIR_ASSET
    );
}
