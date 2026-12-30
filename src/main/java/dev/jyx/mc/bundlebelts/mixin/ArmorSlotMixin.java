package dev.jyx.mc.bundlebelts.mixin;

import dev.jyx.mc.bundlebelts.BBItems;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorSlot.class)
public class ArmorSlotMixin {
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void keepFilledBelt(Player player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = ((Slot) (Object) this).getItem();
        if (stack.is(BBItems.BUNDLE_BELT) && !StorageLogic.canRemoveBelt(player))
            cir.setReturnValue(false);
    }
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void onlyOneBelt(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(BBItems.BUNDLE_BELT)
                && ((Slot) (Object) this).container instanceof Inventory inventory
                && TrinketsApi.getAttachment(inventory.player).isEquipped(BBItems.BUNDLE_BELT))
            cir.setReturnValue(false);
    }
}