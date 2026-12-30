package dev.jyx.mc.bundlebelts.items;

import dev.jyx.mc.bundlebelts.BBItems;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import net.minecraft.world.item.Item;

@org.jspecify.annotations.NullMarked
public class BundleBelt extends Item implements PolymerItem, TrinketCallback {
    @Override
    public boolean canUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity instanceof Player player)
            return StorageLogic.canRemoveBelt(player);
        return true;
    }
    @Override
    public boolean canEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return !entity.getItemBySlot(EquipmentSlot.LEGS).is(BBItems.BUNDLE_BELT);
    }
    public BundleBelt(@Nullable Properties properties) {
        super(properties);
    }

    @Override
    public Item getPolymerItem(ItemStack itemStack, PacketContext context) {
        return Items.LEATHER_LEGGINGS;
    }
}