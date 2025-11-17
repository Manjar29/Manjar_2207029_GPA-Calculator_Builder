# GPA Calculator - Distribution Guide

## For Other Devices

**YES!** The app is now runnable on other devices. Here's what you need to share:

### What to Send:
1. **The JAR file**: `target/gpa-calculator-1.0-SNAPSHOT.jar` (~10 MB)
2. **run.bat** (for Windows users)

### Requirements for Other Users:
- **Java 11 or higher** must be installed
- Works on: Windows, Mac, Linux

### How to Run:

#### Windows:
Double-click `run.bat` or run in terminal:
```cmd
java -jar gpa-calculator-1.0-SNAPSHOT.jar
```

#### Mac/Linux:
```bash
java -jar gpa-calculator-1.0-SNAPSHOT.jar
```

### Installation Instructions for Users Without Java:

#### Windows:
Download Java from: https://adoptium.net/temurin/releases/
Or use: `winget install Microsoft.OpenJDK.17`

#### Mac:
```bash
brew install openjdk@17
```

#### Linux (Ubuntu/Debian):
```bash
sudo apt install openjdk-17-jre
```

---

## What's Included:
✅ All JavaFX libraries bundled (~10 MB)
✅ All application code and resources
✅ Works offline - no internet needed after download
✅ Cross-platform compatible

## Features:
- Add courses with name, code, credit, teachers, and grade
- Delete courses from the list
- Set target credits requirement
- Calculate GPA automatically
- View detailed results

---

**Built with:** Java, JavaFX, Maven
