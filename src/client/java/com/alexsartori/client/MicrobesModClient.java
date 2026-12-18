package com.alexsartori.client;

import com.alexsartori.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;


public class MicrobesModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(ModMenuTypes.MICROSCOPE, MicroscopeScreen::new);
		
		// ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
        //     if (screen instanceof AbstractContainerScreen<?> containerScreen) {
                
        //         // Scegli AFTER_BACKGROUND (sotto gli oggetti) oppure AFTER_RENDER (sopra l'intera GUI)
        //         ScreenEvents.afterBackground(screen).register((scr, graphics, mouseX, mouseY, delta) -> {
        //             renderContainerOverlay(containerScreen, graphics);
        //         });
        //     }
        // });
	}
	
	// private void renderContainerOverlay(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics) {
    //     // Esempio: evidenzia tutti gli slot con un rettangolo semitrasparente
    //     for (Slot slot : screen.getMenu().slots) {
    //         int x = screen.leftPos + slot.x;
    //         int y = screen.topPos + slot.y;
            
    //         // Disegna un quadrato 16x16 sopra lo slot (colore ARGB)
    //         graphics.fill(x, y, x + 16, y + 16, 0x4000FF00);
    //     }
    // }
}