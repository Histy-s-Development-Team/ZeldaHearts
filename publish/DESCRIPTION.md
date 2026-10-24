# Zelda Hearts

**Ever wanted your hearts to take up less space?**

Zelda Hearts turns your health bar into _Legend of Zelda_-style hearts. Each heart holds **4 health** and fills a quarter
at a time, so the same health takes half the room. Grow your max health the classic way: collect **Heart Pieces**, combine
them into **Heart Containers**, and earn more hearts as you adventure.

Built for modpacks: the heart bar works with the HUD mods and health systems you're likely already running.

---

## ❤️ Features

### Quarter hearts
- Every heart holds 4 health and shows full, ¾, ½ and ¼ states.
- Status looks for **poison**, **wither** and **freezing**, plus **hardcore** hearts.
- Optional **Malice hearts**: purple wither hearts inspired by _Tears of the Kingdom_, easier to read than black.
- Your armor gets the same treatment: a row of quarter armor icons.

### Heart Pieces & Heart Containers
- New players start with **3 hearts** (12 health), configurable.
- **Heart Pieces** have a small chance to drop from mobs (zombies and skeletons by default).
- Combine **4 Heart Pieces** into a **Heart Container**.
- **Every boss** drops a Heart Container, detected automatically: the Ender Dragon, the Wither and modded bosses (for example The Aether's and The Undergarden's). A boss a mod didn't mark as one can be added in the config.
- Use a Heart Container to gain a heart permanently. Your extra hearts are kept through death.
- The `doHeartContainer` game rule switches the whole progression system on or off per world.

### A HUD that plays nice
- The hearts and armor are proper HUD layers: they stack correctly with everything else above your hotbar.
- They hide with **F1** and in Creative and Spectator, like vanilla.

---

## 🧩 Mod compatibility

Every integration is **optional**: it only loads when that mod is installed, and each one can be turned off in the
client config.

| Mod | What you get |
| --- | --- |
| **AppleSkin** | The "health restored by this food" preview flashes as quarter hearts, lined up with your Zelda hearts. |
| **Overflowing Bars** | Health and armor stack into a single row the Overflowing Bars way, with its row counter and settings. Each extra layer gets its own colour, or switch to Overflowing Bars' classic orange/cyan. |
| **The Aether** | Life Shards give your first hearts a silver aura that sits over any heart colour and fades as you take damage. With Overeating Plus, the aura follows the shape of fat hearts too. |
| **Legendary Survival Overhaul** | Broken hearts and shield health join the Zelda bar as quarter hearts. |
| **The Undergarden** | Virulence turns your hearts purple. |
| **Eidolon: Repraised** | Ethereal hearts appear as lavender quarter hearts, and Chilled frosts over your hearts. |
| **Farmer's Delight** | The Comfort sheen sweeps across your hearts while it heals you. |
| **Overeating Plus** | Fat armor layers over your hearts using Overeating's own fat heart, cut into quarters. Over normal hearts it keeps Overeating's orange; over poisoned, withered, frozen and other hearts, and over each Overflowing Bars layer, it takes that heart's color. Fat armor builds up while you're at full health. |
| **Tough As Nails** | Hyperthermia shows overheated hearts. Hypothermia freezes them. |
| **Cold Sweat** | Shows frozen hearts. |

---

## ⚙️ Configuration

**Client** (`Zelda Hearts Client.toml`, also editable in-game from the Mods menu)
- Zelda hearts on or off
- Malice hearts
- Zelda armor row
- Each mod integration, plus the Overflowing Bars layer colors

**Server** (`Zelda Hearts Server.toml`)
- Starting health and health per Heart Container
- Which mobs drop Heart Pieces, and how often
- Automatic boss detection on or off, extra bosses to include, and how often bosses drop Heart Containers, all using #c:bosses as the automatic tag.

---

## 📋 Requirements

- **Minecraft** 1.21.1
- **NeoForge** 21.1.232 or newer
- Install on **both client and server** (it adds items and a game rule).

---

## 🙏 Credits

Zelda Hearts was originally created by **Dogthehog007** using MCreator.