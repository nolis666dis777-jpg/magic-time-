# Arcane Science (NeoForge, Minecraft 1.21.1)

A fan-made magic mod inspired by the modern magic of *Mahouka Koukou no Rettousei*.

**Status:** not yet compiled or play-tested.

## Build
1. Install JDK 21.
2. In this folder run `./gradlew build` (Windows: `gradlew.bat build`). The first run downloads Minecraft and NeoForge.
3. Copy `build/libs/arcanescience-0.1.0.jar` into your `mods` folder.

To test without installing: `./gradlew runClient`.

If the build fails, copy the error output back into the chat.

## How to play
1. Mine **Psion Crystal Ore** (found underground, glows faintly; needs a stone pickaxe or better).
2. Keep a **Psion Shard** in your inventory and sleep through the night. You wake with a Dream Journal.
3. Craft a **CAD** and at least one **thesis**, then right-click the thesis.
4. Hold right-click with the CAD to load a spell. Sneak + right-click changes spell.
5. Lost the journal? Sneak + right-click a shard.

## Recipes
| Item | Ingredients |
|---|---|
| CAD | Top row: iron, iron, iron. Middle: redstone, psion shard. Bottom left: iron |
| Every thesis | Book + psion shard + the item below (any arrangement) |
| Acceleration and Weight | Feather |
| Movement and Oscillation | Snowball |
| Convergence and Dispersion | Glass bottle |
| Absorption and Release | Redstone dust |
| Perception | Spider eye |
| Non-Systematic | Amethyst shard |

## Spells
| Discipline | Spell | Effect |
|---|---|---|
| Acceleration and Weight | Self Acceleration | Dash where you look |
| | Weight Reduction | High jumps and slow falling for 30 s |
| | Gravity Press | Slam and slow a target |
| Movement and Oscillation | Repulsion | Throw back everything near you |
| | Flash Freeze | Freeze a creature, water or lava |
| | Thermal Oscillation | Burn a creature, smelt dropped items, boil water, melt ice |
| Convergence and Dispersion | Air Bullet | Ringed blast of compressed air at the aimed point |
| | Convergence | Pull items and creatures to one point |
| | Dispersal | Break a soft or medium block at range |
| Absorption and Release | Transmutation | Change common blocks (cobblestone, gravel, sand, clay, etc.) |
| | Catalysis | Speed up plant growth |
| | Discharge | Electric shock that arcs to 3 more targets |
| Perception | Information Sight | The world darkens, nearby creatures glow; night vision |
| Non-Systematic | Psion Bullet | Strip effects, weaken and interrupt a target |
| | Sequence Breaker | Around the aimed point: interrupt CAD casts and remove beneficial effects |
| | Psion Armor | Blue aura: strength, resistance and speed for 10 s |
| | Psion Shell | Barrier that destroys nearby projectiles, pushes enemies back and adds absorption |

Spells that hit creatures also affect players and pets.

## Devices and weapons
| Item | What it does | Recipe |
|---|---|---|
| Specialized CAD | Locks to the discipline of its first cast; loads and recovers twice as fast | Like the CAD, with gold in place of iron |
| Long-Range CAD | 64 block reach; slower and costs 50% more | CAD + spyglass + shard |
| Orrery CAD | All disciplines; 25% cheaper and faster; hoops glow while loading | CAD in the middle, diamonds left and right, amethyst above and below, gold in the corners |
| Hand of the Haven: Mercy | All disciplines; each cast heals one heart | CAD + diamond + golden apple + quartz |
| Hand of the Haven: Judgment | All disciplines; 40 block reach | CAD + diamond + blaze powder + obsidian |
| Inertial Greatsword | Right-click: 6 s of fast, extra-heavy hits (30 psions) | Four iron in a square (top right), shard bottom left |
| Phase Edge | Hits add armor-ignoring damage (6 psions) | Diagonal: iron top right, quartz middle, shard bottom left |
| Flying Knives | Strikes up to 5 hostile mobs in front of you (20 psions) | Iron in the four corners, shard in the middle |

## Not in this version
Outer-systematic (spirit and mind) magic, Ancient Magic with talismans, superpowers, thought-operated CADs and strategic-class spells.
