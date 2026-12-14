package com.alexsartori.client;

import com.alexsartori.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;


public class MicrobesModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(ModMenuTypes.MICROSCOPE, MicroscopeScreen::new);
	}
}