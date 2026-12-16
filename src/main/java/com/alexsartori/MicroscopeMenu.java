package com.alexsartori;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;


public class MicroscopeMenu extends AbstractContainerMenu {
	private static final int INPUT_SLOTS_COUNT = 1;
	private static final int RESULT_SLOT = 0;
	private static final int INPUT_SLOTS_START = RESULT_SLOT + 1; // 1
	private static final int INPUT_SLOTS_END = INPUT_SLOTS_START + INPUT_SLOTS_COUNT; // 2
	private static final int INVENTORY_START = INPUT_SLOTS_END; // 2
	private static final int INVENTORY_END = INVENTORY_START + 27; // 29
	private static final int HOTBAR_START = INVENTORY_END;
	private static final int HOTBAR_END = HOTBAR_START + 9;

	
	private final Container input = new SimpleContainer(1) {
		@Override
		public void setChanged() {
			super.setChanged();
			MicroscopeMenu.this.slotsChanged(this);
		}
	};

	private final ResultContainer output = new ResultContainer();

	private final ContainerLevelAccess access;


	public MicroscopeMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, ContainerLevelAccess.NULL);
	}

	public MicroscopeMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
		super(ModMenuTypes.MICROSCOPE, containerId);
		this.access = access;

		addSlot(new Slot(this.input, 0, 43, 44));
		addSlot(new MicroscopeResultSlot(this, this.output, 0, 142, 44));
		addStandardInventorySlots(inventory, 8, 84);
	}

	/**
	 * Called by {@link MicroscopeResultSlot#onTake(Player, ItemStack)}.
	 * Note: input is consumed in {@link #inputsChanged(ServerLevel)} when the potion is inserted,
	 * so we do not remove the input item here again.
	 */
	protected void onTake(final Player player, final ItemStack stack) {
		stack.onCraftedBy(player, stack.getCount());
		this.output.awardUsedRecipes(player, List.of(this.input.getItem(0)));
	}

	@Override
	public void slotsChanged(Container container) {
		super.slotsChanged(container);

		if (container != this.input) {
			return;
		}

		this.access.execute((level, pos) -> {
			if (level instanceof ServerLevel serverLevel) {
				this.inputsChanged(serverLevel);
			}
		});
	}

	public void inputsChanged(ServerLevel level) {
		ItemStack inputStack = this.input.getItem(0);
		if (inputStack.is(Items.POTION)) {
			// Valid input: show full progress arrow and produce output immediately
			this.input.removeItem(0, 1);
			this.output.setItem(0, new ItemStack(Items.SLIME_BALL));
		} else {
			// Invalid input: reset progress and clear output
			this.output.setItem(0, ItemStack.EMPTY);
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = this.slots.get(slotIndex);

		//noinspection ConstantValue
		if (slot == null || !slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack clicked = stack.copy();

		if (slotIndex == RESULT_SLOT) {
			stack.getItem().onCraftedBy(stack, player);

			if (!this.moveItemStackTo(stack, INVENTORY_START, HOTBAR_END, true)) {
				return ItemStack.EMPTY;
			}

			slot.onQuickCraft(stack, clicked);
		} else if (slotIndex >= INVENTORY_START && slotIndex < HOTBAR_END) {
			if (!this.moveItemStackTo(stack, INPUT_SLOTS_START, INPUT_SLOTS_END, false)) {
				if (slotIndex < HOTBAR_START) {
					if (!this.moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) {
						return ItemStack.EMPTY;
					}
				} else if (!this.moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, false)) {
					return ItemStack.EMPTY;
				}
			}
		} else if (!this.moveItemStackTo(stack, INVENTORY_START, HOTBAR_END, false)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		if (stack.getCount() == clicked.getCount()) {
			return ItemStack.EMPTY;
		}

		slot.onTake(player, stack);

		if (slotIndex == RESULT_SLOT) {
			player.drop(stack, false, Prediction.PREDICTED);
		}

		return clicked;
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(this.access, player, ModBlocks.MICROSCOPE);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		this.access.execute((level, blockPos) -> this.clearContainer(player, this.input));
	}

	@Override
	public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
		return target.container != this.output && super.canTakeItemForPickAll(carried, target);
	}
}