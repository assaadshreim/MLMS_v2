# ISSAE-Cnam Multimedia Library Management System

[![License](https://img.shields.io/badge/License-Proprietary-red.svg)](LICENSE)
[![Author](https://img.shields.io/badge/Author-Assaad%20Shreim-blue.svg)](AUTHORS)
[![Java](https://img.shields.io/badge/Java-11%2B-orange.svg)](https://www.oracle.com/java/)

> **© 2026 Assaad Shreim. All Rights Reserved.**
> 
> This is proprietary software. Unauthorized use, copying, modification, or distribution is strictly prohibited. See [LICENSE](LICENSE) for details.

---

## Project Overview

A comprehensive Java-based multimedia library management system designed for ISSAE-Cnam to manage educational resources including Documents, Video Lessons, and Online Quizzes. The system is built using Object-Oriented Design principles and implements **11 GoF (Gang of Four) Design Patterns**.

## Quick Start

### Requirements
- **Java JDK 11** or higher
- No external dependencies required

### Running the Application (Windows)

**Option 1: Double-click `run.bat`**
- This will compile and launch the application automatically

**Option 2: Use Apache NetBeans**
1. Open NetBeans IDE (12+)
2. File → Open Project → Select the `multimedia-library` folder
3. Press F6 to run

### Login Credentials

| Role | Username | Password |
|------|----------|----------|
| **Admin** | admin | admin123 |
| **Student** | samikaram@isae.edu.lb | 100550 |
| **Student** | fadifarah@isae.edu.lb | 100551 |
| **Student** | jeanpierre@isae.edu.lb | 100552 |
| **Student** | marieclaire@isae.edu.lb | 100553 |
| **Student** | ahmadali@isae.edu.lb | 100554 |
| **Student** | paulgeorges@isae.edu.lb | 100555 |

## Architecture

### Package Structure

```
com.issae.library/
├── core/                    # Core domain classes
│   ├── Media.java          # Abstract base for all media types
│   ├── Student.java        # Student entity (Observer)
│   ├── Subject.java        # Academic subject (Leaf in Composite, Observable)
│   └── Specialty.java      # Academic specialty (Composite)
│
├── media/                   # Media hierarchy and factories
│   ├── Document.java       # Concrete media: documents
│   ├── VideoLesson.java    # Concrete media: video lessons
│   ├── OnlineQuiz.java     # Concrete media: online quizzes
│   ├── MediaFactory.java   # Abstract factory (Factory Method)
│   ├── DocumentFactory.java
│   ├── VideoLessonFactory.java
│   ├── OnlineQuizFactory.java
│   └── MediaFactoryRegistry.java  # Singleton registry for factories
│
├── composite/               # Composite pattern for academic hierarchy
│   ├── AcademicComponent.java  # Component interface
│   └── Department.java      # Top-level composite
│
├── storage/                 # Persistence (Adapter + Template Method)
├── filter/                  # Search/filtering (Strategy)
├── notification/            # Notifications (Observer)
│   ├── MediaObserver.java   # Observer interface
│   └── Notification.java    # Notification entity
│
├── statistics/              # Reporting (Visitor)
│   └── MediaVisitor.java    # Visitor interface
│
├── command/                 # UI actions (Command)
├── proxy/                   # Access control (Proxy)
├── decorator/               # Dynamic features (Decorator)
├── iterator/                # Collection traversal (Iterator)
└── ui/                      # Swing interfaces
```

## Implemented Design Patterns

### 1. Factory Method Pattern
**Location:** `com.issae.library.media`

**Purpose:** Creates Media objects (Document, VideoLesson, OnlineQuiz) without specifying concrete classes.

**Components:**
- `MediaFactory` (Abstract Creator)
- `DocumentFactory`, `VideoLessonFactory`, `OnlineQuizFactory` (Concrete Creators)
- `Media`, `Document`, `VideoLesson`, `OnlineQuiz` (Products)
- `MediaFactoryRegistry` (Registry for dynamic factory management)

**Benefits:**
- Adding new media types requires only creating new factory + product classes
- Existing code remains unchanged (Open/Closed Principle)
- Centralized creation logic

### 2. Composite Pattern
**Location:** `com.issae.library.composite`, `com.issae.library.core`

**Purpose:** Manages hierarchical structure of academic organization (Department → Specialty → Subject).

**Components:**
- `AcademicComponent` (Component interface)
- `Department` (Composite - contains Specialties)
- `Specialty` (Composite - contains Subjects)
- `Subject` (Leaf - contains Media)

**Benefits:**
- Uniform treatment of individual subjects and specialty groups
- Aggregate operations (media count, student count) work at any level
- Easy hierarchy traversal

### 3. Observer Pattern
**Location:** `com.issae.library.notification`, `com.issae.library.core`

**Purpose:** Notifies students when media is added/removed/updated in their enrolled subjects.

**Components:**
- `MediaObserver` (Observer interface)
- `Student` (Concrete Observer)
- `Subject` (Observable/Subject)
- `Notification` (Notification data)

**Benefits:**
- Loose coupling between subjects and students
- Automatic notifications without manual updates
- Easy to add new notification channels

## How to Build and Run

### Prerequisites
- Java JDK 11 or higher
- No external dependencies required

### Windows (Batch Files)

**Run the application:**
```batch
run.bat
```

**Compile only:**
```batch
compile.bat
```

### Apache NetBeans
1. Open NetBeans IDE (version 12 or higher)
2. File → Open Project
3. Navigate to `multimedia-library` folder and click Open
4. Right-click project → Run (or press F6)

### Manual Compilation (Command Line)

```bash
cd multimedia-library
mkdir bin
javac -d bin -encoding UTF-8 src/com/issae/library/**/*.java
java -cp bin com.issae.library.ui.MainWindow
```

### Running the Console Demo

```bash
java -cp bin com.issae.library.LibraryDemo
```

## Data Files

### universite.xml
Contains initial data for:
- University structure (specialties and subjects)
- Student records

Located at: `data/universite.xml`

## Extensibility Examples

### Adding a New Media Type (e.g., EducationalGame)

1. Create the product class:
```java
public class EducationalGame extends Media {
    // Implementation
}
```

2. Create the factory:
```java
public class EducationalGameFactory extends MediaFactory {
    @Override
    public Media createMedia(String title, String author, String description) {
        return new EducationalGame(title, author, description);
    }
}
```

3. Register with the system:
```java
MediaFactoryRegistry.getInstance()
    .registerFactory("EducationalGame", new EducationalGameFactory());
```

No existing code needs modification!

## Technical Constraints Addressed

- ✅ **Pure Java Only:** No external libraries used
- ✅ **No Frameworks:** No Spring, Hibernate, etc.
- ✅ **Persistence:** Java Serialization and manual XML parsing
- ✅ **No Complex Conditionals:** Polymorphism replaces if/else chains
- ✅ **UI:** Java Swing for Students and Admins
- ✅ **11 Design Patterns:** Factory Method, Composite, Observer, Visitor, Command, Strategy, Adapter, Template Method, Iterator, Proxy, Decorator

## Project Files

| File | Description |
|------|-------------|
| `run.bat` | Compiles and runs the application |
| `compile.bat` | Compiles the source code only |
| `build.xml` | Ant build file for NetBeans |
| `data/universite.xml` | Student data file |

---

## Author & Copyright

**Assaad Shreim** - Sole Author and Copyright Owner

- **Project:** ISSAE-Cnam Multimedia Library Management System
- **Copyright:** © 2026 Assaad Shreim. All Rights Reserved.
- **License:** Proprietary - All Rights Reserved

See [AUTHORS](AUTHORS) for detailed attribution and [LICENSE](LICENSE) for terms.

---

## Legal Notice

This software is protected by copyright law and international treaties. Unauthorized reproduction, modification, or distribution of this software, or any portion of it, may result in severe civil and criminal penalties.

**All Rights Reserved.**

---

## Version
1.0.0
