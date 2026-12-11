package io.github.frequin.deathcapsule.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleContents;
import io.github.frequin.deathcapsule.capsule.CapsuleMenu;
import io.github.frequin.deathcapsule.capsule.CapsuleRules.SlotState;

/**
 * Locked slots: when the Capacity drops, occupied slots beyond it can be emptied but never filled, keep
 * their contents through death, and reopen when the Capacity rises again.
 */
public class CapsuleLockedSlotGameTests {

	/** Menu index of the first hotbar slot: 27 Capsule slots, then 27 main inventory slots, then the hotbar. */
	private static final int FIRST_HOTBAR_SLOT = 27 + 27;

	@GameTest(environment = "death_capsule:capacity_changes")
	public void hardeningTheDifficultyLocksTheLastSlotsUntilItIsEasedAgain(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, filled(9));
		try {
			server.setDifficulty(Difficulty.HARD, true);
			assertStates(helper, player, 3, 9);

			ServerPlayer respawned = TestPlayers.dieAndRespawn(helper, player, player.damageSources().lava());
			helper.assertTrue(Capsule.get(respawned).equals(filled(9)), "the 9 stacks did not all survive the death");
			assertStates(helper, respawned, 3, 9);
			CapsuleMenu menu = CapsuleMenu.forOwner(1, respawned);

			menu.setCarried(new ItemStack(Items.BREAD, 5));
			menu.clicked(6, 0, ContainerInput.PICKUP, respawned);
			// Like a furnace output, a withdraw-only slot gives its stack to a cursor holding the same item.
			helper.assertTrue(Capsule.get(respawned).isEmpty(6), "bread was dropped onto locked slot 6");
			helper.assertValueEqual(menu.getCarried().getCount(), 15, "bread on the cursor");
			menu.setCarried(ItemStack.EMPTY);

			respawned.getInventory().setItem(0, new ItemStack(Items.APPLE));
			menu.clicked(7, 0, ContainerInput.SWAP, respawned);
			helper.assertTrue(Capsule.get(respawned).get(7).is(Items.BREAD), "a number key swapped an apple into locked slot 7");
			helper.assertTrue(respawned.getInventory().getItem(0).is(Items.APPLE), "the apple left the hotbar");

			menu.clicked(5, 0, ContainerInput.PICKUP, respawned);
			helper.assertTrue(Capsule.get(respawned).isEmpty(5), "locked slot 5 could not be emptied");
			helper.assertValueEqual(menu.getCarried().getCount(), 10, "bread taken from locked slot 5");
			menu.clicked(5, 0, ContainerInput.PICKUP, respawned);
			helper.assertTrue(Capsule.get(respawned).isEmpty(5), "the emptied slot 5 accepted its bread back");
			menu.setCarried(ItemStack.EMPTY);

			server.setDifficulty(Difficulty.EASY, true);
			assertStates(helper, respawned, 9, 9);
			menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.PICKUP, respawned);
			menu.clicked(5, 0, ContainerInput.PICKUP, respawned);
			helper.assertTrue(Capsule.get(respawned).get(5).is(Items.APPLE), "reopened slot 5 refused a deposit");
			TestPlayers.remove(helper, respawned);
		} finally {
			server.setDifficulty(Difficulty.EASY, true);
		}
		helper.succeed();
	}

	@GameTest(environment = "death_capsule:normal_no_slots")
	public void withNoSlotsNothingGoesInButTheContentsCanBeTakenOutAndSurviveDeath(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, filled(2));

		ServerPlayer respawned = TestPlayers.dieAndRespawn(helper, player, player.damageSources().lava());
		helper.assertTrue(Capsule.get(respawned).equals(filled(2)), "the Capsule did not survive the death");
		assertStates(helper, respawned, 0, 2);
		CapsuleMenu menu = CapsuleMenu.forOwner(1, respawned);

		respawned.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, respawned);
		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.PICKUP, respawned);
		menu.clicked(2, 0, ContainerInput.PICKUP, respawned);
		menu.clicked(0, 0, ContainerInput.PICKUP, respawned);
		helper.assertTrue(Capsule.get(respawned).equals(filled(2)), "a deposit went into a Capsule of Capacity 0");
		helper.assertTrue(menu.getCarried().is(Items.DIAMOND_SWORD), "the sword left the cursor");
		menu.setCarried(ItemStack.EMPTY);

		menu.clicked(1, 0, ContainerInput.QUICK_MOVE, respawned);
		helper.assertTrue(Capsule.get(respawned).isEmpty(1), "the contents could not be taken out");
		helper.assertValueEqual(respawned.getInventory().countItem(Items.BREAD), 10, "bread taken out into the inventory");
		TestPlayers.remove(helper, respawned);
		helper.succeed();
	}

	/** A Capsule whose first {@code count} slots each hold 10 bread. */
	private static CapsuleContents filled(int count) {
		CapsuleContents contents = CapsuleContents.EMPTY;
		for (int i = 0; i < count; i++) {
			contents = contents.with(i, new ItemStack(Items.BREAD, 10));
		}
		return contents;
	}

	/** Slots below {@code capacity} are open, occupied ones up to {@code occupied} locked, the rest closed. */
	private static void assertStates(GameTestHelper helper, ServerPlayer player, int capacity, int occupied) {
		helper.assertValueEqual(Capsule.capacity(player), capacity, "Capacity");
		for (int i = 0; i < 27; i++) {
			SlotState expected = i < capacity ? SlotState.OPEN : i < occupied ? SlotState.LOCKED : SlotState.CLOSED;
			helper.assertValueEqual(Capsule.slotState(player, i), expected, "state of Capsule slot " + i);
		}
	}
}
