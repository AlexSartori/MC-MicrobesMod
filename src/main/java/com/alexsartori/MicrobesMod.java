package com.alexsartori;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class MicrobesMod implements ModInitializer {
	public static final String MOD_ID = "microbesmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("MicrobesMod initializing...");
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		
		CreativeModeTabEvents.modifyOutputEvent(
			CreativeModeTabs.TOOLS_AND_UTILITIES
		).register(
			(creativeTab) -> creativeTab.accept(ModBlocks.MICROSCOPE)
		);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
