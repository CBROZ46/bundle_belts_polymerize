package dev.jyx.mc.bundlebelts.items;

import eu.pb4.polymer.core.api.item.PolymerItem;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import net.minecraft.world.item.Item;

@org.jspecify.annotations.NullMarked
public class BundleBelt extends Item implements PolymerItem {
    public BundleBelt(@Nullable Properties properties) {
        super(properties);
    }

    @Override
    public Item getPolymerItem(ItemStack itemStack, PacketContext context) {
        return Items.LEATHER_LEGGINGS;
    }
}