package io.github.frequin.deathcapsule.gametest;

import java.util.List;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleContents;
import io.github.frequin.deathcapsule.capsule.CapsuleSlot;

/**
 * The Capsule panel of the survival inventory screen: 27 Capsule slots appended to the player's inventory menu,
 * after the 46 vanilla slots, with the same deposit rules as the /capsule menu.
 */
public class CapsulePanelGameTests {

	/** Menu index of the first Capsule slot of the inventory menu (after the 46 vanilla slots). */
	private static final int FIRST_CAPSULE_SLOT = 46;
	/** Menu index of the first hotbar slot of the inventory menu. */
	private static final int FIRST_HOTBAR_SLOT = InventoryMenu.USE_ROW_SLOT_START;

	@GameTest
	public void inNormalTheInventoryMenuShowsFiveOpenCapsuleSlots(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		InventoryMenu menu = player.inventoryMenu;

		helper.assertValueEqual(menu.slots.size(), FIRST_CAPSULE_SLOT + 27, "slots of the inventory menu");
		for (int i = 0; i < 27; i++) {
			helper.assertValueEqual(menu.getSlot(FIRST_CAPSULE_SLOT + i).isActive(), i < 5, "Capsule slot " + i + " shown");
		}

		player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.PICKUP, player);
		menu.clicked(FIRST_CAPSULE_SLOT + 4, 0, ContainerInput.PICKUP, player);
		helper.assertTrue(Capsule.get(player).get(4).is(Items.DIAMOND_SWORD), "the sword did not go into Capsule slot 4");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void theClientIsToldTheCapaciteWithTheInventoryMenu(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		RecordingSynchronizer client = new RecordingSynchronizer();

		player.inventoryMenu.setSynchronizer(client);

		helper.assertValueEqual(client.lastDataSlot(), 5, "Capacity sent to the client");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest(environment = "death_capsule:normal_no_slots")
	public void aLockedPanelSlotIsShownAndCanBeEmptiedButNotFilled(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.BREAD, 10)));
		InventoryMenu menu = player.inventoryMenu;
		RecordingSynchronizer client = new RecordingSynchronizer();
		menu.setSynchronizer(client);
		helper.assertValueEqual(client.lastDataSlot(), 0, "Capacity sent to the client");
		helper.assertTrue(menu.getSlot(FIRST_CAPSULE_SLOT).isActive(), "the locked slot is not shown");
		helper.assertFalse(menu.getSlot(FIRST_CAPSULE_SLOT + 1).isActive(), "an empty slot beyond the Capacity is shown");

		menu.setCarried(new ItemStack(Items.BREAD, 5));
		menu.clicked(FIRST_CAPSULE_SLOT + 1, 0, ContainerInput.PICKUP, player);
		helper.assertTrue(Capsule.get(player).isEmpty(1), "bread was dropped onto closed slot 1");
		menu.setCarried(ItemStack.EMPTY);

		player.getInventory().setItem(0, new ItemStack(Items.APPLE));
		menu.clicked(FIRST_CAPSULE_SLOT, 0, ContainerInput.SWAP, player);
		helper.assertTrue(Capsule.get(player).get(0).is(Items.BREAD), "a number key swapped an apple into the locked slot");
		helper.assertTrue(player.getInventory().getItem(0).is(Items.APPLE), "the apple left the hotbar");

		menu.clicked(FIRST_CAPSULE_SLOT, 0, ContainerInput.THROW, player);
		helper.assertValueEqual(Capsule.get(player).get(0).getCount(), 9, "bread left after Q on the locked slot");

		menu.clicked(FIRST_CAPSULE_SLOT, 0, ContainerInput.PICKUP, player);
		helper.assertTrue(Capsule.get(player).isEmpty(0), "the locked slot could not be emptied");
		helper.assertValueEqual(menu.getCarried().getCount(), 9, "bread taken from the locked slot");
		menu.clicked(FIRST_CAPSULE_SLOT, 0, ContainerInput.PICKUP, player);
		helper.assertTrue(Capsule.get(player).isEmpty(0), "the emptied slot accepted its bread back");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void aContainerDroppedOnThePanelStaysOnTheCursorWithAMessage(GameTestHelper helper) {
		MessageRecordingPlayer player = MessageRecordingPlayer.create(helper);
		InventoryMenu menu = player.inventoryMenu;
		menu.setCarried(new ItemStack(Items.SHULKER_BOX));

		menu.clicked(FIRST_CAPSULE_SLOT, 0, ContainerInput.PICKUP, player);

		helper.assertTrue(Capsule.get(player).isEmpty(0), "the shulker box went into the Capsule");
		helper.assertTrue(menu.getCarried().is(Items.SHULKER_BOX), "the shulker box left the cursor");
		helper.assertValueEqual(player.actionBar, List.of(Capsule.CONTAINER_REFUSED_KEY), "action bar messages");
		helper.succeed();
	}

	@GameTest
	public void shiftClickInTheInventoryStaysVanilla(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		InventoryMenu menu = player.inventoryMenu;
		player.getInventory().setItem(0, new ItemStack(Items.IRON_HELMET));
		player.getInventory().setItem(1, new ItemStack(Items.DIAMOND, 3));

		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);
		menu.clicked(FIRST_HOTBAR_SLOT + 1, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET), "the helmet was not equipped");
		helper.assertTrue(player.getInventory().getItem(9).is(Items.DIAMOND), "the diamonds did not go to the main inventory");
		helper.assertTrue(Capsule.get(player).isEmpty(0), "something went into the Capsule");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void shiftClickOnThePanelGivesTheItemBackToTheInventory(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, CapsuleContents.EMPTY.with(2, new ItemStack(Items.BREAD, 10)));

		player.inventoryMenu.clicked(FIRST_CAPSULE_SLOT + 2, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertTrue(Capsule.get(player).isEmpty(2), "the bread stayed in the Capsule");
		helper.assertValueEqual(player.getInventory().countItem(Items.BREAD), 10, "bread in the inventory");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void shiftClickOnThePanelFillsTheHotbarBeforeTheMainInventory(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.BREAD, 10)));

		player.inventoryMenu.clicked(FIRST_CAPSULE_SLOT, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertValueEqual(countInHotbar(player, Items.BREAD), 10, "bread in the hotbar");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void shiftClickFromTheHotbarWithAFullMainInventoryDepositsInTheCapsule(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		fillMainInventory(player);
		player.getInventory().setItem(0, new ItemStack(Items.DIAMOND, 3));

		player.inventoryMenu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertTrue(player.getInventory().getItem(0).isEmpty(), "the diamonds stayed in the hotbar");
		helper.assertValueEqual(Capsule.get(player).get(0).getCount(), 3, "diamonds in Capsule slot 0");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void shiftClickThatPartlyFillsTheMainInventoryLeavesTheRestInTheHotbar(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		fillMainInventory(player);
		player.getInventory().setItem(Inventory.getSelectionSize(), new ItemStack(Items.STONE, 60));
		player.getInventory().setItem(0, new ItemStack(Items.STONE, 10));

		player.inventoryMenu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertValueEqual(player.getInventory().getItem(Inventory.getSelectionSize()).getCount(), 64, "stone in the main inventory stack");
		helper.assertValueEqual(player.getInventory().getItem(0).getCount(), 6, "stone left in the hotbar");
		helper.assertTrue(Capsule.get(player).isEmpty(0), "the rest of the stone went into the Capsule");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void shiftClickNeverDepositsAContainerInTheCapsule(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		fillMainInventory(player);
		player.getInventory().setItem(0, new ItemStack(Items.SHULKER_BOX));

		player.inventoryMenu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertTrue(player.getInventory().getItem(0).is(Items.SHULKER_BOX), "the shulker box left the hotbar");
		helper.assertTrue(Capsule.get(player).isEmpty(0), "the shulker box went into the Capsule");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest(environment = "death_capsule:normal_no_slots")
	public void shiftClickNeitherFillsNorGrowsALockedSlot(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.BREAD, 10)));
		fillMainInventory(player);
		player.getInventory().setItem(0, new ItemStack(Items.BREAD, 5));
		player.getInventory().setItem(1, new ItemStack(Items.APPLE));

		player.inventoryMenu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);
		player.inventoryMenu.clicked(FIRST_HOTBAR_SLOT + 1, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertValueEqual(Capsule.get(player).get(0).getCount(), 10, "bread in the locked slot");
		helper.assertTrue(Capsule.get(player).isEmpty(1), "the apple went into a closed slot");
		helper.assertValueEqual(player.getInventory().getItem(0).getCount(), 5, "bread left in the hotbar");
		helper.assertTrue(player.getInventory().getItem(1).is(Items.APPLE), "the apple left the hotbar");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void inCreativeShiftClickNeitherReachesNorLeavesTheCapsule(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.playerInMode(helper, GameType.CREATIVE);
		Capsule.set(player, CapsuleContents.EMPTY.with(2, new ItemStack(Items.BREAD, 10)));
		fillMainInventory(player);
		player.getInventory().setItem(0, new ItemStack(Items.DIAMOND, 3));

		player.inventoryMenu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);
		player.inventoryMenu.clicked(FIRST_CAPSULE_SLOT + 2, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertValueEqual(player.getInventory().getItem(0).getCount(), 3, "diamonds left in the hotbar");
		helper.assertTrue(Capsule.get(player).isEmpty(0), "the diamonds went into the Capsule");
		helper.assertValueEqual(Capsule.get(player).get(2).getCount(), 10, "bread left in the Capsule");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void chestAndCraftingTableMenusHaveNoCapsuleSlots(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		List<AbstractContainerMenu> menus = List.of(
				ChestMenu.threeRows(1, player.getInventory()),
				new CraftingMenu(2, player.getInventory()));

		for (AbstractContainerMenu menu : menus) {
			helper.assertFalse(menu.slots.stream().anyMatch(slot -> slot instanceof CapsuleSlot),
					"Capsule slots in " + menu.getClass().getSimpleName());
		}
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	/** Fills the 27 slots of the main inventory (above the hotbar) with full stacks of stone. */
	private static void fillMainInventory(ServerPlayer player) {
		for (int i = Inventory.getSelectionSize(); i < Inventory.INVENTORY_SIZE; i++) {
			player.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
		}
	}

	private static int countInHotbar(ServerPlayer player, Item item) {
		int count = 0;
		for (int i = 0; i < Inventory.getSelectionSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.is(item)) {
				count += stack.getCount();
			}
		}
		return count;
	}

	/** Stands in for the client connection: keeps the data slot values the server sends. */
	private static final class RecordingSynchronizer implements ContainerSynchronizer {

		private int[] dataSlots = new int[0];

		/** The last data slot of the menu, where the mod appends the Capacity. */
		int lastDataSlot() {
			return dataSlots[dataSlots.length - 1];
		}

		@Override
		public void sendInitialData(AbstractContainerMenu container, List<ItemStack> slotItems, ItemStack carried, int[] data) {
			dataSlots = data.clone();
		}

		@Override
		public void sendSlotChange(AbstractContainerMenu container, int slotIndex, ItemStack itemStack) {
		}

		@Override
		public void sendCarriedChange(AbstractContainerMenu container, ItemStack itemStack) {
		}

		@Override
		public void sendDataChange(AbstractContainerMenu container, int id, int value) {
			dataSlots[id] = value;
		}

		@Override
		public RemoteSlot createSlot() {
			return RemoteSlot.PLACEHOLDER;
		}
	}
}
