# Death Capsule

Death Capsule is a Minecraft (Fabric) mod that gives every player a small personal storage, the Capsule, whose contents survive death. You choose what you protect: a few slots, fewer as the difficulty rises. The rest of the inventory follows vanilla death rules.

Status: in development.

## How it works

### Death

The Capsule's contents survive every death (lava, the void, `/kill`, PvP, explosions) in every dimension, at no cost. Curse of Vanishing does not destroy an item in the Capsule, and a Totem of Undying in the Capsule does not trigger. Armour, inventory and XP follow vanilla rules, with or without `keepInventory`.

Nobody but its owner can see or touch a Capsule: no block, entity or hopper reaches it.

### Access

- **`/capsule`**: opens the Capsule as a separate, chest-like menu. This is the access in creative.

### Game modes

| Mode | `/capsule` | Contents |
|---|---|---|
| Survival, Adventure | yes | kept |
| Creative | yes | kept |
| Spectator | refused | kept, back when leaving spectator |
| Hardcore world | refused | mod inactive: vanilla hardcore death |

## Compatibility

- The Capsule is outside the inventory, so `keepInventory` and grave mods do not affect it.

## Requirements

Minecraft 26.3 with [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api). Required on both the server and every client: a client without the mod is refused when joining.

The mod ID is `death_capsule`, as `capsule` is already taken by another mod.

## License

MIT
