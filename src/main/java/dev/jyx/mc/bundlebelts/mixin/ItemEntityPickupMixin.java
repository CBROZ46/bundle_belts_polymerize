package dev.jyx.mc.bundlebelts.mixin;

import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemEntity.class)
public abstract class ItemEntityPickupMixin {
    @Shadow
    @Nullable
    private UUID target;

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void bundleBelts$storeInBeltBundle(Player player, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        if (player.isSpectator()) {
            return;
        }

        ItemEntity itemEntity = (ItemEntity) (Object) this;

        if (itemEntity.hasPickUpDelay()) {
            return;
        }

        if (target != null && !target.equals(player.getUUID())) {
            return;
        }

        ItemStack pickup = itemEntity.getItem();
        int inserted = StorageLogic.insertPickupIntoBeltBundles(serverPlayer, pickup);

        if (inserted <= 0) {
            return;
        }

        itemEntity.setItem(pickup);

        if (pickup.isEmpty()) {
            itemEntity.discard();
            ci.cancel();
        }
    }
}