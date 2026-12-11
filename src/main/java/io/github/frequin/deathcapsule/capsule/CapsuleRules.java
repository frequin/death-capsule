package io.github.frequin.deathcapsule.capsule;

/**
 * Pure Capsule rules (no Minecraft types): size, Capacity and the state of each slot.
 * The single place where Capacity and the "may deposit" rule are decided.
 */
public final class CapsuleRules {

	/** Number of slots of a Capsule (upper bound of the Capacity). */
	public static final int SIZE = 27;

	/** Capacity while it is not yet driven by the difficulty and the gamerules. */
	private static final int FIXED_CAPACITY = 5;

	private CapsuleRules() {
	}

	/** Current Capacity. Fixed for now; later read from the difficulty and its gamerule. */
	public static int capacity() {
		return FIXED_CAPACITY;
	}

	/** Brings a Capacity value back within 0..{@link #SIZE}. */
	public static int clampCapacity(int value) {
		return Math.clamp(value, 0, SIZE);
	}

	/** State of slot {@code index} for the given Capacity and occupancy. */
	public static SlotState slotState(int index, int capacity, boolean occupied) {
		if (index < capacity) {
			return SlotState.OPEN;
		}
		return occupied ? SlotState.LOCKED : SlotState.CLOSED;
	}

	public enum SlotState {
		/** Within the Capacity: any allowed item may be deposited. */
		OPEN,
		/** Locked slot: beyond the Capacity but still holds items; removal only. */
		LOCKED,
		/** Beyond the Capacity and empty: not shown, nothing to do with it. */
		CLOSED;

		public boolean acceptsDeposit() {
			return this == OPEN;
		}

		public boolean isShown() {
			return this != CLOSED;
		}
	}
}
