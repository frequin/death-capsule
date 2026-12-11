package io.github.frequin.deathcapsule.capsule;

import java.util.function.Predicate;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;

/**
 * The Capsule panel of the survival inventory screen: 27 Capsule slots appended to the player's inventory menu
 * (menu indices {@link #FIRST_SLOT} onwards), laid out in {@link #COLUMNS} columns to the right of the inventory
 * image ({@link #IMAGE_WIDTH} pixels wide). Positions are relative to the screen's left and top, like every slot position.
 */
public final class CapsulePanel {

	/** Menu index of the first Capsule slot in the inventory menu, right after the 46 vanilla slots. */
	public static final int FIRST_SLOT = InventoryMenu.SHIELD_SLOT + 1;
	public static final int END_SLOT = FIRST_SLOT + CapsuleRules.SIZE;
	public static final int COLUMNS = 3;

	/** Tooltips of the collapse button. */
	public static final String HIDE_KEY = "death_capsule.panel.hide";
	public static final String SHOW_KEY = "death_capsule.panel.show";

	/** Width of the vanilla inventory and chest images (and of their textures). */
	public static final int IMAGE_WIDTH = 176;
	/** Left edge of the panel, 2 pixels right of the inventory image (where vanilla draws the potion effects). */
	public static final int LEFT = IMAGE_WIDTH + 2;
	/** Border around the slot grid, as in vanilla container images. */
	public static final int BORDER = 7;
	/** Height of the header band above the slot grid. */
	public static final int HEADER_HEIGHT = 17;
	public static final int SLOT_SIZE = 18;
	public static final int WIDTH = BORDER + COLUMNS * SLOT_SIZE + BORDER;

	/** Whether a player collapsed the panel: never on a server; set by the client to its remembered state. */
	private static Predicate<Player> collapsed = player -> false;

	private CapsulePanel() {
	}

	/**
	 * Sets how the client tells whether a player collapsed the panel. Collapsing is client-side only: it hides the
	 * panel slots of the client's menu, the server's rules are unchanged.
	 */
	public static void setCollapsed(Predicate<Player> isCollapsed) {
		collapsed = isCollapsed;
	}

	/** Whether {@code player} collapsed the panel (only ever true for the client's own menu). */
	public static boolean isCollapsedFor(Player player) {
		return collapsed.test(player);
	}

	/** X of the item in Capsule slot {@code index}, relative to the screen's left. */
	public static int slotX(int index) {
		return LEFT + BORDER + 1 + (index % COLUMNS) * SLOT_SIZE;
	}

	/** Y of the item in Capsule slot {@code index}, relative to the screen's top. */
	public static int slotY(int index) {
		return HEADER_HEIGHT + 1 + (index / COLUMNS) * SLOT_SIZE;
	}

	/** Height of the panel showing {@code rows} rows of slots (0: header only). */
	public static int height(int rows) {
		return HEADER_HEIGHT + rows * SLOT_SIZE + BORDER;
	}

	/**
	 * Whether {@code player} gets the panel: not in a hardcore world, not in creative (the creative screen has no
	 * panel, /capsule is the way there), not in spectator.
	 */
	public static boolean isAvailableTo(Player player) {
		return !Capsule.isInactive(player.level()) && !player.hasInfiniteMaterials() && !player.isSpectator();
	}

	/**
	 * The container behind the panel slots of {@code owner}'s inventory menu: the Capsule itself on the server, a
	 * plain copy filled by menu sync on the client.
	 */
	public static Container containerFor(Player owner, boolean serverSide) {
		return serverSide ? new CapsuleContainer(owner) : new SimpleContainer(CapsuleRules.SIZE);
	}

	/** Whether {@code slotIndex} of the inventory menu is a Capsule slot. */
	public static boolean isCapsuleSlot(int slotIndex) {
		return slotIndex >= FIRST_SLOT && slotIndex < END_SLOT;
	}
}
