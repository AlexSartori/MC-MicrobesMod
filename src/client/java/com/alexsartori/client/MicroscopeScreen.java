package com.alexsartori.client;

import java.util.HashMap;
import java.util.Map;

import com.alexsartori.MicrobesMod;
import com.alexsartori.MicroscopeMenu;
import com.alexsartori.MicroscopeMenu.Microbe;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;


public class MicroscopeScreen extends AbstractContainerScreen<MicroscopeMenu> {
	private static final Identifier SCREEN_TEXTURE = MicrobesMod.id("textures/gui/container/microscope.png");
	private static final int BACKGROUND_TEXTURE_WIDTH = 256;
	private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
	private static final int MICROBE_X = 107;
	private static final int MICROBE_Y = 44;
	private static final int MICROBE_W = 16;
	private static final int MICROBE_H = 16;
	private static final int TEXT_X = 90;
	private static final int TEXT_Y = 29;

	private static final Map<Microbe, Identifier> OUTPUT_OVERLAY_TEXTURES;
    static {
        Map<Microbe, Identifier> map = new HashMap<>();
        map.put(Microbe.AMOEBA, MicrobesMod.id("textures/gui/microbes/amoeba.png"));
        map.put(Microbe.DIATOM, MicrobesMod.id("textures/gui/microbes/diatom.png"));
        map.put(Microbe.HAEMATOCOCCUS, MicrobesMod.id("textures/gui/microbes/haematococcus.png"));
        map.put(Microbe.NEMATODE, MicrobesMod.id("textures/gui/microbes/nematode.png"));
        OUTPUT_OVERLAY_TEXTURES = Map.copyOf(map);
    }
	
	public MicroscopeScreen(MicroscopeMenu abstractContainerMenu, Inventory inventory, Component component) {
		super(abstractContainerMenu, inventory, component);
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		graphics.blit(RenderPipelines.GUI_TEXTURED, SCREEN_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);
    }
    
    @Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractLabels(graphics, mouseX, mouseY);

        MicroscopeMenu.Microbe output = this.menu.getCurrentMicrobe();
        if (output == null) {
            return;
        }

		Component label = Component.literal("You found: " + output);
		graphics.pose().pushMatrix();
		graphics.pose().scale(0.75F, 0.75F);
		graphics.text(this.font, label, TEXT_X, TEXT_Y, 0xFF000000, false);
		graphics.pose().popMatrix();
        
        Identifier overlay = OUTPUT_OVERLAY_TEXTURES.get(output);
        if (overlay != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, overlay,
                MICROBE_X, MICROBE_Y,
                0.0F, 0.0F, MICROBE_W, MICROBE_H, 16, 16);
        }
	}

}