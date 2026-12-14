## Version 1.0.0
#### Fabric 26.3
First release.
- Every player has a Capsule, a small personal storage whose contents survive every death, in every dimension, at no cost.
- Capacity per difficulty: 9 slots in Peaceful and Easy, 5 in Normal, 3 in Hard, set by the `death_capsule:slots_*` gamerules (0 to 27).
- When the Capacity drops, occupied slots beyond it are locked: items can be taken out but not put in, and they are never lost.
- Containers are refused, even empty: shulker boxes, bundles and any item holding items; modded ones can be added to the `death_capsule:forbidden` item tag.
- Capsule Panel on the right of the survival inventory screen, with a button to hide or show it.
- Shift+click between the inventory and the Capsule, after the vanilla move.
- `/capsule` opens the Capsule as a separate menu, including in creative.
- Inactive in hardcore worlds; refused in spectator, contents kept.
- A client without the mod is refused when joining.
