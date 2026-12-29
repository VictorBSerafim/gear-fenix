# Enderite Fenix

[![English](https://img.shields.io/badge/English-1f6feb?style=for-the-badge)](README.md)
[![Mudar para português](https://img.shields.io/badge/Portugu%C3%AAs-30363d?style=for-the-badge)](README.pt-BR.md)

A Paper 1.21.4 plugin that adds Enderite, an End metal that upgrades netherite armor, weapons and tools.

## Getting Enderite

1. **Ore:** buried in the End stone of the outer islands, never touching the air. Only a netherite or Enderite pickaxe gets something out of it. Explosions don't destroy it.
2. **Fragment:** smelt the raw Enderite in a furnace or blast furnace.
3. **Ingot:** craft 4 fragments with 4 diamonds.
4. **Upgrade template:** found in End city chests. To copy it, put it at the top center, an End stone in the middle, a dragon scale at the bottom center and 6 netherite ingots in the other slots. You get 2.
5. **Upgrade:** in a smithing table, use the template, a netherite piece and 1 ingot. Enchantments, name, trim and wear stay.

The ore only appears in chunks generated after the plugin is installed.

## Compared with netherite

| Piece | Change |
|---|---|
| Sword and axe | +1 attack damage |
| Pickaxe, axe, shovel and hoe | Mining speed 11 instead of 9 |
| Weapons and tools | Durability 2600 instead of 2031 |
| Chestplate and leggings | +1 armor each |
| Every armor piece | +1 toughness, +0.05 knockback resistance and about 25% more durability |
| Whole armor | Brings you back from the void to the last safe place, once every 20 minutes |

Enderite pieces are repaired with netherite ingots.

Armor trims stay when a piece is upgraded. All patterns show on the worn armor, and the item icon takes the colour of the trim material.

## Netherite armor

The texture pack also gives the normal netherite armor a more detailed look, in its original colours, both worn and as items. Armor trims work on it too. Nothing else about it changes, and players who decline the textures see the normal one.

## Dragon scale

When an Ender Dragon dies, every player who hurt it gets one scale, straight into the inventory. Nothing is given during the fight. Players who are away, dead or have a full inventory get theirs as soon as they can carry it. Dragons summoned again count too.

**Winged chestplate:** in a smithing table, put a scale in the template slot, then an Enderite chestplate and an elytra. The result protects like the chestplate, flies like the elytra and keeps the enchantments of both. This can't be undone. While you carry a chest with [Chestpack Fenix](https://github.com/VictorBSerafim/chestpack-fenix), the wings only show in flight.

## Hardcore Revive

With the [Hardcore Revive datapack](https://github.com/VictorBSerafim/hardcore-revive) installed, its two potions that last until death get late-game recipes:

| | | |
|---|---|---|
| Netherite ingot | Nether star | Dragon scale |
| First potion | Totem of Undying | Second potion |
| Enderite ingot | Enchanted golden apple | Enderite ingot |

| To craft | First potion | Second potion |
|---|---|---|
| Bedrock Essence (Resistance) | Turtle Master II | Fire Resistance (8:00) |
| Axolotl Blessing (Regeneration) | Regeneration II | Healing II |

Weaker or shorter versions of the potions don't work.

## Generated chests

Eyes of Ender and end crystals are taken out of every generated chest, including those added by datapacks, so players have to craft them. The list is in `tirar-dos-baus`, in the configuration.

## Installation

1. Back up your world.
2. Put [`enderite-fenix-1.0.4.jar`](dist/enderite-fenix-1.0.4.jar) in the server's `plugins` folder.
3. Restart the server.

Players are offered the textures when they join. **For players who decline them, worn Enderite armor may be invisible** and the ore looks like deepslate. To make the textures mandatory, set `required: true` in `plugins/EnderiteFenix/config.yml`. The same file has the amount of ore, the template chance and the void cooldown. In-game texts are in Brazilian Portuguese.

Operators can get any item with `/enderite <item>`, or one of each with `/enderite tudo`.

## How it works

Vanilla clients can't show new blocks, so the ore is infested deepslate lying on its side. The game never generates it that way and survival players can't get it. If you remove the plugin, upgraded pieces keep working, but fragments, ingots, templates and scales become trial keys.

## Planned

- Enderite bow.
- Enderite trident.

## Building

You need JDK 21 and the folder of a Paper 1.21.4 (build 232) server that has been started once.

```sh
./build.sh /path/to/jdk-21/bin /path/to/server
```

## Test status

Tested on local Paper 1.21.4 (build 232) servers with a simulated player: recipes, upgrades of all nine pieces, mining, ore generation, End city chests, the void rescue, the winged chestplate and dragon fights. The textures have not been checked on a real client yet.

## License

[MIT](LICENSE). The worn wings are based on Minecraft's elytra, and the item and ore textures were made with the help of an image AI. Not an official Minecraft product and not associated with Mojang or Microsoft.
