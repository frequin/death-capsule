package io.github.frequin.deathcapsule.client;

import io.github.frequin.deathcapsule.capsule.CapsulePanel;

/**
 * Room for the Panel when the recipe book is open beside the survival inventory. Vanilla centres the book and the
 * inventory without the Panel, which then runs off the right edge: the three are moved left together to be centred,
 * and when the screen is too narrow for them the book covers the inventory, the Panel staying beside it. Screen
 * coordinates.
 */
public final class RecipeBookLayout {

	/** Vanilla: below this screen width the recipe book covers the inventory instead of sitting beside it. */
	public static final int NARROW_WIDTH = 379;
	private static final int INVENTORY_WIDTH = CapsulePanel.IMAGE_WIDTH;
	private static final int BOOK_WIDTH = 147;
	/** Vanilla offset of the open book to the left of the screen centre. */
	private static final int BOOK_OFFSET = 86;
	/** Vanilla recipe book tabs, sticking out left of the book. */
	private static final int TABS_WIDTH = 30;

	private RecipeBookLayout() {
	}

	/** Whether the open book, the inventory and the Panel fit side by side on a screen {@code width} wide. */
	public static boolean fits(int width) {
		return width >= NARROW_WIDTH && panelRight(width) - bookLeft(width) <= width;
	}

	/** How far left to move the open book and the inventory so that they are centred with the Panel; 0 if it does not fit. */
	public static int shift(int width) {
		return fits(width) ? (bookLeft(width) + panelRight(width) - width) / 2 : 0;
	}

	/** Left edge of the open book's tabs, as vanilla places them. */
	static int bookLeft(int width) {
		return (width - BOOK_WIDTH) / 2 - BOOK_OFFSET - TABS_WIDTH;
	}

	/** Right edge of the Panel, beside the inventory as vanilla places it next to the open book. */
	static int panelRight(int width) {
		int inventoryLeft = 177 + (width - INVENTORY_WIDTH - 200) / 2;
		return inventoryLeft + CapsulePanel.LEFT + CapsulePanel.WIDTH;
	}
}
