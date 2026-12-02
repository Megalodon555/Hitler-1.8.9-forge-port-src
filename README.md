# Hitler 1.9 for Forge 1.8.9

A client-side Forge port of **Hitler 1.9**, a classic ghost client originally built against MCP 1.8. The port follows the behavior recoverable from the original client sources.

## Credits

- **Keplerqq** — Forge port and rewrite.
- **ProMcHacks** — original MCP 1.8 client.

## Installation

1. Install **Minecraft Forge 1.8.9**, build **11.15.1.2318**, and select **Java 8** for that game profile.
2. Put `hitler-1.9.0.jar` in that profile's `mods` directory.
3. Join a world, open the pause menu, and click the centered mod button. As in the original, the button appears when Minecraft's Snooper setting is enabled.

## Modules and controls

| Module | Behavior |
| --- | --- |
| **Reach** | Changes the entity-picking distance in survival from 3.0 to a configurable 3.0–4.0 blocks. |
| **KeepSprint** | Keeps sprinting after an attack that would normally reset it. Vanilla horizontal slowdown still applies. Enabled by default. |
| **Blockhit** | Adds the swing animation to first-person sword blocking. Enabled by default. |
| **Sens** | Temporarily halves mouse sensitivity while the crosshair points at an entity. |
| **Triggerbot** | Attacks valid crosshair targets at the original tick interval. |
| **Velocity** | Scales all three components of incoming player velocity packets from 0% to 100%. |
| **NoSlowDown** (`SlowDown`) | Sets the movement input multiplier while using an item. |
| **AutoClicker** | Uses the original randomized click interval while the attack binding is held, with a configurable 2–15 CPS setting. |
| **Criticals** | Reproduces the original four pre-attack position requests and its send-queue rewrite. This does not guarantee a critical hit. |
| **Aimbot** | Turns horizontally toward nearby visible players while the attack binding is held and no entity is under the crosshair. |
| **Sprint** | Starts sprinting when the forward binding is held. Enabled by default. |
| **Xray** | Uses the original block allowlist, face visibility rule and brightness changes. |
| **FastMine** | Applies local Haste; the server still decides when a block breaks. |
| **BreakDelay** | Clears the client-side delay between block breaks. |
| **Freecam** | Leaves a local body at the starting position, moves the view through terrain and filters the original set of outbound packets until disabled. |
| **External Radar** | Opens a Swing window with player counts within 10, 30 and 50 blocks, the selected nearby player's name and their horizontal angle. |
| **Status** | Preserves the original menu toggle. The original bytecode does not connect it to a status display. |
| **`o`** | Applies the original horizontal offset to queued position packets while the local player swings their arm. |
| **Disable/Destruct** | Disables the modules, closes the radar, restores client state and removes the pause-menu entry until Minecraft restarts. The vanilla **Statistics** button also triggers this, as in the original. |

## Implementation

Each module lives in its own Java file. Forge events handle the pause-menu entry and connection lifecycle; a Netty handler handles inbound Velocity and outbound Freecam filtering. Module settings use a native `GuiScreen`, and the radar is a separate Swing `JFrame`.

The original client directly changed Minecraft classes. This release adds small Forge coremod hooks for places without equivalent events in 1.8.9, such as entity picking and block face rendering. The mod and hooks ship in one JAR.

## Building from source

Point `JAVA_HOME` at a **JDK 8** installation. From the project root on Linux or macOS:

```sh
./gradlew setupDecompWorkspace
./gradlew build
```

In PowerShell on Windows:

```powershell
.\gradlew.bat setupDecompWorkspace
.\gradlew.bat build
```

The first command prepares the legacy ForgeGradle workspace. The distributable is **`build/libs/hitler-1.9.0.jar`**. The `-sources.jar` is for reading the source and does not go in `mods`.
