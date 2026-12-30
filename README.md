# Bundle Belts Polymerize

This is a **Polymer fork** of [Bundle Belts (Jab's Fixed addon)](https://modrinth.com/mod/bundle-belts-jabs-fixed-addon) by Squidgical, with **retextured assets**. It **no longer requires Jab's Fixed** and works on its own with vanilla Minecraft. The mod is server-side, so players can join with a vanilla client.

[![Fabric](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_64h.png)](https://fabricmc.net/)
[![Requires Fabric API](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/requires/fabric-api_64h.png)](https://modrinth.com/mod/fabric-api)


---

### How to use the Bundle Belt

- Equippable in the **leggings slot** and **Trinket's belt slot**
- Open its storage with **Quick action key (default: G)**
- Can't be taken off while it still holds bundles
- Contents drop on death, unless `keepInventory` is enabled

### Dedicated Storage

Extra slots for the things that usually clutter your inventory:

| Slot | Amount | Accepts |
|:--|:-:|:--|
| Bundle | 6 | Any bundle, in any color |
| Clock | 1 | Clock or Any bundle, in any color |
| Filled Map | 1 | Filled Map or Any bundle, in any color |
| Compass | 1 | Compass or Recovery Compass or Any bundle, in any color |

![Inside belt](https://cdn.modrinth.com/data/cached_images/af7b4a21185227d72c8bcad1cbf0afefd573bb02.png)

### Smart Pickup

- Picked-up items go straight into a bundle that already holds the same item
- Less sorting, and more free space in your main inventory

### Crafting

6× Leather, 2× String and 1× Gold Nugget:

![Recipe](https://cdn.modrinth.com/data/cached_images/e3a1a48d2ca1919d143a6de6639fbf0b19930f80.png)

### Preview

![Model Preview](https://cdn.modrinth.com/data/cached_images/183062994195550abad7158b6df052b8747252fe.png)

### Compatibility

- [**Polymer Patch for Trinkets Updated**](https://modrinth.com/mod/trinkets-polymer) is required to work normally
- **No Jab's Fixed needed:** the mod runs standalone
- **Vanilla clients welcome:** players don't need to install any mods

### Server Setup

Requires **[Fabric API](https://modrinth.com/mod/fabric-api)**, **[Polymer Patch for Trinkets Updated](https://modrinth.com/mod/trinkets-polymer)**, **[Trinkets Update](https://modrinth.com/mod/trinkets-updated)** and **[Polymer](https://modrinth.com/mod/polymer)**

1. Put the mod and its requirements in the server's `mods` folder
2. Start the server once, then set `"enabled": true` in `config/polymer/auto-host.json`
3. Restart the server. Players will be offered the resource pack, which is needed to see the custom textures

<!-- Add your image links, then remove this line and the closing arrow line
## Preview

![Bundle Belt worn](IMAGE_URL)
![Bundle Belt storage](IMAGE_URL)
-->

## Modpacks

You are free to use this mod in public and private modpacks.


## Development

This mod was developed according to the AI:R policy from the [0rwx AI use specification](https://0rwx.com/). This means AI tools have been given read-only access to the project, but all code, models, and textures have been created by hand.

This is my first try at making a Minecraft mod. I used AI as a teacher to help me learn how to code. Hope you guys love it!

## Credits

The original [Bundle Belts](https://modrinth.com/mod/bundle-belts-jabs-fixed-addon) was created by **Squidgical** and released under CC0-1.0 ([source code](https://github.com/Squidgical/bundle_belts)).
