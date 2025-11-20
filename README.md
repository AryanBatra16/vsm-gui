# Vehicle Service Management GUI

A Java-based GUI application for managing vehicle service operations.

## Prerequisites

- Java Development Kit (JDK) installed
- Command line access (PowerShell, Command Prompt, or Terminal)

## How to Run

Follow these steps in sequence:

### 1. Navigate to the project directory

```bash
cd C:\Users\batra\OneDrive\Desktop\vsm-gui
```

### 2. Compile the application

```bash
javac -d bin -sourcepath src src/com/service/main/ServiceGUI.java
```

### 3. Run the application

```bash
java -cp bin com.service.main.ServiceGUI
```

## Project Structure

- `src/` - Source code files
  - `com/service/core/` - Core service management
  - `com/service/data/` - Data models (Customer, Vehicle)
  - `com/service/main/` - Main application and GUI panels
  - `com/service/parts/` - Parts management
  - `com/service/records/` - Service records and technician data
  - `com/service/utils/` - Utility classes
- `bin/` - Compiled class files
