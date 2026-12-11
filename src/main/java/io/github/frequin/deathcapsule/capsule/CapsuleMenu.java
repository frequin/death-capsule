package io.github.frequin.deathcapsule.capsule;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import io.github.frequin.deathcapsule.DeathCapsule;

/**
 * The /capsule menu: the Capsule grid (3 rows of 9) above the player's inventory, like a chest.
 * Menu slots 0-26 are the Capsule, 27-53 the main inventory, 54-62 the hotbar.
 */
public class CapsuleMenu extends AbstractContainerMenu {

	public static final MenuType<CapsuleMenu> TYPE = Registry.register(
			BuiltInRegistries.MENU,
			Identifier.fromNamespaceAndPath(DeathCapsule.MOD_ID, "capsule"),
			new MenuType<>(CapsuleMenu::new, FeatureFlags.VANILLA_SET));

	public static final int ROWS = CapsuleRules.SIZE / 9;
	private static final int CAPSULE_END = CapsuleRules.SIZE;

	private final Player owner;
	private final DataSlot capacity;

	/** Client side: contents and Capacity arrive from the server through menu sync. */
	private CapsuleMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(CapsuleRules.SIZE), DataSlot.standalone());
	}

	private CapsuleMenu(int containerId, Inventory inventory, Container capsule, DataSlot capacity) {
		super(TYPE, containerId);
		this.owner = inventory.player;
		this.capacity = addDataSlot(capacity);
		for (int row = 0; row < ROWS; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new CapsuleSlot(capsule, column + row * 9, 8 + column * 18, 18 + row * 18, this.capacity::get));
			}
		}
		addStandardInventorySlots(inventory, 8, 18 + ROWS * 18 + 13);
	}

	/** Server side: the menu of {@code owner}'s own Capsule. */
	public static CapsuleMenu forOwner(int containerId, Player owner) {
		DataSlot capacity = new DataSlot() {
			@Override
			public int get() {
				return Capsule.capacity(owner);
			}

			@Override
			public void set(int value) {
				// Computed on the server; never set.
			}
		};
		return new CapsuleMenu(containerId, owner.getInventory(), new CapsuleContainer(owner), capacity);
	}

	/** Registers the menu type; called once from the mod initializer. */
	public static void register() {
		// Loading the class registers TYPE.
	}

	@Override
	public boolean stillValid(Player player) {
		return player == owner && player.isAlive();
	}

	@Override
	public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
		if (!player.level().isClientSide() && slotIndex >= 0 && slotIndex < CAPSULE_END
				&& slots.get(slotIndex) instanceof CapsuleSlot slot) {
			Capsule.explainRefusal(player, slot.state(), depositedBy(input, button, player));
		}
		super.clicked(slotIndex, button, input, player);
	}

	/** The stack a click on a Capsule slot would put into it (cursor, or hotbar item for a number key). */
	private ItemStack depositedBy(ContainerInput input, int button, Player player) {
		return switch (input) {
			case PICKUP -> getCarried();
			case SWAP -> player.getInventory().getItem(button);
			default -> ItemStack.EMPTY;
		};
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		boolean fromCapsule = slotIndex < CAPSULE_END;
		return QuickMove.moveOut(slots.get(slotIndex), stack -> fromCapsule
				? moveItemStackTo(stack, CAPSULE_END, slots.size(), true)
				: moveItemStackTo(stack, 0, CAPSULE_END, false));
	}
}
