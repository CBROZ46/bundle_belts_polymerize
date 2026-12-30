package dev.jyx.mc.bundlebelts;

import java.util.Objects;
import java.util.function.Function;

import dev.jyx.mc.bundlebelts.items.BundleBelt;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

@org.jspecify.annotations.NullMarked
public class BBItems {
    public static void initialize() {}

    public static Item register(
        ResourceKey<Item> itemKey,
        Function<Item.Properties, Item> itemFactory,
        Item.Properties settings
    ) {
        Item item = Objects.requireNonNull(itemFactory.apply(settings.setId(itemKey)));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }

    public static final Item BUNDLE_BELT = register(
        BBItemIds.BUNDLE_BELT,
        BundleBelt::new,
        new Item.Properties().stacksTo(1)
            .component(
                DataComponents.EQUIPPABLE,
                Equippable.builder(EquipmentSlot.LEGS)
                    .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, BBMod.id("bundle_belt")))
                        .setDispensable(false)
                        .build()
            )
    );
}