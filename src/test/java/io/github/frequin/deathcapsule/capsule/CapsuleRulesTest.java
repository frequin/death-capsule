package io.github.frequin.deathcapsule.capsule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CapsuleRulesTest {

	@Test
	void theCapsuleHas27Slots() {
		assertEquals(27, CapsuleRules.SIZE);
	}

	@Test
	void capacityIsFiveForNow() {
		assertEquals(5, CapsuleRules.capacity());
	}

	@Test
	void slotsBelowCapacityAreOpen() {
		assertEquals(CapsuleRules.SlotState.OPEN, CapsuleRules.slotState(0, 5, false));
		assertEquals(CapsuleRules.SlotState.OPEN, CapsuleRules.slotState(4, 5, true));
	}

	@Test
	void occupiedSlotsBeyondCapacityAreLocked() {
		assertEquals(CapsuleRules.SlotState.LOCKED, CapsuleRules.slotState(5, 5, true));
		assertEquals(CapsuleRules.SlotState.LOCKED, CapsuleRules.slotState(0, 0, true));
	}

	@Test
	void emptySlotsBeyondCapacityAreClosed() {
		assertEquals(CapsuleRules.SlotState.CLOSED, CapsuleRules.slotState(5, 5, false));
		assertEquals(CapsuleRules.SlotState.CLOSED, CapsuleRules.slotState(26, 0, false));
	}

	@Test
	void onlyOpenSlotsAcceptDeposits() {
		assertTrue(CapsuleRules.SlotState.OPEN.acceptsDeposit());
		assertFalse(CapsuleRules.SlotState.LOCKED.acceptsDeposit());
		assertFalse(CapsuleRules.SlotState.CLOSED.acceptsDeposit());
	}

	@Test
	void openAndLockedSlotsAreShownClosedOnesAreNot() {
		assertTrue(CapsuleRules.SlotState.OPEN.isShown());
		assertTrue(CapsuleRules.SlotState.LOCKED.isShown());
		assertFalse(CapsuleRules.SlotState.CLOSED.isShown());
	}

	@Test
	void capacityIsClampedBetween0And27() {
		assertEquals(0, CapsuleRules.clampCapacity(-3));
		assertEquals(27, CapsuleRules.clampCapacity(40));
		assertEquals(9, CapsuleRules.clampCapacity(9));
	}
}
