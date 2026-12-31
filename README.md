# 🎆 Happy New Year 2027 — Java Swing Fireworks GUI

A dynamic, time-zone-aware **New Year 2027 countdown** and interactive **60-FPS particle fireworks** desktop application built in pure **Java Swing**—zero external libraries required.

![Happy New Year 2027 Java Swing Banner](banner.png)

---

## ✨ Features

- **Live Time-Zone-Aware Countdown** — Uses `java.time.ZonedDateTime` and `Duration` to count down to `2027-01-01 00:00:00` in your system's local time zone, then automatically switches into celebration mode.
- **Physics-Based Particle Fireworks** — Rockets and sparks simulate velocity, air drag, gravity, fading trails, and alpha decay at ~60 FPS.
- **Custom Explosion Patterns**:
  - **Mixed (Random)** — Cycles through all styles naturally.
  - **Classic Burst** — Radial explosion with white twinkle sparks.
  - **Halo Ring** — Evenly spaced circular ring burst.
  - **Heart** — Parametric heart-curve silhouette.
  - **Multi-Stage Finale** — Primary sparks carry delayed fuses that detonate into secondary sub-bursts.
- **Grand Finale Mode** — Triggers rapid multi-stage shells along with capped **screen-shake** and **sky flash** effects.
- **UI Comfort Toggle** — Enable or disable **Shake & Flash** effects anytime from the control bar.
- **Persistent Preferences** — Saves your selected **Pattern** and **Shake & Flash** toggle across restarts using `java.util.prefs.Preferences`.

---

## 🖱️ Interactive Controls

| Action                               | Effect                                                                         |
| :----------------------------------- | :----------------------------------------------------------------------------- |
| **Left-click** on the sky            | Launch a rocket aimed toward your cursor                                       |
| **Right-click** or **Shift + Click** | Detonate an instant burst at the cursor                                        |
| **Pattern** dropdown                 | Choose `Mixed`, `Classic Burst`, `Halo Ring`, `Heart`, or `Multi-Stage Finale` |
| **Shake & Flash** checkbox           | Toggle screen-shake and sky flash effects (saved automatically)                |
| **Launch Volley** button             | Fire 5 rockets at once                                                         |
| **Grand Finale** button              | Trigger ~4 seconds of rapid multi-stage fireworks                              |
| **Celebrate 2027 Now** button        | Skip the countdown and start continuous celebration mode immediately           |

---

## 🛠️ Requirements

- **Java Development Kit (JDK) 17 or higher** (uses `Duration.toMinutesPart()`, `Duration.toSecondsPart()`, and `switch` expressions).
- Works on **Windows**, **macOS**, and **Linux**. No JavaFX or third-party dependencies needed.

---

## 🚀 How to Run

1. **Clone the repository** (or download `HappyNewYear2027Gui.java`):

   ```bash
   git clone https://github.com/<your-username>/<your-repo>.git
   cd <your-repo>
   ```

2. **Compile the source file**:

   ```bash
   javac HappyNewYear2027Gui.java
   ```

3. **Run the application**:
   ```bash
   java HappyNewYear2027Gui
   ```

_(Alternatively, open `HappyNewYear2027Gui.java` in IntelliJ IDEA, VS Code, or Eclipse and run the `main` method.)_

---

## 📁 Project Structure

```text
.
├── HappyNewYear2027Gui.java   # Complete Swing GUI, physics engine, & preferences
├── banner.png                 # Optional banner image for the README
└── README.md                  # Documentation
```

---

## 📄 License

This project is open source and free to use, modify, and share for learning and celebration.

**Wishing you a healthy, bug-free, and rewarding 2027!** 🎉
