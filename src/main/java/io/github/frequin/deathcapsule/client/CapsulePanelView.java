package io.github.frequin.deathcapsule.client;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import io.github.frequin.deathcapsule.capsule.CapsuleCommand;
import io.github.frequin.deathcapsule.capsule.CapsulePanel;
import io.github.frequin.deathcapsule.capsule.CapsuleRules;
import io.github.frequin.deathcapsule.capsule.CapsuleRules.SlotState;
import io.github.frequin.deathcapsule.capsule.CapsuleSlot;

/**
 * Draws the Capsule panel of the inventory screen and the marks of Locked slots. Only draws: which
 * slots exist, are shown or accept deposits is decided by the slots themselves, from the Capacity synced by the
 * server. Positions are relative to the screen's left and top, like slot positions.
 */
@Environment(EnvType.CLIENT)
public final class CapsulePanelView {

	/** Vanilla chest image: background of the /capsule screen, cut into pieces to build a panel of the right size. */
	static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
	private static final Identifier PADLOCK = Identifier.withDefaultNamespace("container/cartography_table/locked");
	/** Colour of a container background, painted over the frame of a slot that is not drawn. */
	public static final int PANEL_COLOUR = 0xFFC6C6C6;
	/** Translucent grey laid over the item of a Locked slot. */
	private static final int LOCKED_OVERLAY = 0x808B8B8B;
	/** Vanilla colour of container labels. */
	private static final int LABEL_COLOUR = 0xFF404040;
	private static final int GRID_WIDTH = CapsulePanel.BORDER + CapsulePanel.COLUMNS * CapsulePanel.SLOT_SIZE;
	private static final int TEXTURE_RIGHT_BORDER = CapsulePanel.IMAGE_WIDTH - CapsulePanel.BORDER;
	private static final int TEXTURE_BOTTOM_BORDER = 222 - CapsulePanel.BORDER;

	/** Where the collapsed panels are remembered, from client start. */
	private static @Nullable PanelStateFile state;

	private CapsulePanelView() {
	}

	/**
	 * Starts remembering the collapsed panels in {@code file}, read at client start: the client's panel slots of a
	 * player who collapsed the panel are then hidden, so they can be neither drawn nor clicked.
	 */
	public static void rememberIn(PanelStateFile file) {
		state = file;
		CapsulePanel.setCollapsed(player -> player.level().isClientSide() && file.isCollapsed(player.getUUID()));
	}

	/** Collapses the panel of {@code player} if it is expanded, expands it otherwise, and remembers it. */
	public static void toggle(Player player) {
		if (state != null) {
			state.setCollapsed(player.getUUID(), !state.isCollapsed(player.getUUID()));
		}
	}

	/**
	 * Whether the inventory screen of {@code player} showing {@code menu} has the panel, collapsed or not, and so
	 * its collapse button.
	 */
	public static boolean isAvailable(AbstractContainerMenu menu, Player player) {
		return CapsulePanel.isAvailableTo(player) && capsuleSlots(menu).size() == CapsuleRules.SIZE;
	}

	/** Whether the inventory screen of {@code player} showing {@code menu} draws the panel: available, not collapsed. */
	public static boolean isShown(AbstractContainerMenu menu, Player player) {
		return isAvailable(menu, player) && !CapsulePanel.isCollapsedFor(player);
	}

	/** Same as {@link #isAvailable(AbstractContainerMenu, Player)} for the local player. */
	public static boolean isAvailable(AbstractContainerMenu menu) {
		Player player = Minecraft.getInstance().player;
		return player != null && isAvailable(menu, player);
	}

	/** Same as {@link #isShown(AbstractContainerMenu, Player)} for the local player. */
	public static boolean isShown(AbstractContainerMenu menu) {
		Player player = Minecraft.getInstance().player;
		return player != null && isShown(menu, player);
	}

	/** Rows of the grid: enough to reach the last slot shown (open, or locked and occupied). */
	public static int rows(AbstractContainerMenu menu) {
		int shown = 0;
		for (CapsuleSlot slot : capsuleSlots(menu)) {
			if (slot.state().isShown()) {
				shown = slot.getContainerSlot() + 1;
			}
		}
		return (shown + CapsulePanel.COLUMNS - 1) / CapsulePanel.COLUMNS;
	}

	/** Whether the screen point ({@code x}, {@code y}) is on the panel of a screen at ({@code left}, {@code top}). */
	public static boolean contains(AbstractContainerMenu menu, int left, int top, double x, double y) {
		int panelLeft = left + CapsulePanel.LEFT;
		return x >= panelLeft && x < panelLeft + CapsulePanel.WIDTH
				&& y >= top && y < top + CapsulePanel.height(rows(menu));
	}

	/** Draws the panel background and slot frames, in screen coordinates. */
	public static void extractBackground(GuiGraphicsExtractor graphics, AbstractContainerMenu menu, int left, int top) {
		int x = left + CapsulePanel.LEFT;
		int rows = rows(menu);
		blitRow(graphics, x, top, 0, CapsulePanel.HEADER_HEIGHT);
		for (int row = 0; row < rows; row++) {
			blitRow(graphics, x, top + CapsulePanel.HEADER_HEIGHT + row * CapsulePanel.SLOT_SIZE,
					CapsulePanel.HEADER_HEIGHT, CapsulePanel.SLOT_SIZE);
		}
		blitRow(graphics, x, top + CapsulePanel.HEADER_HEIGHT + rows * CapsulePanel.SLOT_SIZE,
				TEXTURE_BOTTOM_BORDER, CapsulePanel.BORDER);
		hideClosedFrames(graphics, menu, left, top, rows * CapsulePanel.COLUMNS);
	}

	/** One horizontal band of the panel: the left part of the chest image, then its right border. */
	private static void blitRow(GuiGraphicsExtractor graphics, int x, int y, int v, int height) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, 0.0F, v, GRID_WIDTH, height, 256, 256);
		graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x + GRID_WIDTH, y, TEXTURE_RIGHT_BORDER, v,
				CapsulePanel.BORDER, height, 256, 256);
	}

	/**
	 * Paints the background colour over the frame of each Capsule slot of {@code menu} that is not shown, among the
	 * first {@code drawnSlots} (those the background drew a frame for), for a screen at ({@code left}, {@code top}).
	 */
	static void hideClosedFrames(GuiGraphicsExtractor graphics, AbstractContainerMenu menu, int left, int top, int drawnSlots) {
		for (CapsuleSlot slot : capsuleSlots(menu)) {
			if (!slot.state().isShown() && slot.getContainerSlot() < drawnSlots) {
				int x = left + slot.x;
				int y = top + slot.y;
				graphics.fill(x - 1, y - 1, x + 17, y + 17, PANEL_COLOUR);
			}
		}
	}

	/**
	 * Draws the header "Capsule", in coordinates relative to the screen's left and top. No occupied/Capacity count:
	 * the grid already shows it.
	 */
	public static void extractHeader(GuiGraphicsExtractor graphics, Font font) {
		graphics.text(font, Component.translatable(CapsuleCommand.TITLE_KEY),
				CapsulePanel.LEFT + CapsulePanel.BORDER + 1, 6, LABEL_COLOUR, false);
	}

	/** Greys a Locked slot and adds its padlock, in the coordinates the slot is drawn in. */
	public static void extractLockMark(GuiGraphicsExtractor graphics, Slot slot) {
		if (isLocked(slot)) {
			graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, LOCKED_OVERLAY);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, PADLOCK, slot.x + 9, slot.y - 1, 8, 11);
		}
	}

	/** {@code tooltip} of the item in {@code hovered}, with the "withdraw only" line for a Locked slot. */
	public static List<Component> withLockTooltip(List<Component> tooltip, Slot hovered) {
		if (!isLocked(hovered)) {
			return tooltip;
		}
		List<Component> withLock = new ArrayList<>(tooltip);
		withLock.add(Component.translatable(CapsuleSlot.LOCKED_TOOLTIP_KEY));
		return withLock;
	}

	private static boolean isLocked(Slot slot) {
		return slot instanceof CapsuleSlot capsuleSlot && capsuleSlot.state() == SlotState.LOCKED;
	}

	private static List<CapsuleSlot> capsuleSlots(AbstractContainerMenu menu) {
		return menu.slots.stream()
				.filter(slot -> slot instanceof CapsuleSlot)
				.map(slot -> (CapsuleSlot) slot)
				.toList();
	}
}
