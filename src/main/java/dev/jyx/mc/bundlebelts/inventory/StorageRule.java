package dev.jyx.mc.bundlebelts.inventory;

import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.world.entity.player.Player;

/**
 * Rules for custom storage
 * 
 * Custom storage will typically ignore maxCapacity and fixedSlots if either or both are not
 * relevant to the storage type. By convention, set these to `0`.
 * @param allowed
 * @param maxCapacity
 * @param fixedSlots
 */
@org.jspecify.annotations.NullMarked
public record StorageRule(
    @Nullable Predicate<ItemStack> allowed,
    int maxCapacity,
    int fixedSlots,
    Function<Player, Boolean> active
) {
}
