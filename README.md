# 🛡️ Hitler 1.9 — Forge 1.8.9 Port

A clean, modular **Minecraft Forge 1.8.9** port and rewrite of **Hitler 1.9** (originally distributed as a disguised MCP 1.8 client).  
Every module has been reverse-engineered, deobfuscated, and separated into its own standalone class while preserving the exact behavior of the original client.

---

## 👤 Credits

- **Keplerqq** — Reverse engineering, modular architecture rewrite, and Forge 1.8.9 port.
- **ProMcHacks** — Original MCP 1.8 client.

---

## 🚀 Installation

1. Download [`hitler-1.9.0.jar`](https://github.com/Megalodon555/Hitler-1.8.9-forge-port-src/releases/download/Hitler-1.9/hitler-1.9.0.jar).
2. Drop `.jar` into your `.minecraft/mods` folder.
3. Launch the game, join a world, press `ESC` to open the pause menu, and click the **Hitler** button *(note: as in the original client, Snooper Settings must be enabled in Minecraft options for the button to appear)*.

---

## 🧩 Modules & Features

### ⚔️ Combat
| Module | Description |
| :--- | :--- |
| **Reach** | Extends survival entity-picking distance from `3.0` up to `3.0–4.0` blocks. |
| **KeepSprint** | Prevents sprint reset when attacking entities *(vanilla horizontal slowdown still applies; enabled by default)*. |
| **Blockhit** | Restores 1.7-style sword block-hit swing animation in first-person view *(enabled by default)*. |
| **Sens** | Temporarily halves mouse sensitivity while hovering your crosshair over an entity. |
| **Triggerbot** | Automatically attacks valid targets under the crosshair at the original tick interval. |
| **Velocity** | Scales incoming knockback velocity packets (`0%–100%`). |
| **AutoClicker** | Simulates randomized clicks (`2–15 CPS`) while holding the attack button. |
| **Criticals** | Reproduces the original pre-attack packet position sequence. |
| **Aimbot** | Smoothly rotates horizontally toward nearby visible players while holding attack. |

### 🏃 Movement & Player
| Module | Description |
| :--- | :--- |
| **Sprint** | Automatically sprints whenever moving forward *(enabled by default)*. |
| **NoSlowDown** | Restores movement speed multiplier while using items (eating, blocking, bow). |
| **FastMine** | Applies client-side Haste effect to speed up block breaking. |
| **BreakDelay** | Removes the client-side cooldown delay between breaking blocks. |
| **o (Packet Strafe)** | Applies a slight horizontal position packet offset while swinging your arm. |

### 👁️ Render & Misc
| Module | Description |
| :--- | :--- |
| **Xray** | Highlights ores, chests, and spawners using the original block allowlist, face-culling hook, and fullbright gamma. |
| **Freecam** | Spawns a local client-side clone at your position, enables noclip camera flight, and filters outbound movement packets. |
| **External Radar** | Opens a separate Java Swing (`JFrame`) window displaying player counts within `10`, `30`, and `50` blocks, closest target name, and horizontal angle. |
| **Status** | Preserves the original GUI toggle *(no HUD overlay was implemented in the original bytecode)*. |
| **Disable / Destruct** | Self-destruct switch: disables all modules, closes the external radar, restores vanilla state, and hides the pause-menu button until game restart *(also triggered when clicking vanilla **Statistics**)*. |

---

## 🏗️ Architecture & Technical Notes

- **Modular Structure:** Each module resides in its own dedicated `.java` file instead of hardcoded static flags inside `Minecraft.java`.
- **Forge Events & Netty:** Pause-menu injection, client ticks, and connection lifecycle use native Forge events, while inbound `S12PacketEntityVelocity` scaling and outbound `Freecam` packet filtering run through a lightweight Netty channel handler.
- **Coremod Hooks:** Minimal ASM/coremod hooks are bundled in the same JAR for mechanics that lack native Forge 1.8.9 events (custom reach raycasting and Xray block face visibility).
- **UI:** Native `GuiScreen` configuration menu paired with an external Swing `JFrame` radar window.

---

## 🛠️ Building from Source

Make sure **JDK 8** is installed and set as your `JAVA_HOME`.

### Windows (CMD)
```cmd
gradlew build
```

### Windows (PowerShell)
```powershell
.\gradlew.bat build
```

### Linux / macOS
```bash
./gradlew build
```

The compiled mod will be generated at **`build/libs/hitler-1.9.0.jar`** *(ignore the `-sources.jar` file when copying to your `mods` folder)*.

---

## ⚠️ Disclaimer

This repository is published strictly for **educational, archival, and reverse-engineering research purposes**. Do not use it on multiplayer servers where client modifications are prohibited.
