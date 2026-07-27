# 🐦 Flappy Bird — Java Swing Game

A desktop Flappy Bird-style game developed from scratch using **Java, Swing, AWT, and Java2D**.

The game includes custom programmatically drawn graphics, bird physics, procedural pipe generation, collision detection, scoring, persistent high scores, increasing difficulty, pause/resume controls, sound-effect support, and executable JAR packaging.

No external image assets are required — the game's visual elements are rendered directly using Java2D.

---

## 🎮 About the Project

This project recreates the core mechanics of a Flappy Bird-style arcade game while demonstrating important Java programming concepts.

The player controls a flying bird and must navigate through randomly generated pipe gaps.

Each successfully passed pipe increases the score.

As the score increases, the game gradually becomes more difficult by increasing pipe speed and reducing the gap between pipes.

The game ends when the bird collides with a pipe or the ground.

---

## ✨ Features

- 🐦 Animated Java2D bird
- 🎮 Smooth keyboard controls
- 🖱️ Mouse controls
- 🌤️ Programmatically rendered environment
- ☁️ Moving clouds
- 🌄 Layered hills
- 🌞 Dynamic sky and sun
- 🌿 Animated ground
- 🟩 Procedurally drawn pipes
- 💥 Collision detection
- 🧮 Real-time scoring
- 🏆 Persistent high-score system
- 🥇 Score-based medal system
- 📈 Progressive difficulty
- ⏸️ Pause and resume
- 🔄 Instant restart
- 🔊 Sound-effect support
- 📦 Executable JAR support
- 🎨 No external image assets required

---

## 🕹️ Controls

| Control | Action |
|---|---|
| `SPACE` | Start / Flap / Restart |
| `Mouse Click` | Start / Flap / Restart |
| `P` | Pause / Resume |
| `R` | Restart after Game Over |

---

## 🛠️ Technologies Used

- Java
- Java Swing
- Java AWT
- Java2D
- Object-Oriented Programming
- Event-Driven Programming
- Java Collections Framework
- Java File I/O
- Java Sound API
- Swing Timer

---

## 📁 Project Structure

```text
FlappyBird/
│
├── assets/
│   └── sounds/
│       ├── flap.wav
│       ├── hit.wav
│       └── point.wav
│
├── App.java
├── FlappyBird.java
├── SoundManager.java
├── .gitignore
└── README.md
```

Generated files such as `.class` files, the `build/` directory, the local high-score file, and packaged JAR files are excluded from the source repository using `.gitignore`.

---

# 🧠 How the Game Works

## 1. Application Entry Point

`App.java` contains the `main()` method and launches the Swing application.

The game window is created using:

```java
JFrame
```

The main game panel is then added to the frame.

The basic architecture is:

```text
App.java
   │
   ▼
JFrame
   │
   ▼
FlappyBird
   │
   ├── Rendering
   ├── Game Loop
   ├── Physics
   ├── Collision
   ├── Input
   ├── Scoring
   └── Difficulty
```

---

## 2. Game Loop

The game uses a Swing `Timer`:

```java
new Timer(1000 / 60, this);
```

This attempts to update the game approximately **60 times per second**.

Each update handles:

1. Bird movement
2. Gravity
3. Bird animation
4. Pipe movement
5. Pipe generation
6. Collision detection
7. Score calculation
8. Difficulty progression
9. Background animation
10. Screen repainting

---

## 3. Bird Physics

The bird uses a simple velocity-based physics system.

Every frame:

```text
velocity = velocity + gravity
position = position + velocity
```

Gravity continuously increases the bird's downward velocity.

When the player presses `SPACE` or clicks the mouse, an upward velocity is applied.

Conceptually:

```text
        FLAP
          ↑
          │
         🐦
          │
          ↓
       GRAVITY
```

The bird also rotates according to its vertical movement.

While rising, it points slightly upward.

While falling, it gradually rotates downward.

---

## 4. Pipe Generation

Pipes are generated procedurally rather than being manually placed.

Each pipe pair contains:

```text
     TOP PIPE
     ███████
     ███████
     ███████
        ↓
   ───────────
      GAP
   ───────────
        ↑
     ███████
     ███████
     ███████
   BOTTOM PIPE
```

The vertical position of the gap is randomized.

This means each game is slightly different.

---

## 5. Pipe Management

Active pipes are stored using:

```java
ArrayList<PipePair>
```

Each pipe moves from right to left.

When a pipe leaves the screen, it is removed from the list.

This prevents unnecessary pipe objects from accumulating in memory.

---

## 6. Collision Detection

The game checks whether the bird horizontally overlaps a pipe.

If it does, Java then checks whether the bird is:

```text
above the safe gap
```

or:

```text
below the safe gap
```

If either condition is true, a collision occurs.

The game also checks whether the bird reaches the ground.

Any collision triggers the Game Over state.

---

## 7. Scoring System

A point is awarded when the bird completely passes a pipe.

For example:

```text
Pipe 1 passed → Score 1
Pipe 2 passed → Score 2
Pipe 3 passed → Score 3
```

Each pipe contains a flag so the same pipe cannot award multiple points.

---

## 8. Progressive Difficulty

The game becomes progressively harder.

After every few points:

```text
Pipe Speed ↑
Pipe Gap   ↓
Difficulty ↑
```

Maximum and minimum limits prevent the game from becoming unreasonable.

This creates a gradual difficulty curve instead of immediately making the game difficult.

---

## 9. High Score System

The player's best score is saved locally.

Java File I/O is used to write the high score to:

```text
highscore.txt
```

When the game starts, it attempts to read the previous score.

If no high-score file exists, the game begins with:

```text
Best Score = 0
```

The file is generated locally and is therefore excluded from Git using `.gitignore`.

---

## 10. Medal System

The Game Over screen awards a medal based on the player's score.

| Score | Medal |
|---:|---|
| 0–9 | Try |
| 10–19 | Bronze |
| 20–29 | Silver |
| 30+ | Gold |

The medal is rendered directly using Java2D.

---

## 11. Java2D Graphics

The game does not require external PNG graphics.

Visual elements are drawn programmatically using Java2D operations such as:

```java
fillOval()
fillRect()
fillRoundRect()
fillPolygon()
drawOval()
drawLine()
```

Java2D gradients are also used for elements such as:

```text
Sky
Bird
Pipes
Ground
Game Over panel
```

This keeps the game lightweight and demonstrates Java graphics programming directly.

---

## 12. Background Animation

The environment contains several independently rendered elements:

```text
Sky
 ↓
Sun
 ↓
Clouds
 ↓
Distant Hills
 ↓
Near Hills
 ↓
Pipes + Bird
 ↓
Grass
 ↓
Ground
```

Different offsets are used to animate environmental elements and create a sense of movement.

---

## 13. Event Handling

The game implements:

```java
ActionListener
KeyListener
MouseListener
```

### `ActionListener`

Handles the Swing game timer.

### `KeyListener`

Handles:

```text
SPACE
P
R
```

### `MouseListener`

Allows mouse clicks to control the bird.

This demonstrates Java's event-driven programming model.

---

## 14. Sound System

Sound effects are managed separately through:

```text
SoundManager.java
```

The project uses Java's:

```java
javax.sound.sampled
```

package.

The sound files are stored under:

```text
assets/sounds/
```

Audio playback is separated from the main game update logic so sound processing does not intentionally block the Swing game loop.

---

# 🚀 How to Run

## Requirements

You need a Java Development Kit installed.

Check Java:

```bash
java -version
```

Check the Java compiler:

```bash
javac -version
```

---

## Clone the Repository

```bash
git clone YOUR_REPOSITORY_URL
```

Enter the project:

```bash
cd FlappyBird
```

---

## Compile

```bash
javac App.java FlappyBird.java SoundManager.java
```

---

## Run

```bash
java App
```

---

# 📦 Building the Executable JAR

Create a build directory:

```bash
mkdir -p build
```

Compile the Java source:

```bash
javac -d build App.java FlappyBird.java SoundManager.java
```

Create the asset directory:

```bash
mkdir -p build/assets
```

Copy sound resources:

```bash
cp -R assets/sounds build/assets/
```

Create the executable JAR:

```bash
jar --create --file FlappyBird.jar --main-class App -C build .
```

Run:

```bash
java -jar FlappyBird.jar
```

---

# 📚 Java Concepts Demonstrated

This project demonstrates:

- Classes and objects
- Encapsulation
- Inner classes
- Constructors
- Methods
- Constants
- Conditional statements
- Loops
- Collections
- Event handling
- Swing components
- Java2D graphics
- Animation
- Timers
- File handling
- Exception handling
- Audio processing
- Random number generation
- Basic game physics
- Collision detection
- Application packaging

---

# 🔮 Future Improvements

Possible future additions include:

- Difficulty selection
- Multiple game modes
- Day/night environments
- Settings menu
- Volume controls
- Background music
- Achievements
- Local leaderboard
- Improved sound compatibility
- Particle effects
- Power-ups
- Additional obstacles
- Maven or Gradle support

---

# 👨‍💻 Author

[Vansh Antil](https://www.linkedin.com/in/antilvansh/)

Computer Science Engineering — AI & Data Science

---

# ⭐ Support

If you find this project useful, consider giving the repository a star.

Suggestions, improvements, and contributions are welcome.
