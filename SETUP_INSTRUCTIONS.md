# GPA Calculator - Setup Instructions

## Issue
The project requires JavaFX dependencies but Maven is not installed on your system.

## Quick Fix - Install Maven

### Option 1: Using Winget (Recommended for Windows 10/11)
Open PowerShell as Administrator and run:
```powershell
winget install --id=Apache.Maven -e
```

### Option 2: Using Chocolatey
If you have Chocolatey installed:
```powershell
choco install maven
```

### Option 3: Manual Installation
1. Download Maven from: https://maven.apache.org/download.cgi
2. Extract the archive to `C:\Program Files\Apache\maven`
3. Add Maven to your PATH:
   - Open System Properties → Advanced → Environment Variables
   - Add to PATH: `C:\Program Files\Apache\maven\bin`
4. Restart VS Code

## After Installing Maven

1. Open a new terminal in VS Code (to reload PATH)
2. Run: `mvn clean install`
3. The JavaFX dependencies will be downloaded automatically
4. All compilation errors will be resolved

## Files Created
- ✅ `pom.xml` - Maven configuration with JavaFX 17.0.2 dependencies
- ✅ `.vscode/settings.json` - VS Code Java configuration
- ✅ Fixed import in `CourseEntryController.java`

## Current Status
- 108 compilation errors (all due to missing JavaFX libraries)
- Once Maven is installed and `mvn clean install` runs successfully, all errors will be fixed
