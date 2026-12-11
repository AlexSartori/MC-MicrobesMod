package com.alexsartori;

import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;


public class ModBlockItemIds {
	public static final BlockItemId MICROSCOPE = create("microscope");
	
	private static BlockItemId create(String name) {
		Identifier id = MicrobesMod.id(name);
		return BlockItemId.create(id, id);
	}
}