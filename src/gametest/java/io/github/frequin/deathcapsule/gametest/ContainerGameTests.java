package io.github.frequin.deathcapsule.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemContainerContents;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleMenu;

/** Which items are Containers: in the {@code death_capsule:forbidden} tag, or carrying non-empty contents. */
public class ContainerGameTests {

	/** Menu index of the first hotbar slot: 27 Capsule slots, then 27 main inventory slots, then the hotbar. */
	private static final int FIRST_HOTBAR_SLOT = 27 + 27;

	@GameTest
	public void emptyShulkerBoxesAndBundlesAreContainers(GameTestHelper helper) {
		helper.assertTrue(Capsule.isContainer(new ItemStack(Items.SHULKER_BOX)), "an empty shulker box");
		helper.assertTrue(Capsule.isContainer(new ItemStack(Items.DYED_SHULKER_BOX.red())), "an empty red shulker box");
		helper.assertTrue(Capsule.isContainer(new ItemStack(Items.BUNDLE)), "an empty bundle");
		helper.assertTrue(Capsule.isContainer(new ItemStack(Items.DYED_BUNDLE.blue())), "an empty blue bundle");
		helper.succeed();
	}

	@GameTest
	public void fullShulkerBoxesAndBundlesAreContainers(GameTestHelper helper) {
		ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
		shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND))));
		ItemStack bundle = new ItemStack(Items.BUNDLE);
		bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.of(new ItemStackTemplate(Items.DIAMOND))));

		helper.assertTrue(Capsule.isContainer(shulker), "a full shulker box");
		helper.assertTrue(Capsule.isContainer(bundle), "a full bundle");
		helper.succeed();
	}

	@GameTest
	public void anItemOutsideTheTagWithContentsIsAContainer(GameTestHelper helper) {
		ItemStack chest = new ItemStack(Items.CHEST);
		chest.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND))));

		helper.assertTrue(Capsule.isContainer(chest), "a chest holding a diamond");
		helper.succeed();
	}

	@GameTest
	public void ordinaryItemsAndEmptyContentComponentsAreAllowed(GameTestHelper helper) {
		helper.assertFalse(Capsule.isContainer(new ItemStack(Items.DIAMOND_SWORD)), "a diamond sword");
		helper.assertFalse(Capsule.isContainer(new ItemStack(Items.CHEST)), "an empty chest");
		helper.assertFalse(Capsule.isContainer(new ItemStack(Items.FURNACE)), "an empty furnace");
		helper.assertFalse(Capsule.isContainer(new ItemStack(Items.CAMPFIRE)), "a campfire");
		helper.assertFalse(Capsule.isContainer(new ItemStack(Items.CROSSBOW)), "an unloaded crossbow");
		helper.assertFalse(Capsule.isContainer(ItemStack.EMPTY), "nothing");
		helper.succeed();
	}

	@GameTest
	public void aContainerDroppedOnAnOpenSlotStaysOnTheCursorWithAMessage(GameTestHelper helper) {
		MessageRecordingPlayer player = MessageRecordingPlayer.create(helper);
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);
		menu.setCarried(new ItemStack(Items.SHULKER_BOX));

		menu.clicked(0, 0, ContainerInput.PICKUP, player);

		helper.assertTrue(Capsule.get(player).isEmpty(0), "the shulker box went into the Capsule");
		helper.assertTrue(menu.getCarried().is(Items.SHULKER_BOX), "the shulker box left the cursor");
		helper.assertValueEqual(player.actionBar, List.of(Capsule.CONTAINER_REFUSED_KEY), "action bar messages");
		helper.succeed();
	}

	@GameTest
	public void aContainerSwappedInWithANumberKeyIsRefusedWithAMessage(GameTestHelper helper) {
		MessageRecordingPlayer player = MessageRecordingPlayer.create(helper);
		player.getInventory().setItem(2, new ItemStack(Items.BUNDLE));
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		menu.clicked(1, 2, ContainerInput.SWAP, player);

		helper.assertTrue(Capsule.get(player).isEmpty(1), "the bundle went into the Capsule");
		helper.assertTrue(player.getInventory().getItem(2).is(Items.BUNDLE), "the bundle left the hotbar");
		helper.assertValueEqual(player.actionBar, List.of(Capsule.CONTAINER_REFUSED_KEY), "action bar messages");
		helper.succeed();
	}

	@GameTest
	public void aFullShulkerBoxIsNotShiftClickedIntoTheCapsule(GameTestHelper helper) {
		MessageRecordingPlayer player = MessageRecordingPlayer.create(helper);
		ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
		shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND))));
		player.getInventory().setItem(0, shulker);
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);

		menu.clicked(FIRST_HOTBAR_SLOT, 0, ContainerInput.QUICK_MOVE, player);

		for (int i = 0; i < 27; i++) {
			helper.assertTrue(Capsule.get(player).isEmpty(i), "the shulker box went into Capsule slot " + i);
		}
		helper.assertTrue(player.getInventory().getItem(0).is(Items.SHULKER_BOX), "the shulker box left the hotbar");
		helper.succeed();
	}

	@GameTest
	public void anOrdinaryDepositSendsNoMessage(GameTestHelper helper) {
		MessageRecordingPlayer player = MessageRecordingPlayer.create(helper);
		CapsuleMenu menu = CapsuleMenu.forOwner(1, player);
		menu.setCarried(new ItemStack(Items.CHEST));

		menu.clicked(0, 0, ContainerInput.PICKUP, player);

		helper.assertTrue(Capsule.get(player).get(0).is(Items.CHEST), "the empty chest was refused");
		helper.assertValueEqual(player.actionBar, List.<String>of(), "action bar messages");
		helper.succeed();
	}

	/** A player who keeps the translation keys of the action bar messages sent to them. */
	private static final class MessageRecordingPlayer extends ServerPlayer {

		final List<String> actionBar = new ArrayList<>();

		private MessageRecordingPlayer(GameTestHelper helper) {
			super(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), "test-mock-player"),
					ClientInformation.createDefault());
		}

		static MessageRecordingPlayer create(GameTestHelper helper) {
			MessageRecordingPlayer player = new MessageRecordingPlayer(helper);
			GameType.SURVIVAL.updatePlayerAbilities(player.getAbilities());
			return player;
		}

		@Override
		public GameType gameMode() {
			return GameType.SURVIVAL;
		}

		@Override
		public void sendSystemMessage(Component message, boolean overlay) {
			if (overlay) {
				actionBar.add(message.getContents() instanceof TranslatableContents translatable
						? translatable.getKey()
						: message.getString());
			}
		}
	}

	@GameTest
	public void aLoadedCrossbowIsAWeaponNotAContainer(GameTestHelper helper) {
		ItemStack crossbow = new ItemStack(Items.CROSSBOW);
		crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(List.of(new ItemStack(Items.ARROW))));

		helper.assertFalse(Capsule.isContainer(crossbow), "a loaded crossbow");
		helper.succeed();
	}
}
