package com.alexsartori;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class MicroscopeMenu extends AbstractContainerMenu {
	private static final int INPUT_SLOTS_COUNT = 1;
	private static final int RESULT_SLOT = 0;
	private static final int INPUT_SLOTS_START = RESULT_SLOT + 1; // 1
	private static final int INPUT_SLOTS_END = INPUT_SLOTS_START + INPUT_SLOTS_COUNT; // 2
	private static final int INVENTORY_START = INPUT_SLOTS_END; // 2
	private static final int INVENTORY_END = INVENTORY_START + 27; // 29
	private static final int HOTBAR_START = INVENTORY_END;
	private static final int HOTBAR_END = HOTBAR_START + 9;
	
	private static final float MICROBE_CHANCE = 0.5f;
	
	public enum Microbe {
		AMOEBA,
		DIATOM,
		HAEMATOCOCCUS,
		NEMATODE,
		NOTHING;
		
		public String toString() {
            return switch (this) {
                case AMOEBA -> "Amoeba";
                case DIATOM -> "Diatom";
                case HAEMATOCOCCUS -> "Haematococcus";
                case NEMATODE -> "Nematode";
                case NOTHING -> "Nothing :(";
                default -> "?";
            };
		}
	}
	
	private static final Map<Microbe, Item> MICROBES_LOOT;
    static {
        Map<Microbe, Item> map = new HashMap<>();
        
        map.put(Microbe.AMOEBA, Items.SLIME_BALL);
        map.put(Microbe.DIATOM, Items.GLASS_PANE);
        map.put(Microbe.HAEMATOCOCCUS, Items.DYE.red());
        map.put(Microbe.NEMATODE, Items.STRING);
        
        MICROBES_LOOT = Collections.unmodifiableMap(map);
    }

	
	private final Container input = new SimpleContainer(1) {
		@Override
		public void setChanged() {
			super.setChanged();
			MicroscopeMenu.this.slotsChanged(this);
		}
	};

	private final ResultContainer output = new ResultContainer();
	private Microbe currentMicrobe = null;
	
	private final ContainerLevelAccess access;


	public MicroscopeMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, ContainerLevelAccess.NULL);
	}

	public MicroscopeMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
		super(ModMenuTypes.MICROSCOPE, containerId);
		this.access = access;

		addDataSlot(new DataSlot() {
			@Override
			public int get() {
				return MicroscopeMenu.this.currentMicrobe == null
						? -1
						: MicroscopeMenu.this.currentMicrobe.ordinal();
			}

			@Override
			public void set(int value) {
				MicroscopeMenu.this.currentMicrobe = value < 0
						? null
						: Microbe.values()[value];
			}
		});

		addSlot(new Slot(this.input, 0, 43, 44));
		addSlot(new MicroscopeResultSlot(this, this.output, 0, 142, 44));
		addStandardInventorySlots(inventory, 8, 84);
	}
	
	public Microbe getCurrentMicrobe() {
		return this.currentMicrobe;
	}

	/**
	 * Called by {@link MicroscopeResultSlot#onTake(Player, ItemStack)}.
	 * Note: input is consumed in {@link #inputsChanged(ServerLevel)} when the potion is inserted,
	 * so we do not remove the input item here again.
	 */
	protected void onTake(final Player player, final ItemStack stack) {
		stack.onCraftedBy(player, stack.getCount());
		this.output.awardUsedRecipes(player, List.of(this.input.getItem(0)));
		this.currentMicrobe = null;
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
		if (inputStack.is(Items.POTION) && this.output.isEmpty()) {
			this.input.removeItem(0, 1);
			this.input.setItem(0, new ItemStack(Items.GLASS_BOTTLE));
			
			Microbe mb = pickRandomMicrobe();
			this.currentMicrobe = mb;
			if (mb != Microbe.NOTHING) {
				Item loot = MICROBES_LOOT.get(mb);
				this.output.setItem(0, new ItemStack(loot));
			}
		}
	}
	
	private Microbe pickRandomMicrobe() {
		if (Math.random() > MICROBE_CHANCE)
			return Microbe.NOTHING;
		else {
			Microbe[] mbs = Microbe.values();
			return mbs[(int)Math.floor(
				Math.random() * (mbs.length - 1)
			)];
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
		this.access.execute((level, blockPos) -> {
			this.clearContainer(player, this.input);
			this.clearContainer(player, this.output);
		});
	}

	@Override
	public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
		return target.container != this.output && super.canTakeItemForPickAll(carried, target);
	}
}