package io.github.frequin.deathcapsule.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleContents;
import io.github.frequin.deathcapsule.capsule.CapsuleMenu;

/** The /capsule menu: the Capsule grid above the player's inventory, backed by the player's Capsule. */
public class CapsuleMenuGameTests {

	/** Menu index of the first hotbar slot: 27 Capsule slots, then 27 main inventory slots, then the hotbar. */
	private static final int FIRST_HOTBAR_SLOT = 27 + 27;

	@GameTest
	public void draggingAnItemOntoAnOpenSlotStoresItInTheCapsule(GameTestHelper helper) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.PICKUP, player);
		menu.clicked(3, 0, ContainerInput.PICKUP, player);

		helper.assertTrue(Capsule.get(player).get(3).is(Items.DIAMOND_SWORD), "the sword is not in Capsule slot 3");
		helper.assertTrue(player.getInventory().getItem(0).isEmpty(), "the sword is still in the hotbar");
		helper.assertTrue(menu.getCarried().isEmpty(), "the sword is still on the cursor");
		helper.succeed();
	}

	@GameTest
	public void takingAnItemOutOfTheCapsuleRemovesItFromTheCapsule(GameTestHelper helper) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.BREAD, 10)));
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		menu.clicked(0, 1, ContainerInput.PICKUP, player); // right click: take half

		helper.assertValueEqual(Capsule.get(player).get(0).getCount(), 5, "bread left in the Capsule");
		helper.assertValueEqual(menu.getCarried().getCount(), 5, "bread on the cursor");
		helper.succeed();
	}

	@GameTest
	public void slotsBeyondTheCapacityRefuseDeposits(GameTestHelper helper) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.PICKUP, player);
		menu.clicked(5, 0, ContainerInput.PICKUP, player);

		helper.assertTrue(Capsule.get(player).isEmpty(5), "slot 5 accepted a deposit beyond the Capacity of 5");
		helper.assertTrue(menu.getCarried().is(Items.DIAMOND_SWORD), "the sword left the cursor");
		helper.succeed();
	}

	@GameTest
	public void anOccupiedSlotBeyondTheCapacityIsLockedWithdrawOnly(GameTestHelper helper) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		CapsuleContents full = CapsuleContents.EMPTY;
		for (int i = 0; i < 5; i++) {
			full = full.with(i, new ItemStack(Items.STONE, 99));
		}
		Capsule.set(player, full.with(7, new ItemStack(Items.BREAD, 10)));
		player.getInventory().setItem(0, new ItemStack(Items.BREAD, 20));
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);
		helper.assertValueEqual(Capsule.get(player).get(7).getCount(), 10, "bread in the locked slot after shift-click");

		menu.setCarried(new ItemStack(Items.APPLE));
		menu.clicked(7, 0, ContainerInput.PICKUP, player);
		helper.assertTrue(Capsule.get(player).get(7).is(Items.BREAD), "the locked slot accepted a swap");
		helper.assertTrue(menu.getCarried().is(Items.APPLE), "the apple left the cursor");
		menu.setCarried(ItemStack.EMPTY);

		menu.clicked(7, 0, ContainerInput.QUICK_MOVE, player);
		helper.assertTrue(Capsule.get(player).isEmpty(7), "the locked slot could not be emptied");
		helper.assertValueEqual(player.getInventory().countItem(Items.BREAD), 30, "bread in the inventory");
		helper.succeed();
	}

	@GameTest
	public void shiftClickingFromTheCapsuleSendsTheItemToTheInventory(GameTestHelper helper) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		Capsule.set(player, CapsuleContents.EMPTY.with(1, new ItemStack(Items.DIAMOND_SWORD)));
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		menu.clicked(1, 0, ContainerInput.QUICK_MOVE, player);

		helper.assertTrue(Capsule.get(player).isEmpty(1), "the sword is still in the Capsule");
		helper.assertValueEqual(player.getInventory().countItem(Items.DIAMOND_SWORD), 1, "swords in the inventory");
		helper.succeed();
	}

	@GameTest
	public void shiftClickingFromTheInventoryFillsOnlyOpenSlots(GameTestHelper helper) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		player.getInventory().setItem(0, new ItemStack(Items.ENDER_PEARL, 16 * 7));
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);

		for (int i = 0; i < 5; i++) {
			helper.assertValueEqual(Capsule.get(player).get(i).getCount(), 16, "pearls in Capsule slot " + i);
		}
		helper.assertTrue(Capsule.get(player).isEmpty(5), "a slot beyond the Capacity was filled");
		helper.assertValueEqual(player.getInventory().countItem(Items.ENDER_PEARL), 32, "pearls left in the inventory");
		helper.succeed();
	}

	@GameTest
	public void theMenuShowsTheCapsuleAsItIsNow(GameTestHelper helper) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		Capsule.set(player, CapsuleContents.EMPTY.with(2, new ItemStack(Items.APPLE)));

		helper.assertTrue(menu.getSlot(2).getItem().is(Items.APPLE), "the menu does not show the current Capsule");
		helper.succeed();
	}

	@GameTest
	public void aPlayerOnlySeesAndChangesTheirOwnCapsule(GameTestHelper helper) {
		ServerPlayer alice = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		ServerPlayer bob = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		Capsule.set(alice, CapsuleContents.EMPTY.with(0, new ItemStack(Items.DIAMOND)));
		bob.getInventory().setItem(0, new ItemStack(Items.DIRT));
		CapsuleMenu bobsMenu = CapsuleMenu.forOwner(1, bob);

		helper.assertTrue(bobsMenu.getSlot(0).getItem().isEmpty(), "Bob sees Alice's Capsule");
		bobsMenu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.PICKUP, bob);
		bobsMenu.clicked(1, 0, ContainerInput.PICKUP, bob);

		helper.assertTrue(Capsule.get(alice).isEmpty(1), "Bob changed Alice's Capsule");
		helper.assertTrue(Capsule.get(alice).get(0).is(Items.DIAMOND), "Alice's Capsule changed");
		helper.assertTrue(Capsule.get(bob).get(1).is(Items.DIRT), "Bob's deposit went elsewhere");
		helper.assertFalse(bobsMenu.stillValid(alice), "Alice may use Bob's Capsule menu");
		helper.succeed();
	}
}
