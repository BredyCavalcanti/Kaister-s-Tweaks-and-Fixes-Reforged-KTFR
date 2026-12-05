# Compatibility

This page lists the targeted fixes and compatibility integrations currently implemented in KTFR.

## Integration behavior

**Every KTFR compatibility integration is optional.** KTFR does not require the target mods listed on this page as global dependencies. Each integration is gated by the presence of its target mod or mods and is applied only when all required target mods for that specific fix are installed.

For combinations, this means every listed mod must be present for that particular integration to activate (for example, Legendary Tooltips + Relics, Client Tweaks + Balm, or Nightfall + Epic Fight). If a target mod is absent, its integration remains inactive. Only the Minecraft loader and the supported Minecraft version are required to run KTFR.

The Forge and NeoForge implementations use separate mixin configurations and loader checks. The compatibility matrix below identifies which game line each fix applies to.

## Status legend

- **In-game tested** — the behavior has been reproduced and confirmed in Minecraft.
- **Implemented** — a targeted patch is present in the source; in-game confirmation is not recorded here.

A successful CI build verifies compilation and archive structure only. It does not automatically promote an entry to **In-game tested**.

## Minecraft and loader support

| Minecraft | Loader | KTFR support |
|---|---|---|
| 1.20.1 | Forge | Supported |
| 1.21.1 | NeoForge | Supported |

The project is built as one multiloader universal JAR. Forge and NeoForge implementations are kept separate inside the archive.

## Compatibility matrix

| Target mod(s) | Minecraft / loader | Supported behavior | Status |
|---|---|---|---|
| Simply Bows + Infinity | 1.20.1 Forge; 1.21.1 NeoForge | Treats Infinity as infinite ammunition for Simply Bows bows; fired arrows cannot be picked up. | Implemented |
| Simply Bows + Endless Quiver | 1.20.1 Forge; 1.21.1 NeoForge | Treats Apothic Enchanting/Apotheosis Endless Quiver as infinite ammunition for Simply Bows bows; fired arrows cannot be picked up. | Implemented |
| Simply Bows + Relics quivers | 1.21.1 NeoForge | Makes Relics quivers available to Simply Bows' ammunition lookup. | **In-game tested** |
| Simply Bows + Supplementaries quivers | 1.21.1 NeoForge | Makes Supplementaries quiver ammunition available to Simply Bows. Uses the quiver's selected arrow stack so normal ammunition consumption updates the real quiver. | **In-game tested** |
| Simply Bows — Homing Arrow | 1.20.1 Forge; 1.21.1 NeoForge | Preserves potion effects from the source arrow when a Homing Arrow is created. | Implemented |
| Simply Bows — multi-projectile bows | 1.21.1 NeoForge | Applies Endless Quiver's infinite-ammunition behavior to custom ammunition checks, including the Ice Bow's multi-arrow path. | Implemented |
| Simple Storage Network | 1.20.1 Forge; 1.21.1 NeoForge | Fixes shift-crafting with stackable ingredients and crafting remainders. Only the required ingredient amount is consumed; unused ingredients remain in the grid and container items are returned to the player or dropped if the inventory is full. | Implemented |
| Curios | 1.20.1 Forge; 1.21.1 NeoForge | Guards `DynamicStackHandler` against invalid or stale slot indices when reading or writing previous slot contents. | Implemented |
| Legendary Tooltips + Relics | 1.21.1 NeoForge | Prevents a client tooltip crash caused by Legendary Tooltips referencing a Relics API package removed in the 1.21 line. The affected Relics tooltip decoration hook is safely disabled. | Implemented |
| Torchmaster | 1.21.1 NeoForge | Allows vanilla walls and fences to connect to a wall-mounted Feral Flare Lantern when its facing is directed toward them. | **In-game tested** |
| Client Tweaks + Balm | 1.21.1 NeoForge | Prevents an initialization-time null configuration access by supplying Client Tweaks' declared defaults until Balm has an active config. | Implemented |
| GTBC SpellLib | 1.21.1 NeoForge | Makes the summon-health helper safe to call more than once by ignoring an already-present identical attribute modifier. | Implemented |
| Epic Fight + Epic Fight: Avalon | 1.21.1 NeoForge | Supplies the legacy `yesman.epicfight.api.client.neoevent.PrepareModelEvent` type expected by Avalon 21.12.6.2 and forwards it to Epic Fight's current prepare-model hook. | Implemented |
| Nightfall + Epic Fight — Yamato Dodge | 1.21.1 NeoForge | Provides Yamato Dodge with a dedicated registered integer jump counter, redirecting its access away from the problematic Epic Fight jump-count holder. | Implemented |
| Spore:SRP! — enchantment lookup | 1.21.1 NeoForge | Replaces Spore:SRP!'s obsolete static enchantment-registry lookup with the stack's data-driven enchantment component. | **In-game tested** |
| Spore:SRP! — environment config | 1.21.1 NeoForge | Safely returns declared config defaults when client environment handlers read config values before NeoForge finishes loading them. | **In-game tested** |
| Spore (base mod) — menu music | 1.21.1 NeoForge | Delays menu-music player initialization until the `spore:once_here` sound event is registered, avoiding an early client initialization failure. | **In-game tested** |
| Wings | 1.21.1 NeoForge | Prevents a brewing-stand input check from crashing when a tested item does not contain the `POTION_CONTENTS` data component. Items without potion contents are rejected as invalid inputs. | **In-game tested** |

## Integration details

### Simply Bows

KTFR extends Simply Bows' infinite-ammunition checks so enchanted bows can use Infinity-style ammunition behavior.

- **Infinity:** supported without changing vanilla Infinity's normal behavior.
- **Endless Quiver:** recognized as infinite ammunition. The enchantment registry ID differs by game line:
  - Forge 1.20.1: `apotheosis:endless_quiver`
  - NeoForge 1.21.1: `apothic_enchanting:endless_quiver`
- **Arrow pickup:** arrows fired with Infinity or Endless Quiver are marked as creative-only pickup.
- **Homing Arrows:** potion contents/effects are carried over from the source arrow.
- **Relics and Supplementaries quivers:** their arrow stacks are exposed to Simply Bows on NeoForge 1.21.1. Both integrations have been tested in-game.
- **Multi-projectile bows:** the NeoForge patch also covers the Ice Bow's custom infinite-ammunition check.

The quiver integrations do not make Relics or Supplementaries mandatory dependencies.

### Simple Storage Network

The shift-crafting patch addresses a stack-remainder bug: when a recipe consumes one item from a stack and returns a container, the entire ingredient stack must not be replaced by that container.

KTFR consumes one ingredient, keeps the remaining stack in the crafting grid, and returns the container item to the player's inventory. If it cannot fit, the container is dropped instead.

### Curios

The patch guards the previous-stack accessors in Curios' `DynamicStackHandler`. Invalid slot indices return an empty stack or skip the invalid write instead of throwing an index exception.

### Legendary Tooltips + Relics

On NeoForge 1.21.1, the Relics tooltip hook in the affected Legendary Tooltips integration refers to an outdated Relics API package. KTFR replaces that hook with a safe fallback to prevent the crash. This means that this specific Relics tooltip decoration is disabled while the patch is active.

### GTBC SpellLib

The summon-health helper can attempt to add an attribute modifier that is already present. KTFR checks for the modifier first and only adds it when missing.

### Epic Fight + Epic Fight: Avalon

Avalon 21.12.6.2 was compiled against the older `yesman.epicfight.api.client.neoevent.PrepareModelEvent` package. KTFR supplies a compatibility class at that legacy name and forwards event data to Epic Fight's current `PREPARE_MODEL_TO_RENDER` hook. This is a compatibility bridge, not a bundled copy of Avalon or Epic Fight.

The compatibility mixins activate only when **both Epic Fight and Epic Fight: Avalon** are installed.

### Nightfall + Epic Fight — Yamato Dodge

KTFR includes a Nightfall-specific compatibility patch for Yamato Dodge on NeoForge 1.21.1.

- Registers a KTFR-owned skill-data key in Epic Fight's skill-data registry.
- Uses an integer codec and an initial value of `0`.
- Restricts the key to Nightfall's `YamatoDodge` skill.
- Redirects Yamato Dodge's accesses to Epic Fight's global `JUMP_COUNT` holder to the dedicated key.
- Does not replace or redirect Murasama Dodge's own Nightfall data key.

**Target versions:** Nightfall 3.4.0 and Epic Fight 21.17.3.1 on Minecraft 1.21.1 / NeoForge. Nightfall's required Avalon dependency must remain installed; KTFR does not replace it.

Nightfall's own metadata declares these requirements for the 3.4.0 build:

| Requirement | Declared version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.219 or newer |
| Epic Fight | 21.17 or newer |
| Invincible | 21.15 or newer |
| Epic Fight: Avalon | 21.12.6.2 or newer |
| GeckoLib | 4.9.1 or newer |
| VIX | 1.0.9 or newer |
| AAA Particles | Optional, 2.2 or newer |

### Spore:SRP!

KTFR includes two separate Spore:SRP! fixes for NeoForge 1.21.1:

- **Enchantment lookup:** replaces the obsolete static registry lookup with the enchantments already stored in the item's data component, which is compatible with Minecraft 1.21's data-driven enchantment registry.
- **Environment configuration:** catches only the specific early-read config exception and returns the declared default for that call. Other exceptions are rethrown, and normal configured values are used after loading.

**Target:** Spore:SRP! 1.11.1-NEO on Minecraft 1.21.1 / NeoForge. Both fixes have been tested in-game.

### Spore (base mod)

Spore 2.2.0j can initialize its menu music player before the `spore:once_here` sound event has been registered. KTFR delays that initialization until the sound event is available, without suppressing unrelated client tick handlers.

**Target:** Spore 2.2.0j on Minecraft 1.21.1 / NeoForge. In-game tested.

### Torchmaster

KTFR allows vanilla walls and fences to visually connect to Torchmaster's wall-mounted Feral Flare Lantern when the lantern faces toward the connecting block.

**Target:** Torchmaster on Minecraft 1.21.1 / NeoForge. In-game tested.

### Client Tweaks + Balm

Balm can request Client Tweaks' active configuration before it has finished loading. KTFR supplies a default config object during that initialization window and lets normal configuration access continue once the active config is available.

**Target:** Client Tweaks 21.1.15 and Balm 21.0.67 on Minecraft 1.21.1 / NeoForge.

### Wings

Wings 2.1.6 checks whether a candidate brewing-stand input matches one of its potion recipes. Its `PotionMix.isInput` implementation assumes the candidate stack always has `DataComponents.POTION_CONTENTS`, but the brewing stand can test arbitrary modded items.

KTFR injects at the start of `PotionMix.isInput` and returns `false` when the stack is empty or lacks `POTION_CONTENTS`. Stacks with potion contents continue through Wings' original recipe check unchanged.

**Target:** Wings 2.1.6 on Minecraft 1.21.1 / NeoForge. In-game tested.

## Frozen / excluded work

The experimental Spore:SRP! + Torchmaster spawn-prevention integration is intentionally excluded from the active mixin configuration and release builds. It has not been verified in-game and remains preserved under `dev-archive/unfinished/spore-torchmaster-spawn-compat/`. This is separate from the tested Torchmaster Feral Flare Lantern connection fix listed above.

## Version scope

A compatibility entry applies only to the Minecraft version and loader shown in its row. Do not assume that a Forge patch automatically applies to NeoForge, or that a patch for one Minecraft release works on another release.

For a current build, check the repository's [Actions page](https://github.com/BredyCavalcanti/Kaister-s-Tweaks-and-Fixes-Reforged-KTFR/actions) and use the generated universal JAR.
