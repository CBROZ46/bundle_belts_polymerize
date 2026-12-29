package dev.jyx.mc.bundlebelts.inventory;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import eu.pb4.trinkets.api.TrinketsApi;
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
    public static boolean isWearingBelt(Player player) {
        return player.getItemBySlot(EquipmentSlot.LEGS).is(BBItems.BUNDLE_BELT)
                || TrinketsApi.getAttachment(player).isEquipped(BBItems.BUNDLE_BELT);
    }
}
