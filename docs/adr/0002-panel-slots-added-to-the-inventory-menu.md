# Panel slots added to the player's inventory menu

The Panel is 27 Capsule slots appended by a mixin to vanilla `InventoryMenu` (indices 46 to 72), rather than a dedicated menu opened with a key. The Capsule is then reachable from the screen players already open, with drag and drop and Shift+click between inventory and Capsule, at no extra keybinding.

## Consequences

- Mods that assume the inventory menu has 46 slots (accessories, inventory sorting) may conflict. The `/capsule` menu, a separate chest-like screen, stays as the fallback and as the only access in creative.
- A client without the mod cannot handle the larger menu: see [ADR-0005](0005-mod-required-on-the-client.md).
