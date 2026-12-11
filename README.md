# Death Capsule

Death Capsule is a Minecraft (Fabric) mod that gives every player a small personal storage, the Capsule, whose contents survive death. You choose what you protect: a few slots, fewer as the difficulty rises. The rest of the inventory follows vanilla death rules.

Status: in development.

## How it works

### Capacity

The number of open slots depends on the current difficulty:

| Difficulty | Capacity |
|---|---|
| Peaceful | 9 |
| Easy | 9 |
| Normal | 5 |
| Hard | 3 |

Each slot takes a normal stack of any allowed item. The Capacity is read again on every interaction, so a change of difficulty or gamerule applies at once.

### Locked slots

When the Capacity drops, occupied slots beyond it become locked: they are greyed out with a padlock, and you can take items out but not put any in. Their contents still survive death and are never thrown away. When the Capacity rises again, they open with their contents. The last slots lock first.

### Containers

Containers are not allowed, even empty: shulker boxes, bundles, and any item that holds other items, modded ones included. A refused Container stays on the cursor, with a message on the action bar. A loaded crossbow is a weapon, not a Container.

### Death

The Capsule's contents survive every death (lava, the void, `/kill`, PvP, explosions) in every dimension, at no cost. Curse of Vanishing does not destroy an item in the Capsule, and a Totem of Undying in the Capsule does not trigger. Armour, inventory and XP follow vanilla rules, with or without `keepInventory`.

Nobody but its owner can see or touch a Capsule: no block, entity or hopper reaches it.

### Access

- **Panel**: on the right of the survival inventory screen. The arrow button in the top right corner of the inventory hides or shows it; the choice is remembered on your computer. The Panel is not shown on other screens (chests, crafting tables…).
- **Moving items**: drag and drop both ways. Shift+click from the Capsule sends the item to the inventory. Shift+click from the inventory does the vanilla move first (armour to its slot, hotbar ↔ inventory) and only goes to the Capsule when the vanilla move cannot move anything; it works even when the Panel is hidden. Number keys, Q and double-click behave as in vanilla, within the same rules.
- **`/capsule`**: opens the Capsule as a separate, chest-like menu with the same rules. This is the access in creative (the creative inventory has no Panel), and a fallback if the Panel conflicts with another mod.

### Game modes

| Mode | Panel | `/capsule` | Contents |
|---|---|---|---|
| Survival, Adventure | yes | yes | kept |
| Creative | no | yes | kept |
| Spectator | no | refused | kept, back when leaving spectator |
| Hardcore world | no | refused | mod inactive: vanilla hardcore death |

## Configuration

There is no config file. The Capacity per difficulty is set by world gamerules, which an operator can change in game with `/gamerule` and which are shown at world creation:

| Gamerule | Default | Range | Meaning |
|---|---|---|---|
| `death_capsule:slots_peaceful` | 9 | 0 to 27 | Capacity in Peaceful (0: no deposit, contents kept and locked) |
| `death_capsule:slots_easy` | 9 | 0 to 27 | Capacity in Easy |
| `death_capsule:slots_normal` | 5 | 0 to 27 | Capacity in Normal |
| `death_capsule:slots_hard` | 3 | 0 to 27 | Capacity in Hard |

Lowering a gamerule locks the extra slots; raising it opens them again.

Containers that are empty are recognised by the `death_capsule:forbidden` item tag (shulker boxes and bundles by default). To refuse a modded container, add it with a datapack, in `data/death_capsule/tags/item/forbidden.json`:

```json
{
  "values": [
    { "id": "examplemod:backpack", "required": false }
  ]
}
```

A container that holds items is refused even when it is not in the tag.

## Compatibility

- The Panel adds 27 slots to the player's inventory menu. Mods that expect the vanilla slot count there (accessories, inventory sorting) may conflict; `/capsule` still works.
- The Capsule is outside the inventory, so `keepInventory` and grave mods do not affect it.

## Requirements

Minecraft 26.3 with [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api). Required on both the server and every client: a client without the mod is refused when joining.

The mod ID is `death_capsule`, as `capsule` is already taken by another mod.

## License

MIT
