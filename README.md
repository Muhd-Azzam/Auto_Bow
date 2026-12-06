# 🏹 Auto Bow — Minecraft Fabric Mod (1.21.11)

A **client-side Minecraft Fabric mod** built for AFK mob farming dan high-altitude drop chutes (*contohnya mob farm tinggi atau Ancient City*). It automatically draws and fires your bow at full power, protects your bow from breaking with smart durability checks & auto-switching, compensates for arrow gravity drop over long distances, and features a customizable drag-and-drop HUD.

> **Dibina khas untuk mob farm & kegunaan client-side** — boleh guna di singleplayer ataupun multiplayer server tanpa perlu install di server.

---

## 📸 Screenshots & Demo

### In-Game Action & HUD Overlay (`images/Auto_Bow.png`)
![Auto Bow In-Game Action](images/Auto_Bow.png)

Dalam screenshot ini, player sedang menembak **Warden** di Ancient City menggunakan mod Auto-Bow:
- **HUD Overlay** di bahagian *Bottom-Left* memaparkan status masa nyata (*real-time*):
  - `AutoBow: [ON]` — mod sedang aktif menembak secara automatik.
  - `Bow: 349/384 [Infinity]` — baki durability bow bersama tag enchantment.
  - `Ammo: ∞ (Ready)` — status anak panah (*Infinity* atau jumlah arrow dalam inventory).

### Settings & Customization Menu (`images/Mods_Menu.png`)
![Auto Bow Settings GUI](images/Mods_Menu.png)

Paparan **Auto-Bow Settings** GUI (boleh dibuka dengan kekunci <kbd>O</kbd>, `/autobow config`, atau melalui **Mod Menu**):
- Kawalan lengkap untuk **Auto-Bow**, **Auto-Switch Bow**, **Bow Protection** (`5–100 min dur`), **Switch Priority**, **Targeting Mode**, **Mob Range Slider** (`4m–64m`), **Trajectory Assist**, **Charge Time**, **HUD Position**, **Fire in Menus**, serta butang **Drag / Move HUD...** dan **Configure Key Binds...**.

---

## ✨ Features / Ciri-Ciri Utama

1. **Auto-Charge & Auto-Fire (`AutoBowController`)**
   - Menarik dan melepaskan bow secara automatik pada cas penuh (`20 ticks` / 1.0s) untuk *maximum damage & critical hits*.
   - **Targeting Mode**:
     - `Continuous`: Menembak berterusan ke arah crosshair.
     - `Only On Mob`: Hanya menembak apabila mob dikesan dalam jarak yang ditetapkan (menggunakan *target lock* supaya tembakan tidak terhenti).
   - **Fire in Menus**: Pilihan untuk terus menembak walaupun anda membuka inventory, chest, atau menu (*sesuai untuk AFK mob farm*).

2. **Ballistic Trajectory & Gravity Drop Compensation**
   - Mengira fizik anak panah Minecraft (graviti `0.05/tick²` dan *air drag* `0.99/tick`) menggunakan *binary search simulation* supaya tembakan jarak jauh (sehingga 64 blok) jatuh tepat ke sasaran.
   - Menghantar paket rotasi (`PlayerMoveC2SPacket.LookAndOnGround`) semasa melepaskan anak panah dan mengekalkan kedudukan kamera anda tanpa menyentak skrin (*no camera jerk*).

3. **Bow Durability Protection & Smart Switching**
   - **Anti-Break Safeguard**: Berhenti menembak secara automatik apabila durability bow mencecah had minimum (contoh: `10` atau `50` min durability) + amaran bunyi & mesej chat.
   - **Enchantment-Aware Auto-Switch**: Boleh bertukar secara automatik ke bow simpanan dalam *hotbar* atau *inventory* mengikut keutamaan:
     - `Any Bow` | `Prefer Mending` | `Prefer Infinity` | `Only Mending` | `Only Infinity`.

4. **Arrow & Ammo Safeguards**
   - **Infinity Bows**: Memastikan sekurang-kurangnya ada 1 *regular arrow* sebelum menembak.
   - **Mending / Standard Bows**: Memantau jumlah arrow dan menghentikan operasi jika kehabisan arrow.

5. **Customizable HUD & Drag-and-Drop Editor**
   - **Corner Presets**: `Top-Left`, `Top-Right`, `Bottom-Left`, `Bottom-Right`, atau `Custom / Drag`.
   - **Interactive Drag Screen**: Gerakkan kotak HUD ke mana-mana bahagian skrin dengan tetikus.
   - **Quick Hide/Show**: Tekan <kbd>H</kbd> atau `/autobow hud` untuk sorok/tunjuk HUD bila-bila masa.

---

## ⌨️ Controls & Commands

| Key / Command | Action / Fungsi |
|---|---|
| <kbd>B</kbd> | Toggle Auto-Bow **ON / OFF** |
| <kbd>O</kbd> | Buka **Auto-Bow Settings GUI** |
| <kbd>H</kbd> | Toggle **HUD Overlay** (Show / Hide) |
| `/autobow toggle` | Hidupkan / matikan Auto-Bow melalui chat |
| `/autobow config` | Buka menu tetapan |
| `/autobow move` | Buka skrin *Drag-and-Drop* untuk ubah posisi HUD |
| `/autobow hud` | Sorok / tunjuk HUD |
| `/autobow range <4-64>` | Tetapkan jarak pengesanan mob (dalam blok) |
| `/autobow trajectory` | Hidupkan / matikan *Trajectory Drop Assist* |
| `/autobow threshold <value>` | Tetapkan had minimum durability bow |
| `/autobow menus` | Toggle *Fire in Menus* |
| `/autobow status` | Paparkan status konfigurasi semasa di chat |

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
Output JAR akan dijana di `build/libs/auto_bow-1.0.0.jar`. Salin fail `.jar` tersebut ke dalam folder `mods/` Minecraft (Fabric) anda.
