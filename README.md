
# Round Robin Racing Game

## 1. Project Description
A Java multithreaded racing simulation using the Round Robin scheduling algorithm.
Each car is represented by a separate thread and receives turns from a race scheduler.

## 2. Required Environment
- Linux operating system
- Java Development Kit (JDK 8 or newer)
- Java Swing library (included in standard JDK)
- Terminal and Nano text editor

Check Java installation:
```bash
java -version
javac -version
```

## 3. Project Structure
```text
RoundRobinRacing/
├── src/
│   └── RoundRobinRacingBonus.java
├── out/
└── README.md
```

## 4. Compilation
Open the terminal inside the project directory:

```bash
cd ~/RoundRobinRacing
mkdir -p out
javac -d out src/RoundRobinRacingBonus.java
```

## 5. Running the Program
After successful compilation, execute:

```bash
java -cp out RoundRobinRacingBonus
```

The racing game GUI will open.

## 6. GUI Controls

### Number of Cars
Choose the number of racing cars.
Available range: 3 to 12 cars.

### Starting Weather
Choose the initial weather condition:
- CLEAR
- RAIN
- FOG

### Dynamic Weather
Enable this option to allow weather conditions to change randomly during the race.

### Random Events
Enable this option to activate random racing events:
- Turbo Boost
- Mechanical Problem
- Speed Reduction

### Start Race
Starts the race and activates the Round Robin scheduler and car threads.

### Stop Race
Stops the race manually at any time.

### Run Feature Tests
Runs basic checks for the implemented racing features.

## 7. Race Rules
- Each car starts at distance 0.
- Each car receives one turn per Round Robin cycle.
- The finish distance is 1000 units.
- CLEAR weather has no weather speed penalty.
- RAIN reduces speed to 75%.
- FOG reduces speed to 50%.
- Random events may increase or decrease speed.
- A car finishes when its distance reaches or exceeds 1000 units.
- The race ends when all cars finish or the user presses Stop Race.

## 8. Troubleshooting

### javac command not found
Install a JDK and configure the system PATH.

### GUI does not open
Run the application inside a graphical desktop environment.

### Compilation errors
Check that the source file is saved as:
src/RoundRobinRacingBonus.java

Ensure the class name matches the filename.

## 9. Project Technology
- Java
- Multithreading
- Round Robin Scheduling
- Thread Synchronization
- Java Swing GUI
