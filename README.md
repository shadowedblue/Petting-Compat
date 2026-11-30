<p align="center">
  <img src="docs/logo.png" alt="Petting Compat logo" width="160">
</p>

<h1 align="center">Petting Compat</h1>

<p align="center">
  A compatibility add-on for the <b>Petting</b> mod: it makes Petting work on modded multi-part mobs and stops it from taking over clicks on mobs that have their own interactions.
</p>

<p align="center">
  <img alt="Minecraft 1.21.1" src="https://img.shields.io/badge/Minecraft-1.21.1-62B47A">
  <img alt="NeoForge 21.1" src="https://img.shields.io/badge/NeoForge-21.1-E87D24">
  <img alt="License MIT" src="https://img.shields.io/badge/License-MIT-blue">
</p>

---

## Features

### Multi-part mobs work
Some mobs are built from several hitboxes (NeoForge `PartEntity`). The Iron's Spells **Ice Spider** is one of them. A right-click on one of those extra hitboxes hits the *part*, not the mob, so Petting never sees it. Petting Compat passes the click on to the real mob, so you can:

- tame it with its golden treat
- open its inventory, make it sit, or ride it with Petting's keybinds
- use any other right-click interaction from any mod on it

### Ignore list
Some mobs have their own right-click system, for example **Modern Companions**, where you talk to companions. Petting can grab those clicks first. Mobs on the ignore list are left alone by Petting completely: no taming, no pet checks, no keybinds, no click handling. The click goes to the mob's own mod.

### Sneak right-click fix
Petting binds **Open Pet Inventory** to **Shift + Right Click** by default. While that binding exists, NeoForge never fires the normal *Use* key when you sneak, so you can't sneak-place blocks, shift-click containers, or sneak-interact with mobs (leads, Sophisticated Backpacks capture, ...). With Petting Compat, Shift + Right Click opens the pet inventory only when you're looking at your own tamed pet. Everywhere else it works as a normal sneak right-click.

### Ride button
The pet inventory gets a **Ride** button under the window. It does the same as Petting's Ride / Dismount Pet key, which is useful when that key (R by default) clashes with another mod's key. The server still checks that the pet is yours, saddled and close enough.

### Saddles no longer vanish
Petting only stores a pet's saddle if Petting already keeps data for that pet. A wolf tamed the vanilla way (with bones) and without a collar has none yet, so a saddle placed in its inventory was deleted. Petting Compat creates that data first, so the saddle stays.

## Configuration

`config/pettingcompat-common.toml`

```toml
# Use full IDs ("modid:mob") or a whole mod ("modid:*").
pettingIgnoredEntities = ["modern_companions:*"]
```

## Installation

- Requires **NeoForge 21.1.x** for **Minecraft 1.21.1**.
- Install it on **both the client and the server**. The click redirect runs on the server and the keybind fix runs on the client.
- [Petting](https://www.curseforge.com/minecraft/search?search=petting) is optional. Without it, the multi-part click redirect still works for other mods.

### Taming modded mobs

Petting decides which treat tames which mob through entity type tags (`data/petting/tags/entity_type/tames_with/<treat>.json`). Petting Compat makes the click reach the mob, and a datapack decides which treat it takes. Example:

```json
{
  "replace": false,
  "values": [
    { "id": "irons_spellbooks:ice_spider", "required": false }
  ]
}
```

Save it as `data/petting/tags/entity_type/tames_with/golden_eye.json` in a datapack.

## Building

```sh
./gradlew build
```

The jar ends up in `build/libs/`. You need Java 21.

## Credits

Petting Compat is an unofficial add-on. It is not affiliated with the Petting mod or its author.

## License

[MIT](LICENSE) © ShadowedBlue
