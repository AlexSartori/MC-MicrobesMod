package com.alexsartori;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {
	public static Block MICROSCOPE;
	
	public static void initialize() {
		MICROSCOPE = register(
			ModBlockItemIds.MICROSCOPE,
			Block::new,
			BlockBehaviour.Properties.of()
				.noOcclusion()
				.lightLevel((_) -> 3)
		);
	}
	
	private static Block register(BlockItemId id, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
		// Create the block instance
		Block block = Registry.register(
			BuiltInRegistries.BLOCK,
			id.block(),
			new MicroscopeBlock(properties.noOcclusion().setId(id.block()))
		);
		
		// Create the block item instance
		BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(id.item()));
		Registry.register(BuiltInRegistries.ITEM, id.item(), blockItem);

		return block;
	}
}