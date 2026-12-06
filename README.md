# 🏹 Auto Bow — Minecraft Fabric Mod (1.21.11)

A **client-side Minecraft Fabric mod** built for AFK mob farming and high-altitude drop chutes (*contohnya mob farm tinggi atau Ancient City*). Mod ni automatically charge & shoot bow at full power, protect bow daripada pecah dengan durability check & auto-switch, kira arrow gravity drop untuk long-range shots, dan ada customizable drag-and-drop HUD.

> **100% client-side** — boleh pakai dekat singleplayer ataupun multiplayer server tanpa perlu install dekat server.

---

## 📸 Screenshots & Demo

### In-Game Action & HUD Overlay (`images/Auto_Bow.png`)
![Auto Bow In-Game Action](images/Auto_Bow.png)

Dalam screenshot ni, player tengah shoot **Warden** dekat Ancient City guna Auto-Bow:
- **HUD Overlay** dekat *Bottom-Left* display real-time status:
  - `AutoBow: [ON]` — mod tengah active dan auto-shoot.
  - `Bow: 349/384 [Infinity]` — current bow durability sekali dengan enchantment tag.
  - `Ammo: ∞ (Ready)` — arrow status (*Infinity* atau total arrows yang tinggal dalam inventory).

### Settings & Customization Menu (`images/Mods_Menu.png`)
![Auto Bow Settings GUI](images/Mods_Menu.png)

Paparan **Auto-Bow Settings** GUI (boleh open tekan <kbd>O</kbd>, taip `/autobow config`, atau melalui **Mod Menu**):
- Semua settings dalam satu screen: **Auto-Bow**, **Auto-Switch Bow**, **Bow Protection** (`5–100 min dur`), **Switch Priority**, **Targeting Mode**, **Mob Range Slider** (`4m–64m`), **Trajectory Assist**, **Charge Time**, **HUD Position**, **Fire in Menus**, plus button **Drag / Move HUD...** dan **Configure Key Binds...**.

---

## ✨ Features

1. **Auto-Charge & Auto-Fire (`AutoBowController`)**
   - Automatically draw dan release bow pada full charge (`20 ticks` / 1.0s) untuk *maximum damage & critical hits*.
   - **Targeting Mode**:
     - `Continuous`: Shoot terus-menerus ke arah crosshair.
     - `Only On Mob`: Hanya shoot bila detect ada mob dalam range (*guna target lock supaya tembakan tak putus*).
   - **Fire in Menus**: Option untuk keep shooting walaupun tengah open inventory, chest, atau menu (*senang bila nak AFK mob farm sambil susun barang*).

2. **Ballistic Trajectory & Gravity Drop Compensation**
   - Simulate fizik arrow Minecraft (gravity `0.05/tick²` dan air drag `0.99/tick`) guna *binary search* supaya shot jarak jauh (up to 64 blocks) tetap kena target.
   - Send rotation packet (`PlayerMoveC2SPacket.LookAndOnGround`) masa release arrow dan terus restore camera pitch, so skrin takkan jerk ke atas.

3. **Bow Durability Protection & Smart Auto-Switch**
   - **Anti-Break Safeguard**: Auto stop shooting bila bow durability reach minimum limit (contoh: `10` atau `50` min durability) + bunyi warning & chat alert.
   - **Enchantment-Aware Auto-Switch**: Boleh auto-switch ke spare bow dalam *hotbar* atau *inventory* ikut priority:
     - `Any Bow` | `Prefer Mending` | `Prefer Infinity` | `Only Mending` | `Only Infinity`.

4. **Arrow & Ammo Safeguards**
   - **Infinity Bows**: Check dulu sama ada ada at least 1 *regular arrow* sebelum draw.
   - **Mending / Standard Bows**: Monitor arrow count dan auto stop kalau habis arrow supaya tak dry-fire.

5. **Customizable HUD & Drag-and-Drop Editor**
   - **Corner Presets**: `Top-Left`, `Top-Right`, `Bottom-Left`, `Bottom-Right`, atau `Custom / Drag`.
   - **Interactive Drag Screen**: Klik dan drag je kotak HUD ke mana-mana bahagian skrin.
   - **Quick Hide/Show**: Tekan <kbd>H</kbd> atau `/autobow hud` untuk hide/show HUD bila-bila masa.

---

## ⌨️ Controls & Commands

| Key / Command | Action |
|---|---|
| <kbd>B</kbd> | Toggle Auto-Bow **ON / OFF** |
| <kbd>O</kbd> | Open **Auto-Bow Settings GUI** |
| <kbd>H</kbd> | Toggle **HUD Overlay** (Show / Hide) |
| `/autobow toggle` | Toggle Auto-Bow via chat |
| `/autobow config` | Open settings menu |
| `/autobow move` | Open *Drag-and-Drop* screen untuk adjust posisi HUD |
| `/autobow hud` | Hide / show HUD |
| `/autobow range <4-64>` | Set mob detection range (in blocks) |
| `/autobow trajectory` | Toggle *Trajectory Drop Assist* |
| `/autobow threshold <value>` | Set minimum bow durability threshold |
| `/autobow menus` | Toggle *Fire in Menus* |
| `/autobow status` | Check current config status dekat chat |

---

## 🛠️ Tech Stack & Build

- **Language**: Java 21
- **Platform**: Minecraft `1.21.11` (Fabric Loader `0.19.5` + Fabric API `0.141.4+1.21.11`)
- **Build Tool**: Gradle + Fabric Loom `1.13.6`
- **Optional Integration**: Mod Menu (`17.0.0`)
- **Config Persistence**: JSON via Gson (`config/autobow.json`)

### Build from Source
```powershell
.\gradlew.bat build
```
Output JAR akan generate dekat `build/libs/auto_bow-1.0.0.jar`. Copy je file `.jar` tu masuk dalam folder `mods/` Minecraft (Fabric) korang.

---

## 👤 Author & License

- **Author**: Azzam — [github.com/Muhd-Azzam](https://github.com/Muhd-Azzam)
- **License**: [MIT License](LICENSE)
