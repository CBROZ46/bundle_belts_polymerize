package dev.jyx.mc.bundlebelts;

import dev.jyx.mc.bundlebelts.inventory.BundleBeltSlot;
import dev.jyx.mc.bundlebelts.inventory.SizedStorageContainer;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;

public class BeltGui {
    public static void open(ServerPlayer player) {
        SimpleGui gui = new SimpleGui(MenuType.GENERIC_9x1, player, false);
        gui.setTitle(Component.translatable("item.bundle_belts.bundle_belt"));

        SizedStorageContainer bundles = new SizedStorageContainer(StorageLogic::bundles, player);
        SizedStorageContainer compass = new SizedStorageContainer(StorageLogic::compass, player);
        SizedStorageContainer mapBook = new SizedStorageContainer(StorageLogic::mapBook, player);
        SizedStorageContainer clock = new SizedStorageContainer(StorageLogic::clock, player);

        gui.setSlot(0, new BundleBeltSlot(bundles, 0, 0, 0));
        gui.setSlot(1, new BundleBeltSlot(bundles, 1, 0, 0));
        gui.setSlot(2, new BundleBeltSlot(bundles, 2, 0, 0));
        gui.setSlot(3, new BundleBeltSlot(compass, 0, 0, 0));
        gui.setSlot(4, new BundleBeltSlot(mapBook, 0, 0, 0));
        gui.setSlot(5, new BundleBeltSlot(clock, 0, 0, 0));
        gui.setSlot(6, new BundleBeltSlot(bundles, 3, 0, 0));
        gui.setSlot(7, new BundleBeltSlot(bundles, 4, 0, 0));
        gui.setSlot(8, new BundleBeltSlot(bundles, 5, 0, 0));

        gui.open();
    }
}