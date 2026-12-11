# Death Capsule

Minecraft (Fabric) mod that gives every player a small personal storage whose contents survive death.

## Language

**Capsule**:
A player's own low-capacity storage, outside the inventory, whose contents survive death. Nobody else can see or reach it.
_Avoid_: death chest, bound inventory, storage

**Capacity**:
The number of **Open slots** of a **Capsule**, set by the current difficulty and its gamerule.
_Avoid_: size, slot count

**Open slot**:
A **Capsule** slot within the **Capacity**: items can be put in and taken out.
_Avoid_: free slot, unlocked slot

**Locked slot**:
A **Capsule** slot beyond the **Capacity** that still holds items, after the **Capacity** dropped. Items can only be taken out; it opens again when the **Capacity** rises.
_Avoid_: blocked slot, disabled slot

**Container**:
An item that can hold other items, empty or not, and so is refused in the **Capsule**: an item in the `death_capsule:forbidden` tag, or any item carrying non-empty item contents. An empty content component does not make a Container (chests and furnaces carry one by default), and a loaded crossbow is a weapon, not a Container.
_Avoid_: bag (generic sense), holder

**Panel**:
The **Capsule** grid drawn next to the survival inventory screen, collapsible. Distinct from the `/capsule` menu, a separate chest-like screen with the same rules.
_Avoid_: sidebar, tab
