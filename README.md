<div align="center">

# Trauma Heliport & Emergency Dispatch Control System

**An object-oriented Java information management system simulating airside, helipad, and ground staging operations for an Emergency Services & Trauma Heliport Facility.**

![Java](https://img.shields.io/badge/Java-17%20%7C%2021%20%7C%2027-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Zero Dependencies](https://img.shields.io/badge/Dependencies-Zero%20(Pure%20Java)-2EA44F?style=for-the-badge)
![Tests](https://img.shields.io/badge/Verification%20Suite-40%2F40%20Passing-brightgreen?style=for-the-badge)
![Release](https://img.shields.io/badge/Release-v14.0-blue?style=for-the-badge)

</div>

---

## Overview

The **Trauma Heliport & Emergency Dispatch Control System** coordinates real-time emergency aviation and medical response workflows across four core operational domains:

1. **Airspace & Flight Operations:** Manages inbound Medevac and Heavy Fire helicopters in a FIFO holding queue, enforces duplicate tail-number protection, and clears landings onto weight-rated helipads.
2. **Landing Pads & 2D Ground Staging Bays:** Tracks helipad occupancy, structural weight thresholds, fire-suppression readiness, and adjacent ambulance/fire-truck staging grids.
3. **Responder Crew Directory:** Maintains on-duty Flight Paramedics and Fire-Rescue Specialists in a custom Binary Search Tree (BST), enforces 12-hour shift fatigue limits, and computes role-specific hazard payouts polymorphically.
4. **Radio Communication & Dispatch Logs:** Records chronological tower clearances, arrivals, and departures in a LIFO stack with peek and retract capabilities.

---

## Architecture & Project Structure

The codebase is organized into 6 clean packages (`22` Java source files) with zero external dependencies:

```text
src/
├── app/
│   └── Main.java                           # Sub-screen CLI console & unified 40-test verification suite
├── exceptions/
│   ├── HelicopterNotReadyException.java    # Aircraft fuel, maintenance, thermal cam, water & duplicate tail checks
│   ├── PadUnsafeOrOverweightException.java # Helipad weight limits, occupancy & fire-suppression safety checks
│   └── ResponderUnavailableException.java  # Crew duty status, 12h fatigue limit & duplicate ID checks
├── model/
│   ├── EmergencyDeployable.java            # Interface contract for dispatch-ready aircraft and personnel
│   ├── Responder.java                      # Abstract base entity for emergency crew
│   ├── FlightParamedic.java                # Responder subclass (trauma certification & patient care)
│   ├── FireRescueSpecialist.java           # Responder subclass (hazmat certification & foam canisters)
│   ├── EmergencyHelicopter.java            # Base rotary-wing aircraft (1D scramble array & tail formatting)
│   ├── HeavyFireChopper.java               # Helicopter subclass (water bucket & thermal imaging camera)
│   ├── LandingPad.java                     # Helipad entity (weight limit, fire system & 2D staging grid)
│   └── EmergencyMission.java               # Cross-entity mission linking aircraft, responder & landing pad
├── service/
│   └── HeliportOperationsManager.java      # Core orchestrator, polymorphic audits & atomic landing clearance
├── structures/
│   ├── LandingQueueADT.java                # Explicit public interface (ADT) for FIFO airspace queue
│   ├── AirspaceLandingQueue.java           # Scratch-built FIFO Queue implementation
│   ├── LogStackADT.java                    # Explicit public interface (ADT) for LIFO radio log stack
│   ├── RadioLogStack.java                  # Scratch-built LIFO Stack implementation
│   ├── FleetListADT.java                   # Explicit public interface (ADT) for tarmac fleet linked list
│   ├── TarmacFleetLinkedList.java          # Scratch-built Singly Linked List implementation
│   ├── ResponderTreeADT.java               # Explicit public interface (ADT) for sorted responder BST
│   └── ResponderBST.java                   # Scratch-built Binary Search Tree implementation
└── test/
    └── SystemTestRunner.java               # Standalone test entry point invoking the 40-case suite
```

---

## Core Engineering & OOP Highlights

- **Encapsulation & Defensive Validation:** All entity fields are `private` with getters/setters that enforce domain invariants (positive weight/fuel, `0–24` shift hours, water tank bounds, non-empty IDs) and return defensive copies of internal arrays.
- **Inheritance, Interfaces & Polymorphism:**
  - `Responder` (abstract) extended by `FlightParamedic` and `FireRescueSpecialist`, calculating role-specific hazard pay across `Responder[]`.
  - `EmergencyHelicopter` extended by `HeavyFireChopper`, overriding pre-dispatch safety checks.
  - `EmergencyDeployable` interface implemented across both hierarchies and audited polymorphically via `EmergencyDeployable[]`.
- **1D & 2D Arrays + String Processing:**
  - **1D Array (`recentScrambleMinutes`):** Maintains a rolling 5-mission window per helicopter to compute average scramble response times.
  - **2D Array (`stagingBayGrid`):** Models ground ambulance and fire-truck staging bays adjacent to each helipad.
  - **String Processing:** Validates and normalizes `4X-XXX` tail numbers using `length()`, `charAt()`, `substring()`, `equals()`, and `+` concatenation.
- **Custom Data Structures Behind ADT Interfaces:** All four required structures (FIFO Queue, LIFO Stack, Singly Linked List, and Binary Search Tree) are built from scratch without `java.util` collections and programmed against explicit `public` ADT interfaces (`LandingQueueADT`, `LogStackADT`, `FleetListADT`, `ResponderTreeADT`).
- **Atomic State Integrity:** Multi-entity operations such as `clearNextChopperToLand(...)` validate all preconditions (queue availability, pad existence, occupancy, fire-suppression status, weight limit, and responder readiness) *before* mutating any system state.

---

## Quick Start (Any OS / Any IDE)

### Prerequisites
- **Java Development Kit (JDK) 17 or newer** (tested on JDK 17, 21, and 27).
- No Maven, Gradle, or external JARs required.

### Compile & Run from Terminal (Linux / macOS / Windows)

```bash
# 1. Clone the repository
git clone <your-repo-url>
cd <your-repo-folder>

# 2. Compile all source files into out/
mkdir -p out
javac -d out $(find src -name "*.java")

# 3. Launch the interactive CLI application
java -cp out app.Main
```

*(On Windows PowerShell, replace `$(find src -name "*.java")` with `(Get-ChildItem -Recurse -Filter *.java src).FullName`.)*

### Run the Automated 40-Test Verification Suite

You can execute all 40 unit, boundary, and error-handling tests in either of two ways:
1. **Directly from the CLI:** Run `java -cp out test.SystemTestRunner`
2. **Inside the Interactive Console:** Run `java -cp out app.Main` and select option **`5`** from the Main Dispatch Console.

*(If you prefer using an IDE such as IntelliJ IDEA, Eclipse, or VS Code, simply mark `src/` as the Sources Root and run `app.Main` or `test.SystemTestRunner`.)*

---

## Interactive Console Guide

| Sub-Screen | Capabilities |
| :--- | :--- |
| **`1` Airspace & Flight Ops** | Inspect airspace queue & tarmac fleet, register inbound helicopters, execute atomic landing clearance, launch sorties, refuel, and refill water tanks. |
| **`2` Landing Pads & 2D Grids** | View pad weight limits & 2D staging grids, assign/release ground ambulance units, and toggle fire-suppression systems. |
| **`3` Responder Directory** | Print In-Order BST roster, search/register crew by ID, compute polymorphic shift hazard pay, and run the `EmergencyDeployable` readiness audit. |
| **`4` Radio Logs (Stack)** | View full LIFO radio log history, peek at the latest transmission, or pop/retract the top entry. |
| **`5` Verification Suite** | Executes all **40 automated assertions (`UT-01` – `UT-40`)** covering normal flows, exact boundary thresholds, and state-preserving error rejections. |