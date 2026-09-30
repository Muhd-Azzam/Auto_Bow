# Auto Bow (Minecraft Fabric Mod)

A client-side Minecraft mod designed for mob farms (such as high-height mob drop chutes). It automatically charges and releases your bow at full power, includes intelligent durability protection to prevent your bow from breaking, and allows quick toggling and configuration.

---

## 🎯 Features

1. **Auto-Shoot Mechanics**:
   - Automatically draws and fires your bow at maximum charge (`20 ticks` = 1.0s, guaranteed critical hits).
   - Fires continuously towards your crosshair (ideal for shooting down mob farm chutes or through slabs/trapdoors).
   - Configurable delay between shots (default: `3 ticks`) to ensure stable server synchronization.
   - Automatically pauses if you open a GUI (chat, inventory, pause menu, etc.).

2. **Bow Durability Protection**:
   - **Protection Threshold**: Automatically halts shooting if your bow drops to or below the safety threshold (default: `10 durability` remaining).
   - **Auto-Switch Bow**: If enabled, the mod will seamlessly swap to another healthy bow from your hotbar or backpack inventory when the current one gets low.
   - **Emergency Alert**: If no healthy bow is available, the mod immediately cancels charging, plays an alert sound, and warns you in chat.

3. **Ammo Detection**:
   - Detects whether you have arrows (regular, spectral, or tipped) before drawing.
   - Action bar notification when out of arrows.

4. **HUD Overlay**:
   - Displays real-time status: `AutoBow: [ON]` or `[OFF]`
   - Displays current bow durability: e.g. `Bow: 354/384 (Min: 10)` with dynamic color coding (Green / Gold / Red).

5. **Standalone Config GUI & ModMenu Integration**:
   - Built-in settings screen accessible in-game via keybind or ModMenu.
   - Zero hard dependency on third-party config libraries.

---

## ⌨️ Controls & Keybindings

| Key / Command | Action |
|---|---|
| `B` | **Toggle Auto-Bow ON / OFF** |
| `O` | **Open Settings GUI** |
| `/autobow toggle` | Toggle Auto-Bow via command |
| `/autobow config` | Open Settings Screen via command |
| `/autobow threshold <value>` | Set minimum durability threshold (e.g. `/autobow threshold 15`) |
| `/autobow status` | View current configuration status in chat |

*(All keybindings can be changed in Options → Controls → Key Binds → Auto Bow)*

---

## ⚙️ Configuration Options

| Option | Default | Description |
|---|---|---|
| **Auto-Bow** | `OFF` | Master toggle to enable/disable auto-firing. |
| **Auto-Switch Bow** | `ON` | Automatically swaps to a spare bow in your inventory if current bow reaches low durability. |
| **Bow Protection** | `10 min dur` | Durability threshold at which auto-shooting stops (5, 10, 15, 20, 25, 50, 100). |
| **Targeting Mode** | `Continuous` | `Continuous`: fires continuously towards crosshair.<br>`Only On Mob`: only charges and shoots when crosshair is on a mob. |
| **Charge Time** | `20 ticks (Full)` | Bow draw time in ticks before releasing arrow (20 ticks = full power). |
| **Shot Delay** | `3 ticks` | Cooldown in ticks between consecutive shots. |
| **Warning Sound** | `ON` | Plays warning sound when bow is low and no spare bow is found. |
| **HUD Overlay** | `ON` | Shows on-screen status and durability indicator. |

---

## 🛠️ Build & Installation

- **JAR File**: `build/libs/auto_bow-1.0.0.jar`
- **Fabric Loader**: `>= 0.16.0`
- **Target Minecraft Version**: `1.21.11` (Client-side)
