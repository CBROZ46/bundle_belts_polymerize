package dev.jyx.mc.bundlebelts;

import java.util.Objects;

import dev.jyx.mc.bundlebelts.compat.TrinketsCompat;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import eu.pb4.polymer.core.api.item.PolymerCreativeModeTabUtils;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

@org.jspecify.annotations.NullMarked
public class BBMod implements ModInitializer {
	public static final String MOD_ID = "bundle_belts";
	public static final Logger LOGGER = Objects.requireNonNull(LoggerFactory.getLogger(MOD_ID));

	@Override
	public void onInitialize() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayer player)
				StorageLogic.dropBeltContents(player);
		});
		BBItems.initialize();

		    if (FabricLoader.getInstance().isModLoaded("trinkets_updated"))
			TrinketsCompat.register();

		CreativeModeTab beltTab = PolymerCreativeModeTabUtils.builder()
				.title(Component.translatable("itemGroup.bundle_belts"))
				.icon(() -> new ItemStack(BBItems.BUNDLE_BELT))
				.displayItems((parameters, output) ->
						output.accept(BBItems.BUNDLE_BELT))
				.build();

		PolymerCreativeModeTabUtils.registerPolymerCreativeModeTab(
				BBMod.id("items"),
				beltTab
		);

		StorageLogic.initialize();
		PolymerResourcePackUtils.addModAssets(MOD_ID);
		LOGGER.info("Balanced Backpacks initialized.");
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
			dispatcher.register(Commands.literal("belt").executes(context -> {
				ServerPlayer player = context.getSource().getPlayerOrException();

				if (!StorageLogic.isWearingBelt(player)) {
					player.sendSystemMessage(Component.literal("Equip the belt"));
					return 0;
				}

				BeltGui.open(player);

				return 1;
			}));
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
