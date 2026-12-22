package com.miraculous.mod.item;

import com.miraculous.mod.MiraculousMod;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Rarity;

import java.util.function.Function;

public class ModItems {
    public static final FoodComponent MACARON_FOOD = new FoodComponent.Builder()
            .nutrition(6)
            .saturationModifier(0.8f)
            .alwaysEdible()
            .build();

    public static final FoodComponent CAMEMBERT_FOOD = new FoodComponent.Builder()
            .nutrition(6)
            .saturationModifier(0.8f)
            .alwaysEdible()
            .build();

    public static final Item KWAMI_ESSENCE = registerItem("kwami_essence",
            Item::new, new Item.Settings().rarity(Rarity.UNCOMMON));

    public static final Item LADYBUG_EARRINGS = registerItem("ladybug_earrings",
            LadybugEarringsItem::new, new Item.Settings().maxCount(1).rarity(Rarity.RARE));

    public static final Item CAT_RING = registerItem("cat_ring",
            CatRingItem::new, new Item.Settings().maxCount(1).rarity(Rarity.RARE));

    public static final Item LADYBUG_YOYO = registerItem("ladybug_yoyo",
            LadybugYoyoItem::new, new Item.Settings()
                    .maxCount(1)
                    .rarity(Rarity.EPIC)
                    .attributeModifiers(createWeaponAttributes("yoyo_damage", 6.0, -2.0)));

    public static final Item CAT_STAFF = registerItem("cat_staff",
            CatStaffItem::new, new Item.Settings()
                    .maxCount(1)
                    .rarity(Rarity.EPIC)
                    .attributeModifiers(createWeaponAttributes("staff_damage", 7.0, -2.2)));

    public static final Item MIRACULOUS_LADYBUG = registerItem("miraculous_ladybug",
            MiraculousLadybugItem::new, new Item.Settings().maxCount(16).rarity(Rarity.EPIC));

    public static final Item LADYBUG_MACARON = registerItem("ladybug_macaron",
            settings -> new MiraculousFoodItem(settings, true), new Item.Settings().food(MACARON_FOOD));

    public static final Item CAMEMBERT_CHEESE = registerItem("camembert_cheese",
            settings -> new MiraculousFoodItem(settings, false), new Item.Settings().food(CAMEMBERT_FOOD));

    // Ladybug Suit Armor
    public static final Item LADYBUG_HELMET = registerItem("ladybug_helmet",
            Item::new, new Item.Settings().armor(ModArmorMaterials.LADYBUG_ARMOR, EquipmentType.HELMET).rarity(Rarity.RARE));
    public static final Item LADYBUG_CHESTPLATE = registerItem("ladybug_chestplate",
            Item::new, new Item.Settings().armor(ModArmorMaterials.LADYBUG_ARMOR, EquipmentType.CHESTPLATE).rarity(Rarity.RARE));
    public static final Item LADYBUG_LEGGINGS = registerItem("ladybug_leggings",
            Item::new, new Item.Settings().armor(ModArmorMaterials.LADYBUG_ARMOR, EquipmentType.LEGGINGS).rarity(Rarity.RARE));
    public static final Item LADYBUG_BOOTS = registerItem("ladybug_boots",
            Item::new, new Item.Settings().armor(ModArmorMaterials.LADYBUG_ARMOR, EquipmentType.BOOTS).rarity(Rarity.RARE));

    // Cat Noir Suit Armor
    public static final Item CAT_NOIR_HELMET = registerItem("cat_noir_helmet",
            Item::new, new Item.Settings().armor(ModArmorMaterials.CAT_NOIR_ARMOR, EquipmentType.HELMET).rarity(Rarity.RARE));
    public static final Item CAT_NOIR_CHESTPLATE = registerItem("cat_noir_chestplate",
            Item::new, new Item.Settings().armor(ModArmorMaterials.CAT_NOIR_ARMOR, EquipmentType.CHESTPLATE).rarity(Rarity.RARE));
    public static final Item CAT_NOIR_LEGGINGS = registerItem("cat_noir_leggings",
            Item::new, new Item.Settings().armor(ModArmorMaterials.CAT_NOIR_ARMOR, EquipmentType.LEGGINGS).rarity(Rarity.RARE));
    public static final Item CAT_NOIR_BOOTS = registerItem("cat_noir_boots",
            Item::new, new Item.Settings().armor(ModArmorMaterials.CAT_NOIR_ARMOR, EquipmentType.BOOTS).rarity(Rarity.RARE));

    private static AttributeModifiersComponent createWeaponAttributes(String name, double damage, double speed) {
        return AttributeModifiersComponent.builder()
                .add(EntityAttributes.ATTACK_DAMAGE,
                        new EntityAttributeModifier(MiraculousMod.id(name), damage, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.ATTACK_SPEED,
                        new EntityAttributeModifier(MiraculousMod.id(name + "_speed"), speed, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                .build();
    }

    private static Item registerItem(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, MiraculousMod.id(name));
        Item item = factory.apply(settings.registryKey(key));
        return Registry.register(Registries.ITEM, key, item);
    }

    public static void registerModItems() {
        MiraculousMod.LOGGER.info("Registering items for " + MiraculousMod.MOD_ID);
    }
}
