# Auto Bow (Minecraft Fabric Mod)

A client-side Minecraft mod designed for mob farms (such as high-height mob drop chutes). It automatically charges and releases your bow at full power, includes intelligent durability protection to prevent your bow from breaking, supports Mending & Infinity enchantments, features extended-range mob detection with trajectory drop compensation, and includes an interactive drag-and-drop customizable HUD.

---

## 🎯 Features

1. **Auto-Shoot Mechanics**:
   - Automatically draws and fires your bow at maximum charge (`20 ticks` = 1.0s, guaranteed critical hits).
   - Fires continuously towards your crosshair or only when mobs are targeted.
   - Configurable delay between shots (default: `3 ticks`).
   - Automatically pauses if you open any menu, chat, or inventory.

2. **Ballistic Trajectory & Gravity Drop Compensation**:
   - Accurately models Minecraft arrow physics (gravity drop and drag) to calculate the precise elevation angle required to hit long-distance targets.
   - **Smooth Targeting**: Fired with compensated angle without wrenching your camera away from the mob, keeping continuous firing uninterrupted!

3. **Bow Durability Protection & Smart Switching**:
   - **Protection Threshold**: Halts shooting if bow durability reaches or drops below the safety margin (e.g. `10 min dur`).
   - **Enchantment-Aware Switching**:
     - `Any Bow`: Switches to the best available healthy bow.
     - `Prefer Mending`: Prioritizes bows with Mending first.
     - `Prefer Infinity`: Prioritizes bows with Infinity first.
     - `Only Mending`: Only switches to bows with Mending.
     - `Only Infinity`: Only switches to bows with Infinity.
   - Searches your **Hotbar** first, then seamlessly swaps a healthy spare bow from your **Backpack Inventory** into your hand.

4. **Arrow & Ammo Safeguards**:
   - **Infinity Bows**: Checks for at least 1 regular arrow in inventory before drawing.
   - **Mending / Standard Bows**: Monitors arrow count. If arrows run out, Auto-Bow immediately pauses and alerts you to avoid dry firing.

5. **Extended Mob Detection Range (Slider)**:
   - Extended Range Slider (`4 to 64 blocks`) detects mobs all the way down deep chutes and drops.

6. **Interactive HUD Customization & Drag-and-Drop**:
   - **Corner Presets**: `Top-Left`, `Top-Right`, `Bottom-Left`, `Bottom-Right`.
   - **Drag & Drop Editor**: Click and drag the HUD box anywhere on your screen.
   - **Quick Toggle**: Press <kbd>H</kbd> or type `/autobow hud` to show or hide the HUD on the fly.

---

## ⌨️ Controls & Keybindings

| Key / Command | Action |
|---|---|
| <kbd>B</kbd> | **Toggle Auto-Bow ON / OFF** |
| <kbd>O</kbd> | **Open Auto-Bow Settings GUI** |
| <kbd>H</kbd> | **Toggle HUD Overlay ON / OFF** |
| `/autobow toggle` | Toggle Auto-Bow via command |
| `/autobow hud` | Toggle HUD Overlay via command |
| `/autobow move` | Open Interactive Drag-and-Drop HUD Screen |
| `/autobow config` | Open Settings Screen via command |
| `/autobow range <4-64>` | Set mob detection distance (e.g. `/autobow range 30`) |
| `/autobow trajectory` | Toggle Trajectory Drop Assist |
| `/autobow threshold <value>` | Set minimum durability threshold (e.g. `/autobow threshold 15`) |
| `/autobow status` | View current configuration status in chat |
