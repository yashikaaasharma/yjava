# NeonGrid — Project Documentation

**Project Title:** NeonGrid — Real-Time Networked Multiplayer Lightbike Arena  
**Author:** Yashika Sharma  
**Date:** April 2026  
**Language:** Java 11+  
**Build System:** Gradle 9.x  
**Framework:** LibGDX 1.12.1 (LWJGL3 Backend)

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Objectives](#2-objectives)
3. [Technology Stack & Justification](#3-technology-stack--justification)
4. [System Architecture](#4-system-architecture)
5. [Advanced Java Concepts Used](#5-advanced-java-concepts-used)
6. [Package Structure & Class Reference](#6-package-structure--class-reference)
7. [Game Mechanics](#7-game-mechanics)
8. [Networking Protocol Design](#8-networking-protocol-design)
9. [AI Bot System](#9-ai-bot-system)
10. [Rendering Pipeline & Visual Effects](#10-rendering-pipeline--visual-effects)
11. [Procedural Audio Synthesis](#11-procedural-audio-synthesis)
12. [Data Structures & Algorithms](#12-data-structures--algorithms)
13. [How to Build & Run](#13-how-to-build--run)
14. [Potential Questions & Answers (Q&A)](#14-potential-questions--answers-qa)
15. [Future Enhancements](#15-future-enhancements)
16. [References](#16-references)

---

## 1. Project Overview

NeonGrid is a high-performance, real-time multiplayer arcade game inspired by the classic Tron lightbike concept. Two players control lightbikes that leave fatal neon trails behind them on a 2D grid. The objective is to survive longer than the opponent — any collision with a wall, your own trail, or the enemy trail results in elimination.

The game supports three distinct modes:
- **Local Practice (PvE):** Play against an AI bot with configurable difficulty (Easy, Medium, Hard).
- **Local PvP (Split-Screen):** Two players share a single keyboard with a split-screen viewport system.
- **Network Multiplayer:** A dedicated Client/Server architecture using raw TCP sockets for real-time online play.

The project demonstrates a strong command of **Advanced Java** concepts including multithreading, socket programming, concurrent data structures, real-time game loop engineering, and procedural content generation — all unified under a clean, modular architecture.

---

## 2. Objectives

| # | Objective | Status |
|---|-----------|--------|
| 1 | Build a real-time 2D multiplayer game entirely in Java | ✅ |
| 2 | Implement a Client/Server networking model using `java.net` sockets | ✅ |
| 3 | Use multithreading (`java.util.concurrent`) for asynchronous I/O | ✅ |
| 4 | Design and implement an AI opponent with multiple difficulty tiers | ✅ |
| 5 | Achieve 60 FPS rendering with neon/glow visual effects via OpenGL | ✅ |
| 6 | Implement procedural audio synthesis without external asset files | ✅ |
| 7 | Build a split-screen local multiplayer viewport system | ✅ |
| 8 | Use efficient data structures (circular buffers, 2D arrays) for game state | ✅ |

---

## 3. Technology Stack & Justification

| Technology | Role | Why This Choice? |
|---|---|---|
| **Java 11+** | Core programming language | University curriculum requirement; demonstrates OOP, concurrency, and networking in a single project |
| **LibGDX 1.12.1** | Game framework (rendering, input, audio) | Industry-standard Java game framework; provides native OpenGL access via LWJGL3 for hardware-accelerated 2D rendering at 60+ FPS |
| **LWJGL3** | Low-level OpenGL backend | Enables direct `glBlendFunc` calls for additive blending (neon glow effects) that Swing/JavaFX cannot achieve performantly |
| **Gradle** | Build automation | Handles dependency resolution, classpath management, and task execution; generates the Gradle Wrapper for zero-install portability |
| **`java.net.Socket` / `ServerSocket`** | Network transport layer | TCP sockets with `TCP_NODELAY` (Nagle's algorithm disabled) provide reliable, ordered delivery with minimal latency |
| **`java.util.concurrent`** | Thread-safe data exchange | `ConcurrentLinkedQueue` and `AtomicBoolean` enable lock-free communication between the network I/O threads and the game loop thread |
| **FreeType (via gdx-freetype)** | Font rendering | Generates crisp, anti-aliased vector fonts at any size at runtime from `.ttf` files, eliminating pixelated bitmap font scaling |

---

## 4. System Architecture

### 4.1 High-Level Architecture Diagram

```
┌──────────────────────────────────────────────────────────┐
│                      NeonGrid System                     │
├──────────────┬─────────────────────┬─────────────────────┤
│   SERVER     │     SHARED          │     CLIENT           │
│              │                     │                      │
│ NeonServer   │  Constants          │ DesktopLauncher      │
│   ↓          │  PlayerState        │   ↓                  │
│ ClientHandler│  MatchEngine        │ NeonGridGame          │
│   ↓          │   (Game Physics)    │   ├── MainMenuScreen  │
│ GameLoop     │                     │   ├── GameScreen      │
│              │                     │   ├── SettingsScreen  │
│              │                     │   ├── NetworkClient   │
│              │                     │   ├── BotAI           │
│              │                     │   └── ProceduralAudio │
└──────────────┴─────────────────────┴──────────────────────┘
```

### 4.2 Execution Flow

**Local Mode (Single JVM):**
```
DesktopLauncher → NeonGridGame.create() → MainMenuScreen
User clicks "Local Practice" → GameScreen created
GameScreen instantiates MatchEngine + BotAI locally
GameScreen.render() calls:
  1. botAI.update(delta)     — AI decision making
  2. localEngine.tick(delta) — Physics simulation
  3. drawWorld()             — OpenGL rendering
  4. handleInput()           — Keyboard polling
```

**Network Mode (Two JVMs):**
```
Host clicks "Network Host":
  1. Spawns NeonServer on a background Thread
  2. NeonServer.start() binds ServerSocket to port 8999
  3. Client connects via NetworkClient.connect("127.0.0.1")
  4. NeonServer.accept() creates a ClientHandler thread for each player
  5. Once 2 clients connect, GameLoop.start() begins the server tick loop

Per Server Tick (60 times/second):
  1. Drain each ClientHandler's ConcurrentLinkedQueue for inputs
  2. engine.submitInput() processes direction changes
  3. engine.tick(dt) advances physics
  4. broadcastState() serializes and sends state via DataOutputStream

Per Client Frame (60 FPS):
  1. NetworkClient.listenLoop() thread reads incoming bytes
  2. Updates currentPlayers[] array
  3. GameScreen.render() reads currentPlayers[] and draws
  4. User presses key → sendInput() writes 1 byte to server
```

### 4.3 Thread Model

| Thread | Location | Responsibility |
|---|---|---|
| **Main/GL Thread** | Client | LibGDX rendering loop, input polling, UI state |
| **Network Listen Thread** | Client (`NetworkClient`) | Blocking read on `DataInputStream`, updates shared `PlayerState[]` |
| **ClientHandler Thread (×2)** | Server | Blocking read on each client's socket, enqueues inputs into `ConcurrentLinkedQueue` |
| **GameLoop Thread** | Server | Fixed-timestep tick loop, drains input queues, advances `MatchEngine`, broadcasts state |
| **Server Accept Thread** | Client (when hosting) | Runs `NeonServer.start()` in background to avoid blocking the GL thread |
| **Audio Playback Threads** | Client (`ProceduralAudio`) | Short-lived threads that write PCM sample buffers to the `AudioDevice` |

---

## 5. Advanced Java Concepts Used

This section maps every Advanced Java topic used to **exactly where** it appears in the codebase, so you can point your professor directly to the relevant source code.

### 5.1 Multithreading (`java.lang.Thread`, `java.lang.Runnable`)

| Where | What |
|---|---|
| `ClientHandler.java` (line 13) | Implements `Runnable`; each connected client gets its own I/O thread via `new Thread(handler).start()` in `NeonServer.java` (line 32) |
| `NetworkClient.java` (line 46) | Spawns a dedicated listener thread: `listenThread = new Thread(this::listenLoop)` — uses a **method reference** as a `Runnable` |
| `MainMenuScreen.java` (line 146) | Spawns the server on a background thread using a **lambda expression**: `new Thread(() -> new NeonServer().start()).start()` |
| `ProceduralAudio.java` (lines 24, 38) | Each sound effect runs on a short-lived thread to avoid blocking the rendering pipeline |

### 5.2 Concurrent Data Structures (`java.util.concurrent`)

| Where | What |
|---|---|
| `ClientHandler.java` (line 21) | `ConcurrentLinkedQueue<Byte>` — a **lock-free, thread-safe FIFO queue** that allows the ClientHandler's I/O thread to enqueue input bytes while the GameLoop thread concurrently drains them without any explicit `synchronized` blocks |
| `NetworkClient.java` (line 22) | `AtomicBoolean connected` — provides **atomic read/write** guarantees for the connection flag shared between the listen thread and the main thread, avoiding race conditions without locks |

### 5.3 Socket Programming (`java.net`)

| Where | What |
|---|---|
| `NeonServer.java` (line 20) | `new ServerSocket(Constants.DEFAULT_PORT)` — binds a **TCP server socket** |
| `NeonServer.java` (line 24) | `serverSocket.accept()` — **blocking call** that waits for incoming client connections |
| `NeonServer.java` (line 25) | `socket.setTcpNoDelay(true)` — disables **Nagle's algorithm** to minimize packet coalescing latency |
| `NetworkClient.java` (line 40) | `new Socket(ipHost, Constants.DEFAULT_PORT)` — establishes a **TCP client connection** |

### 5.4 Binary I/O Streams (`java.io`)

| Where | What |
|---|---|
| `ClientHandler.java` (lines 27-28) | `DataInputStream` / `DataOutputStream` — wraps raw socket streams for reading/writing **primitive Java types** (`readByte`, `writeShort`, `writeInt`, `writeBoolean`) in a platform-independent binary format |
| `GameLoop.java` (lines 89-104) | `broadcastState()` serializes the entire game state into a **compact 15-byte packet** per tick (1 cmd byte + 4 state int + 2×(2 short + 1 byte + 1 boolean)) — far more efficient than Java Object Serialization |

### 5.5 Lambda Expressions & Method References (Java 8+)

| Where | What |
|---|---|
| `MainMenuScreen.java` (line 146) | `new Thread(() -> new NeonServer().start())` — **lambda expression** passed as `Runnable` |
| `NetworkClient.java` (line 46) | `new Thread(this::listenLoop)` — **method reference** used as `Runnable` |

### 5.6 Generics & Collections Framework

| Where | What |
|---|---|
| `NeonServer.java` (line 16) | `List<ClientHandler>` — **parameterized generic type** |
| `ClientHandler.java` (line 21) | `ConcurrentLinkedQueue<Byte>` — generic concurrent collection with **autoboxing** of `byte` → `Byte` |
| `GameScreen.java` (lines 46-47) | `List<Vector2>` backed by `LinkedList<>` — **diamond inference** |

### 5.7 Exception Handling & Resource Management

| Where | What |
|---|---|
| `NetworkClient.java` (lines 38-52) | `try-catch` around socket connection with graceful fallback returning `false` |
| `ProceduralAudio.java` (lines 14-19) | Defensive `try-catch` for hardware absence — audio engine degrades gracefully to silent mode |
| `GameScreen.java` (lines 72-87), `MainMenuScreen.java` (lines 52-76) | Font generation wrapped in `try-catch` with fallback to default `BitmapFont` |

### 5.8 Finite State Machine Pattern

The match lifecycle is modelled as a **deterministic finite automaton**:

```
  ┌─────────────────────┐       Player presses      ┌──────────────┐       Collision       ┌──────────────┐
  │ STATE_WAITING_FOR_   │ ───── direction key ──→   │ STATE_PLAYING │ ──── detected ────→  │ STATE_FINISHED│
  │ INPUT (0)            │                           │ (1)           │                      │ (2)           │
  └─────────────────────┘                           └──────────────┘                      └──────────────┘
```

- **Implementation:** `MatchEngine.java` lines 7, 29-33, 52, 110-114
- **Transitions:** `submitInput()` transitions `0 → 1`; `tick()` transitions `1 → 2`

### 5.9 Design Patterns

| Pattern | Where | Description |
|---|---|---|
| **State Pattern** | `NeonGridGame extends Game` | LibGDX's `Screen` system — `setScreen()` swaps between `MainMenuScreen`, `GameScreen`, `SettingsScreen` |
| **Observer/Listener** | `ClientHandler` → `GameLoop` | ClientHandler observes the socket, GameLoop polls the queue — a decoupled **Producer-Consumer** pattern |
| **Strategy Pattern** | `BotAI` difficulty levels | The same `makeDecision()` algorithm changes behavior based on the `difficulty` constant — reaction speed, danger distance, and homing instinct all vary |
| **Singleton (Static)** | `ProceduralAudio` | All methods are `static`; single `AudioDevice` instance shared across the application |

---

## 6. Package Structure & Class Reference

```
com.yashika.neongrid/
├── shared/                          (Shared between Client and Server)
│   ├── Constants.java               — All magic numbers, ports, speeds, modes
│   ├── PlayerState.java             — Player data + circular buffer trail history
│   └── MatchEngine.java             — Authoritative game physics engine
│
├── server/                          (Headless dedicated server)
│   ├── ServerLauncher.java          — Entry point (main method)
│   ├── NeonServer.java              — TCP ServerSocket connection acceptor
│   ├── ClientHandler.java           — Per-client I/O thread (Runnable)
│   └── GameLoop.java                — Fixed-timestep server tick loop + broadcast
│
└── client/                          (LibGDX graphical client)
    ├── DesktopLauncher.java         — Entry point (main method, fullscreen config)
    ├── NeonGridGame.java            — LibGDX Game lifecycle manager
    ├── MainMenuScreen.java          — Procedural UI with mode/difficulty selection
    ├── GameScreen.java              — Core renderer (split-screen, cameras, trails)
    ├── SettingsScreen.java          — Theme configuration UI
    ├── NetworkClient.java           — Socket client + listener thread
    ├── BotAI.java                   — Ray-casting AI controller
    └── ProceduralAudio.java         — Mathematical SFX synthesizer
```

**Total Source Files:** 12  
**Total Lines of Code:** ~1,200

---

## 7. Game Mechanics

### 7.1 Movement System
- Players move continuously at `200 pixels/second` (configurable in `Constants.BASE_SPEED`).
- Direction changes are restricted to 90° turns only — **180° reversals are blocked** to prevent instant self-collision (`MatchEngine.java` lines 41-44).
- A **Speed Boost** mechanic (activated via `SPACE` / `ENTER`) doubles the speed temporarily (`BOOST_MULTIPLIER = 2.0f`).

### 7.2 Collision Detection
The collision system uses **sub-pixel interpolation** to prevent tunneling at high speeds:

```java
int samples = (int) Math.ceil(moveDist);
for (int s = 1; s <= samples; s++) {
    float lerpX = oldX + (p.x - oldX) * ((float) s / samples);
    float lerpY = oldY + (p.y - oldY) * ((float) s / samples);
    // Check grid[ix][iy] at each interpolated sample...
}
```

This ensures that even at boost speed, the bike cannot "phase through" a 1-pixel-wide trail. Every pixel along the path is checked individually.

**Collision Types:**
| Type | Detection Method |
|---|---|
| Wall collision | Bounds check: `ix < 0 or iy < 0 or ix >= GRID_WIDTH or iy >= GRID_HEIGHT` |
| Trail collision | Boolean grid lookup: `grid[ix][iy] == true` |
| Self-collision prevention | Current pixel skip: `ix == lastIx && iy == lastIy → continue` |

### 7.3 Diminishing Trails (Circular Buffer)
Unlike classic Tron where trails are permanent, NeonGrid uses a **fixed-length circular buffer** in `PlayerState`:

```java
public static final int MAX_TRAIL_LENGTH = 1500;
public int[] histX = new int[MAX_TRAIL_LENGTH];
public int[] histY = new int[MAX_TRAIL_LENGTH];
public int histHead = 0;
public int histCount = 0;
```

When the buffer is full, the oldest pixel coordinate is erased from the collision grid (`grid[eraseX][eraseY] = false`), creating a Snake-like "fading tail" effect. This is a **zero-garbage-collection** data structure — no `ArrayList` resizing, no `new` allocations during gameplay.

### 7.4 Controls

| Mode | Player 1 | Player 2 |
|---|---|---|
| **Local Practice (Bot)** | Arrow Keys + SPACE (boost) | AI-controlled |
| **Local PvP (Split)** | W/A/S/D + SPACE (boost) | Arrow Keys + ENTER (boost) |
| **Network** | W/A/S/D or Arrows + SPACE | On separate machine |

---

## 8. Networking Protocol Design

### 8.1 Why Not Java Object Serialization?
Java's default `ObjectOutputStream` serializes class metadata, field names, and type descriptors alongside the data. For a game state sent **60 times per second**, this overhead is unacceptable. Our custom binary protocol transmits only raw primitive bytes.

### 8.2 Protocol Specification

**Client → Server (Input Packet):**
```
┌────────────┐
│ 1 byte:    │
│ input code │
│ (1-5)      │
└────────────┘
```
Total: **1 byte per input event**

**Server → Client (State Update Packet):**
```
┌──────────┬──────────┬─────────────────────────────────────────┐
│ 1 byte:  │ 4 bytes: │ Per player (×2):                        │
│ CMD_STATE│ state    │ 2 bytes x + 2 bytes y + 1 dir + 1 alive │
│ _UPDATE  │ (int)    │ = 6 bytes per player                    │
└──────────┴──────────┴─────────────────────────────────────────┘
```
Total: **17 bytes per tick** = 17 × 60 = **1,020 bytes/second** (~1 KB/s)

**Server → Client (Match Start):**
```
┌──────────┬──────────┐
│ 1 byte:  │ 4 bytes: │
│ CMD_MATCH│ playerId │
│ _START   │ (int)    │
└──────────┴──────────┘
```

**Server → Client (Match End):**
```
┌──────────┬──────────┐
│ 1 byte:  │ 4 bytes: │
│ CMD_MATCH│ winnerId │
│ _END     │ (int)    │
└──────────┴──────────┘
```

### 8.3 Latency Optimization
- `socket.setTcpNoDelay(true)` — Disables Nagle's algorithm so each 1-byte input packet is sent immediately rather than being buffered.
- `out.flush()` — Called after every write to force the OS to push the data.

---

## 9. AI Bot System

The `BotAI` class implements a **ray-casting obstacle avoidance algorithm** with difficulty-scaled parameters:

### 9.1 Core Algorithm: `castRay()`
The AI "looks ahead" in a given direction by stepping through the collision grid at 10-pixel intervals until it hits a wall or a trail, returning the distance to the nearest obstacle.

```java
private float castRay(float startX, float startY, byte dir) {
    // Step in the given direction until hitting wall or trail
    // Returns distance in pixels to nearest collision
}
```

### 9.2 Decision Making: `makeDecision()`
1. Cast a ray in the current forward direction.
2. If an obstacle is within the **danger zone**, cast rays left and right; turn toward the direction with more open space.
3. If safe, apply difficulty-specific secondary behaviors.

### 9.3 Difficulty Scaling

| Parameter | Easy | Medium | Hard |
|---|---|---|---|
| Decision interval | 500ms | 200ms | 50ms |
| Danger distance | 100px | 100px | 150px |
| Random wandering | 10% chance | None | None |
| Player homing | None | None | 20% chance — actively steers toward the human player's position |

The Hard bot's 50ms reaction time means it evaluates its surroundings **20 times per second**, combined with an aggressive homing instinct that attempts to cut off the player's escape routes.

---

## 10. Rendering Pipeline & Visual Effects

### 10.1 OpenGL Additive Blending
The signature neon glow effect is achieved through **additive alpha blending**:

```java
Gdx.gl.glEnable(GL20.GL_BLEND);
Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
```

Unlike standard alpha blending (`GL_ONE_MINUS_SRC_ALPHA`), additive blending **adds** color values together, causing overlapping translucent shapes to become brighter — exactly mimicking neon light emission.

### 10.2 Dual-Layer Trail Rendering
Each trail segment is drawn twice:
1. A **wide, faint** `rectLine` (width 15, alpha 0.2) — the outer glow
2. A **thin, bright** `rectLine` (width 4, alpha 0.9) — the inner core

This creates the illusion of a glowing neon tube without any shader programs or texture files.

### 10.3 Split-Screen Viewport System
For Local PvP, two `OrthographicCamera` + `FitViewport` pairs divide the screen:

```java
// Top half: Player 1's camera
viewport1.update(width, height / 2, false);
viewport1.setScreenY(height / 2);

// Bottom half: Player 2's camera
viewport2.update(width, height / 2, false);
viewport2.setScreenY(0);
```

Each camera independently tracks its respective player, with **edge clamping** to prevent the camera from showing void outside the arena.

### 10.4 Procedural Background Grid
The Main Menu renders a perspective-warped scrolling grid animation using pure trigonometry:

```java
float perspective = (float) Math.sin(time) * 10f;
for (int i = 0; i < width; i += 40) {
    shapeRenderer.line(i, 0, i + perspective * (i - width / 2f) * 0.01f, height);
}
```

---

## 11. Procedural Audio Synthesis

All sound effects are generated **mathematically at runtime** — zero external `.wav` or `.mp3` files.

### 11.1 Boost Sound (Ascending Sine Sweep)
```java
float freq = 200 + (float) Math.pow(i / (float)samples.length, 2) * 1500;
samples[i] = (float) Math.sin(2 * Math.PI * i * freq / 44100.0) * 0.15f;
```
- 250ms duration, 44.1 kHz sample rate
- Frequency sweeps from 200 Hz to 1700 Hz with a quadratic curve
- Produces a characteristic "power up" rising tone

### 11.2 Crash Sound (Decaying White Noise)
```java
float env = 1.0f - (i / (float)samples.length);
float noise = (float) (Math.random() * 2 - 1);
if (i % 3 == 0) noise = 0;  // Bitcrush effect
samples[i] = noise * env * env * 0.3f;
```
- 1 second duration
- Random noise with exponential amplitude decay (`env²`)
- Every 3rd sample zeroed for a "bitcrushed" gritty texture

Both sounds play on **dedicated background threads** to prevent audio buffer writes from blocking the render thread.

---

## 12. Data Structures & Algorithms

| Data Structure | Location | Purpose |
|---|---|---|
| **2D Boolean Array** (`boolean[2500][2000]`) | `MatchEngine.grid` | O(1) collision lookup for any pixel on the arena |
| **Circular Buffer** (`int[1500]` × 2) | `PlayerState.histX/histY` | O(1) insert and O(1) oldest-element erasure for trail management with zero GC pressure |
| **ConcurrentLinkedQueue** | `ClientHandler.inputQueue` | Lock-free FIFO for thread-safe producer-consumer pattern between network I/O and game logic |
| **LinkedList** | `GameScreen.p1Trail/p2Trail` | O(1) head removal for visual trail truncation in the renderer |
| **Fixed-Timestep Accumulator** | `GameLoop.start()` | `System.nanoTime()` delta accumulation ensures exactly 60 physics ticks per second regardless of frame rate |

### Key Algorithm: Sub-Pixel Interpolated Collision
Problem: At 400 px/s (boost speed), a single tick moves the bike ~6.67 pixels. A 1-pixel trail could be "skipped over."

Solution: Linear interpolation samples every pixel along the movement vector:
```
for each integer step s from 1 to ceil(moveDist):
    lerpX = oldX + (newX - oldX) * (s / totalSteps)
    check collision at (int)lerpX, (int)lerpY
```
This guarantees **zero collision tunneling**.

---

## 13. How to Build & Run

### Prerequisites
- **Java 11** or higher (JDK) installed and on PATH.
- Internet connection (first run only — to download Gradle + LibGDX dependencies).

### First-Time Setup
```cmd
setup.bat
```
This script:
1. Verifies Java is installed.
2. Downloads the Gradle Wrapper if missing.
3. Runs `gradlew build` to fetch all dependencies and compile.

### Launch the Game
```cmd
run-game.bat
```
The game launches in **native fullscreen**. Use the menu to select a game mode.

### Run a Dedicated Network Server (Optional)
```cmd
gradlew runServer
```
Then have two clients connect via "Network Join" from separate machines (or on localhost).

---

## 14. Potential Questions & Answers (Q&A)

**Q: Where exactly is multithreading used?**  
A: In 6 distinct locations — see [Section 5.1](#51-multithreading-javalangthread-javalangrunnable). The most critical use is the `ClientHandler` (1 thread per client reading socket input) communicating with the `GameLoop` thread via `ConcurrentLinkedQueue`.

**Q: Why not use Java Serialization for network communication?**  
A: Java's `ObjectOutputStream` adds class metadata overhead per serialized object. Our game state transmits 60 times/second — at that frequency, even small overhead compounds. Our custom binary protocol sends only **17 bytes per tick** (1 KB/s total), compared to potentially hundreds of bytes with serialization.

**Q: How does the server prevent cheating?**  
A: The server runs an **authoritative model** — clients only send directional input (a single byte). All physics, collision detection, and state updates happen exclusively on the server's `MatchEngine`. Clients are pure renderers.

**Q: How is thread safety guaranteed without `synchronized` blocks?**  
A: We use `java.util.concurrent` data structures — `ConcurrentLinkedQueue` is internally implemented as a lock-free linked list using CAS (Compare-And-Swap) atomic operations. `AtomicBoolean` similarly uses CAS. These provide thread safety without the overhead of mutex locks.

**Q: What prevents the game from running at different speeds on different hardware?**  
A: The `GameLoop` uses a **fixed-timestep accumulator** based on `System.nanoTime()`. It calculates how many ticks have elapsed since the last frame and runs exactly that many `tick()` calls, each with a fixed `dt = 1/60`. This decouples physics from frame rate.

**Q: How does the Bot AI work?**  
A: It uses a **ray-casting** algorithm — projecting virtual rays in each cardinal direction through the collision grid to measure distance to obstacles. It then turns toward the direction with the most open space. At Hard difficulty, it also has a "homing instinct" that steers it toward the human player's position when safe to do so.

**Q: Why LibGDX over JavaFX or Swing?**  
A: LibGDX provides direct OpenGL access through LWJGL3. This is essential for additive blending (`GL_SRC_ALPHA, GL_ONE`) which creates our neon glow effect. JavaFX's `Canvas` and Swing's `Graphics2D` do not expose blend mode control at this level. LibGDX also provides proper game loop timing, input abstraction, and low-level audio device access.

**Q: How are the sound effects generated without audio files?**  
A: The `ProceduralAudio` class writes raw 16-bit PCM float arrays to LibGDX's `AudioDevice` at 44.1 kHz. Boost uses a sine wave with a quadratically ascending frequency curve. Crash uses white noise with exponential amplitude decay and a bitcrush effect (every 3rd sample zeroed).

**Q: What data structure is used for the diminishing trail?**  
A: A **circular buffer** (ring buffer) implemented with fixed-size `int[]` arrays. The `histHead` index wraps around using modulo arithmetic (`(histHead + 1) % MAX_TRAIL_LENGTH`). This gives O(1) insertion and O(1) oldest-element access with zero memory allocation during gameplay — critical for a 60 FPS game loop.

**Q: How does the split-screen work?**  
A: LibGDX's `Viewport` system allows applying a viewport to a sub-region of the screen via `setScreenY()`. Two `FitViewport` instances, each assigned half the screen height, render the same game world but with independent `OrthographicCamera` positions tracking each player.

---

## 15. Future Enhancements

- **UDP Networking**: Replace TCP with UDP + custom reliability layer for even lower latency.
- **Power-Ups**: Spawn collectible items on the grid (shields, speed pads, trail bombs).
- **Online Matchmaking**: Add a lobby server for automatic opponent pairing.
- **Shader-Based Bloom**: Replace the dual-layer trail with a proper Gaussian blur post-processing shader for cinema-quality glow.
- **Replay System**: Record all inputs per tick and replay matches deterministically.

---

## 16. References

1. Oracle Java Documentation — `java.net.Socket`, `java.util.concurrent` — https://docs.oracle.com/en/java/javase/11/docs/api/
2. LibGDX Official Wiki — https://libgdx.com/wiki/
3. "Game Programming Patterns" by Robert Nystrom — Fixed Timestep Game Loop — https://gameprogrammingpatterns.com/game-loop.html
4. OpenGL Blending Reference — https://learnopengl.com/Advanced-OpenGL/Blending

---

*Document prepared by Yashika Sharma — April 2026*
