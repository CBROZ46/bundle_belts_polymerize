package dev.jyx.mc.bundlebelts.mixin;

import dev.jyx.mc.bundlebelts.BBItems;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Equippable.class)
public class EquippableMixin {
    @Inject(method = "swapWithEquipmentSlot", at = @At("HEAD"), cancellable = true)
    private void keepFilledBelt(ItemStack inHand, Player player, CallbackInfoReturnable<InteractionResult> cir) {
        EquipmentSlot slot = ((Equippable) (Object) this).slot();
        boolean wornIsLocked = player.getItemBySlot(slot).is(BBItems.BUNDLE_BELT)
                && !StorageLogic.canRemoveBelt(player);
        boolean secondBelt = inHand.is(BBItems.BUNDLE_BELT)
                && TrinketsApi.getAttachment(player).isEquipped(BBItems.BUNDLE_BELT);

        if (wornIsLocked || secondBelt) {
            player.inventoryMenu.sendAllDataToRemote();
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}