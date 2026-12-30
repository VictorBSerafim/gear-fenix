# Gear Fenix

[![English](https://img.shields.io/badge/English-1f6feb?style=for-the-badge)](README.md)
[![Mudar para português](https://img.shields.io/badge/Portugu%C3%AAs-30363d?style=for-the-badge)](README.pt-BR.md)

A Paper 1.21.4 plugin that reworks armor, weapons and tools:

- **Gold** worth using, between iron and diamond, and its **rose gold** upgrade.
- **Enderite**, an End metal that upgrades netherite.
- **Coats:** sculk for diamond, gold for netherite and diamond for Enderite.

It was called Enderite Fenix up to version 1.2.0.

## Gold and rose gold

Golden pieces keep the game's looks and recipes, with new numbers. To make rose gold:

1. **Ingot:** craft 4 gold ingots with 4 copper ingots. You get 1 rose gold ingot.
2. **Upgrade:** in a smithing table, put 1 copper block in the template slot, then the golden piece and 1 rose gold ingot. Enchantments, name and trim stay, and wear keeps the same proportion.

Helmet, chestplate, leggings and boots, in this order:

| Armor | Iron | Gold | Rose gold | Diamond |
|---|---|---|---|---|
| Armor | 2 / 6 / 5 / 2 | 3 / 7 / 5 / 2 | 3 / 7 / 6 / 3 | 3 / 8 / 6 / 3 |
| Toughness per piece | 0 | 0.5 | 1 | 2 |
| Durability | 165 / 240 / 225 / 195 | 242 / 352 / 330 / 286 | 308 / 448 / 420 / 364 | 363 / 528 / 495 / 429 |

| Weapons and tools | Iron | Gold | Rose gold | Diamond |
|---|---|---|---|---|
| Durability | 250 | 800 | 1250 | 1561 |
| Mining speed | 6 | 6.5 | 7.5 | 8 |
| Sword damage | 6 | 6.25 | 6.75 | 7 |
| Axe damage | 9 | 9 | 9 | 9 |
| Axe attacks per second | 0.9 | 0.93 | 0.97 | 1 |
| Pickaxe damage | 4 | 4.25 | 4.75 | 5 |
| Shovel damage | 4.5 | 4.75 | 5.25 | 5.5 |
| Hoe attacks per second | 3 | 3.25 | 3.75 | 4 |

- Both mine everything up to diamond, but not obsidian.
- Both are still the best to enchant, with 25 on armor and 22 on tools, and still calm piglins.
- Golden pieces that already exist get the new numbers, with wear in the same proportion. So does everything in chests, ruined portals included, and on the ground.
- **Piglins and other mobs use the new gold too**, so they take more hits and hit harder.
- Golden pieces with their own name, looks or attributes, given by other plugins and datapacks, don't change.
- Both are repaired with normal gold ingots. Rose gold pieces can't be joined in a crafting grid, which would make them normal gold: use an anvil.
- Golden horse armor doesn't change.

## Getting Enderite

1. **Ore:** buried in the End stone of the outer islands, never touching the air. Only a netherite or Enderite pickaxe gets something out of it. Explosions don't destroy it.
2. **Fragment:** smelt the raw Enderite in a furnace or blast furnace.
3. **Ingot:** craft 4 fragments with 4 diamonds.
4. **Upgrade template:** found in End city chests. To copy it, put it at the top center, an End stone in the middle, a dragon scale at the bottom center and 6 netherite ingots in the other slots. You get 2.
5. **Upgrade:** in a smithing table, use the template, a netherite piece and 1 ingot. Enchantments, name, trim and wear stay.

The ore only appears in chunks generated after the plugin is installed.

## Enderite compared with netherite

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

The normal netherite armor keeps the game's own look, and Enderite armor has the same shape in its own colour. Armor trims show on both, worn and on the item icons.

## Coats: sculk, gold and diamond

Each one helps in the dimension where its armor is the best: sculk in the ancient cities, gold in the Nether and diamond in the End.

A coat goes on a finished piece in a smithing table and uses up one template per piece. Protection, damage and durability stay the same, and so does everything already on the piece.

| | Sculk, only on diamond | Gold, only on netherite | Diamond, only on Enderite |
|---|---|---|---|
| Template | 8 sculk blocks around 1 echo shard | 8 gold ingots around 1 diamond | 4 diamonds around 1 Enderite fragment |
| Smithing table | Template, piece and 1 echo shard | Template, piece and 1 gold ingot | Template, piece and 1 diamond block |
| Armor, one piece worn | Sculk sensors don't hear your steps, jumps and falls. Opening chests and other noises still count | Piglins leave you alone, as with golden armor. Opening their chests, breaking gold or hitting them still makes them angry | Endermen don't mind being looked at. They fight back if you hit them |
| Armor, full set | You don't get the Darkness of Wardens and shriekers | | Shulker bullets still hurt but don't make you float |
| Weapons and tools | Breaking blocks and hitting with them doesn't alert the sensors | Anvils cost 30% fewer levels, never less than 1 | They don't break. When worn out they stop working until repaired |

- **The coat comes off when the piece moves up to the next material.** Sculk diamond becomes plain netherite, and golden netherite becomes plain Enderite, ready for the next coat.
- Sculk doesn't fool the Warden, and stepping on a shrieker still sets it off.
- The winged chestplate also takes the diamond, and a diamond chestplate keeps it when joined with an elytra.
- Coated pieces can't be joined in a crafting grid, which would lose the coat. Repair them in an anvil.
- The discount doesn't help with work the anvil already refuses as too expensive.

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
2. If you used Enderite Fenix, stop the server, delete the old jar and rename the `plugins/EnderiteFenix` folder to `plugins/GearFenix`. In its `config.yml`, replace `url` and `sha1` with [this version's](resources/config.yml). Items players already have keep working.
3. Put [`gear-fenix-2.0.0.jar`](dist/gear-fenix-2.0.0.jar) in the server's `plugins` folder.
4. Restart the server.

Players are offered the textures when they join. **For players who decline them, worn Enderite, rose gold and coated armor, sculk diamond and golden netherite included, may be invisible** and the ore looks like deepslate. To make the textures mandatory, set `required: true` in `plugins/GearFenix/config.yml`. The same file has the amount of ore, the template chance, the void cooldown and the anvil discount. In-game texts are in Brazilian Portuguese.

Operators can get any item with `/gear <item>`, or one of each with `/gear tudo`. `/enderite` still works.

## How it works

Vanilla clients can't show new blocks, so the ore is infested deepslate lying on its side. The game never generates it that way and survival players can't get it. If you remove the plugin, upgraded pieces keep working, golden ones included, but fragments, ingots, templates and scales become trial keys.

## Planned

- Enderite bow.
- Enderite trident.

## Building

You need JDK 21 and the folder of a Paper 1.21.4 (build 232) server that has been started once.

```sh
./build.sh /path/to/jdk-21/bin /path/to/server
```

## Test status

Tested on local Paper 1.21.4 (build 232) servers with a simulated player: recipes, the gold and rose gold numbers of all nine pieces, the change of old gold, Enderite upgrades of all nine pieces, mining, ore generation, End city chests, the void rescue, the winged chestplate, dragon fights, and the three coats with sculk sensors, a Warden, piglins, Endermen, shulkers and anvils. The textures have not been checked on a real client yet.

## License

[MIT](LICENSE). The worn wings are based on Minecraft's elytra, and the armor, rose gold and coated pieces on its own ones; the item and ore textures were made with the help of an image AI. Not an official Minecraft product and not associated with Mojang or Microsoft.
