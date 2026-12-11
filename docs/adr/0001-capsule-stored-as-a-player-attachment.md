# Capsule stored as a player attachment kept on death

The Capsule is a persistent Fabric attachment on the player with `copyOnDeath()`, holding an immutable list of 27 stacks replaced on every change. It is not part of the inventory, so vanilla death drops, `keepInventory`, Curse of Vanishing and grave mods never see it: survival needs no death hook and cannot clash with mods that rewrite drops. A container mutated in place (like the Ender chest) was rejected because persistence and sync are unreliable when the value changes behind the attachment's back.

Changing this storage means migrating every world's player data.
