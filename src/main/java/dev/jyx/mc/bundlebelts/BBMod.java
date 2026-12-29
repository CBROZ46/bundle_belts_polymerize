package dev.jyx.mc.bundlebelts;

import java.util.Objects;

import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
		BBItems.initialize();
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
