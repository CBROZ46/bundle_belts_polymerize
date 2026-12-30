package dev.jyx.mc.bundlebelts.compat;

import dev.jyx.mc.bundlebelts.BBItems;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class TrinketsCompat {
    public static boolean isEquipped(Player player) {
        return TrinketsApi.getAttachment(player).isEquipped(BBItems.BUNDLE_BELT);
    }

    public static void register() {
        TrinketCallback.setCallback(BBItems.BUNDLE_BELT, new TrinketCallback() {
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
        });
    }
}