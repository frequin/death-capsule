# No integration with other mods

The mod depends on Fabric API only and has no code for any other mod. Modded Containers are refused in two generic ways: an item carrying non-empty item contents is detected, and empty ones are listed in the `death_capsule:forbidden` item tag, which servers and packs extend by datapack. Optional dependencies or per-mod compatibility code were rejected: they would grow with every bag mod and tie releases to theirs.
