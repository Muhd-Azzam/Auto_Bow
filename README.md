# Auto Bow (Minecraft Fabric Mod)

A client-side Minecraft mod designed for mob farms (such as high-height mob drop chutes). It automatically charges and releases your bow at full power, includes intelligent durability protection to prevent your bow from breaking, supports Mending & Infinity enchantments, and features extended-range mob detection.

---

## 🎯 Features

1. **Auto-Shoot Mechanics**:
   - Automatically draws and fires your bow at maximum charge (`20 ticks` = 1.0s, guaranteed critical hits).
   - Fires continuously towards your crosshair or only when mobs are targeted.
   - Configurable delay between shots (default: `3 ticks`).
   - Automatically pauses if you open any menu, chat, or inventory.

2. **Bow Durability Protection & Smart Switching**:
   - **Protection Threshold**: Halts shooting if bow durability reaches or drops below the safety margin (e.g. `10 min dur`).
   - **Enchantment-Aware Switching**:
     - `Any Bow`: Switches to the best available healthy bow.
     - `Prefer Mending`: Prioritizes bows with Mending first.
     - `Prefer Infinity`: Prioritizes bows with Infinity first.
     - `Only Mending`: Only switches to bows with Mending.
     - `Only Infinity`: Only switches to bows with Infinity.
   - Searches your **Hotbar** first, then seamlessly swaps a healthy spare bow from your **Backpack Inventory** into your hand.

3. **Arrow & Ammo Safeguards**:
   - **Infinity Bows**: Checks for at least 1 regular arrow in inventory before drawing.
   - **Mending / Standard Bows**: Monitors arrow count. If arrows run out, Auto-Bow immediately pauses and alerts you to avoid dry firing.

4. **Extended Mob Detection Range (Slider)**:
   - Vanilla Minecraft raycast stops at only 3 blocks. In a mob farm chute, mobs can be 10–30 blocks down!
   - Auto-Bow includes an **Extended Range Slider (4 to 64 blocks)** that detects mobs all the way down deep chutes and drops.

5. **HUD Overlay**:
   - Real-time display: `AutoBow: [ON] / [OFF]`
   - Bow Durability: `Bow: 245/384 [Mending]` or `Bow: 120/384 [Infinity]` with dynamic colors (Green / Gold / Red).
   - Ammo Counter: `Ammo: 42 arrows` or `Ammo: ∞ (Ready)`

6. **In-Game Settings Screen & Keybinds**:
   - Access via keybind (`O`), chat command (`/autobow config`), or ModMenu.
   - Direct button to configure keybinds on the fly.

---

## ⌨️ Controls & Keybindings

| Key / Command | Action |
|---|---|
| `B` | **Toggle Auto-Bow ON / OFF** |
| `O` | **Open Auto-Bow Settings GUI** |
| `/autobow toggle` | Toggle Auto-Bow via command |
| `/autobow config` | Open Settings Screen via command |
| `/autobow range <4-64>` | Set mob detection distance (e.g. `/autobow range 30`) |
| `/autobow threshold <value>` | Set minimum durability threshold (e.g. `/autobow threshold 15`) |
| `/autobow status` | View current configuration status in chat |

---

## ⚙️ Configuration Options

| Option | Values / Default | Description |
|---|---|---|
| **Auto-Bow** | `OFF` / `ON` | Master toggle to enable/disable auto-firing. |
| **Auto-Switch Bow** | `ON` / `OFF` | Swaps to a spare bow in inventory when current bow drops to safety limit. |
| **Bow Protection** | `10 min dur` | Safety threshold at which shooting pauses (5, 10, 15, 20, 25, 50, 100). |
| **Switch Priority** | `Any Bow`<br>`Prefer Mending`<br>`Prefer Infinity`<br>`Only Mending`<br>`Only Infinity` | Prioritizes or restricts which enchanted bows to switch to. |
| **Targeting** | `Continuous` / `Only On Mob` | Continuous: fires straight at crosshair.<br>Only On Mob: fires only when mob is detected in crosshair. |
| **Mob Range** | `24m` (Slider: 4–64m) | Distance to scan for mobs down chutes or drop shafts. |
| **Charge Time** | `20 ticks (Full)` | Draw duration (20 ticks = full critical velocity). |
| **Shot Delay** | `3 ticks` | Delay between consecutive shots. |
| **Warning Sound** | `ON` / `OFF` | Audio alert on low durability or out of ammo. |
| **HUD Overlay** | `ON` / `OFF` | On-screen durability, ammo, and enchantment display. |
