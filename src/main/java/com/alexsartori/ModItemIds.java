package com.alexsartori;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;



// Helper class to create item IDs
public class ModItemIds {
	public static final ResourceKey<Item> MICROSCOPE = create("microscope");
	
	public static ResourceKey<Item> create(String name) {
		return ResourceKey.create(Registries.ITEM, MicrobesMod.id(name));
	}
}