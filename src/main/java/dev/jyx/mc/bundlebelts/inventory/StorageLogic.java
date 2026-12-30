package dev.jyx.mc.bundlebelts.inventory;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import dev.jyx.mc.bundlebelts.compat.TrinketsCompat;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;

import dev.jyx.mc.bundlebelts.BBItems;
import dev.jyx.mc.bundlebelts.BBMod;
import dev.jyx.mc.bundlebelts.util.BB;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BundleContents;

@org.jspecify.annotations.NullMarked
public class StorageLogic {
    @FunctionalInterface
    interface StorageFactory<S extends CustomStorage> {
        @NonNull
        S create(StorageRule rule);
    }

    @FunctionalInterface
    interface Inserter<S> {
        void insert(S storage, int index, ItemStack stack);
    }

    public static void initialize() {
    }

    private static <T extends CustomStorage> AttachmentType<T> customStorageAttachment(
        String idPath,
        StorageFactory<T> factory,
        Inserter<T> insert,
        StorageRule rule
    ) {
        // decode
        Function<List<@NonNull ItemStack>, T> decode = list -> {
            T capacityStorage = factory.create(rule);
            int i = 0;
            for (ItemStack stack : list)
                insert.insert(capacityStorage, i++, stack);
            return capacityStorage;
        };
        // encode
        Function<@Nullable T, List<ItemStack>> encode = storage -> BB
            .nullCoalesce(storage, factory.create(rule))
            .contents();
        // codec
        Codec<T> codec = Objects.requireNonNull(
            ItemStack.OPTIONAL_CODEC.listOf()
                .xmap(decode, encode)
        );
        // stream
        StreamCodec<RegistryFriendlyByteBuf, T> stream = ItemStack.OPTIONAL_LIST_STREAM_CODEC
            .map(decode, encode);
        // attachment type
        return AttachmentRegistry.<T>create(
            BBMod.id(idPath),
            it -> it.initializer(() -> factory.create(rule))
                .persistent(codec)
                .copyOnDeath()
        );
    }

    // mono slot for map book
    private static final AttachmentType<SizedStorage> MAP_BOOK = customStorageAttachment(
            "backpack_map_book",
            rule -> SizedStorage.fromRule(rule),
            (storage, index, stack) -> storage.setStack(index, stack),
            new StorageRule(
                    stack-> stack.is(Items.FILLED_MAP) || stack.is(ItemTags.BUNDLES),
                    0,
                    1,
                    owner -> !owner.isCreative() && isWearingBelt(owner)
            )
    );

    public static SizedStorage mapBook(Player player) {
        return player.getAttachedOrCreate(MAP_BOOK);
    }

    // mono slot for clock
    private static final AttachmentType<SizedStorage> CLOCK = customStorageAttachment(
            "backpack_clock",
            rule -> SizedStorage.fromRule(rule),
            (storage, index, stack) -> storage.setStack(index, stack),
            new StorageRule(
                    stack-> stack.is(Items.CLOCK) || stack.is(ItemTags.BUNDLES),
                    0,
                    1,
                    owner -> !owner.isCreative() && isWearingBelt(owner)
            )
    );

    public static SizedStorage clock(Player player) {
        return player.getAttachedOrCreate(CLOCK);
    }

    // mono slot for compass
    private static final AttachmentType<SizedStorage> COMPASS = customStorageAttachment(
            "backpack_compass",
            rule -> SizedStorage.fromRule(rule),
            (storage, index, stack) -> storage.setStack(index, stack),
            new StorageRule(
                    stack-> stack.is(Items.COMPASS) || stack.is(Items.RECOVERY_COMPASS) || stack.is(ItemTags.BUNDLES),
                    0,
                    1,
                    owner -> !owner.isCreative() && isWearingBelt(owner)
            )
    );

    public static SizedStorage compass(Player player) {
        return player.getAttachedOrCreate(COMPASS);
    }

    // extra slots for bundles
    private static final AttachmentType<SizedStorage> BUNDLES = customStorageAttachment(
            "bundle_belt",
            rule -> SizedStorage.fromRule(rule),
            (storage, index, stack) -> storage.setStack(index, stack),
            new StorageRule(
                    stack-> stack.is(ItemTags.BUNDLES),
                    0,
                    6,
                    owner -> !owner.isCreative() && isWearingBelt(owner)
            )
    );

    public static SizedStorage bundles(Player player) {
        return player.getAttachedOrCreate(BUNDLES);
    }

    public static int insertPickupIntoBeltBundles(Player player, ItemStack pickup) {
        if (player.isCreative() || !isWearingBelt(player) || pickup.isEmpty()) {
            return 0;
        }

        int originalCount = pickup.getCount();

        SizedStorage bundleSlots = bundles(player);
        tryInsertIntoMatchingBundle(bundleSlots, 0, pickup);
        tryInsertIntoMatchingBundle(bundleSlots, 1, pickup);
        tryInsertIntoMatchingBundle(bundleSlots, 2, pickup);

        tryInsertIntoMatchingBundle(compass(player), 0, pickup);
        tryInsertIntoMatchingBundle(mapBook(player), 0, pickup);
        tryInsertIntoMatchingBundle(clock(player), 0, pickup);

        tryInsertIntoMatchingBundle(bundleSlots, 3, pickup);
        tryInsertIntoMatchingBundle(bundleSlots, 4, pickup);
        tryInsertIntoMatchingBundle(bundleSlots, 5, pickup);

        return originalCount - pickup.getCount();
    }

    private static int tryInsertIntoMatchingBundle(
            SizedStorage storage,
            int slot,
            ItemStack pickup
    ) {
        if (pickup.isEmpty()) {
            return 0;
        }

        ItemStack bundle = storage.getItem(slot);
        if (!bundle.is(ItemTags.BUNDLES)) {
            return 0;
        }

        BundleContents contents = bundle.getOrDefault(
                DataComponents.BUNDLE_CONTENTS,
                BundleContents.EMPTY
        );

        boolean alreadyContainsSameItem = contents.itemCopies()
                .anyMatch(stored -> ItemStack.isSameItemSameComponents(stored, pickup));

        if (!alreadyContainsSameItem) {
            return 0;
        }

        BundleContents.Mutable mutable = contents.asMutable();
        int inserted = mutable.tryInsert(pickup.copy());

        if (inserted <= 0) {
            return 0;
        }

        ItemStack updatedBundle = bundle.copy();
        updatedBundle.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());

        if (!storage.canInsert(updatedBundle)) {
            return 0;
        }

        storage.setStack(slot, updatedBundle);
        pickup.shrink(inserted);
        return inserted;
    }

    public static boolean isWearingBelt(Player player) {
        return player.getItemBySlot(EquipmentSlot.LEGS).is(BBItems.BUNDLE_BELT)
                || isBeltInTrinketSlot(player);   // dòng này đổi
    }

    // hàm này mới
    public static boolean isBeltInTrinketSlot(Player player) {
        return FabricLoader.getInstance().isModLoaded("trinkets_updated")
                && TrinketsCompat.isEquipped(player);
    }
    public static boolean canRemoveBelt(Player player) {
        return player.isCreative()
                || (bundles(player).isEmpty() && compass(player).isEmpty()
                && mapBook(player).isEmpty() && clock(player).isEmpty());
    }
    public static void dropBeltContents(ServerPlayer player) {
        if (player.level().getGameRules().get(GameRules.KEEP_INVENTORY))
            return;

        for (SizedStorage storage : List.of(bundles(player), compass(player), mapBook(player), clock(player))) {
            for (int i = 0; i < storage.size(); i++) {
                ItemStack stack = storage.removeStack(i);
                if (stack.isEmpty() || EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP))
                    continue;
                ItemEntity drop = player.createItemStackToDrop(stack, true, false);
                if (drop != null)
                    player.level().addFreshEntity(drop);
            }
        }
    }
}