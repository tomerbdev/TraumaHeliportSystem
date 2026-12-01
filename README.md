# Trauma Heliport & Emergency Dispatch Control System

A Java Object-Oriented Programming (OOP) information management system built for an **Emergency Services & Trauma Heliport Facility** (supporting EMS/Medevac, Fire-Rescue aviation, landing pad operations, and ground staging bays).

---

## Project Architecture

```text
src/
├── app/
│   └── Main.java                           # Interactive CLI menu & exception handling
├── exceptions/
│   └── PadUnsafeOrOverweightException.java # Custom domain safety exception
├── model/
│   ├── EmergencyDeployable.java            # Interface for dispatch-ready assets & crew
│   ├── Responder.java                      # Abstract base class for emergency personnel
│   ├── FlightParamedic.java                # Responder subclass (trauma & patient care)
│   ├── FireRescueSpecialist.java           # Responder subclass (hazmat & fire suppression)
│   ├── EmergencyHelicopter.java            # Base aircraft entity (1D scramble array & String rules)
│   ├── HeavyFireChopper.java               # Helicopter subclass (water tank & thermal camera)
│   ├── LandingPad.java                     # Helipad entity (2D ground staging grid)
│   └── EmergencyMission.java               # Cross-entity mission linking aircraft, crew & pad
├── service/
│   └── HeliportOperationsManager.java      # Core controller, polymorphism & combined scenario
└── structures/
    ├── AirspaceLandingQueue.java           # Custom FIFO Queue (inbound airspace holding)
    ├── RadioLogStack.java                  # Custom LIFO Stack (incident & radio dispatch log)
    ├── TarmacFleetLinkedList.java          # Custom Singly Linked List (parked tarmac fleet)
    └── ResponderBST.java                   # Custom Binary Search Tree (sorted responder roster)
```

---

## Core Features & OOP Highlights

- **Object-Oriented Design:** Encapsulated (`private`) attributes with getters/setters, constructors, `toString()` overrides, and domain-specific logic across all entities.
- **Inheritance, Interfaces & Polymorphism:**
    - `Responder` (abstract) extended by `FlightParamedic` and `FireRescueSpecialist`.
    - `EmergencyHelicopter` extended by `HeavyFireChopper`.
    - `EmergencyDeployable` interface implemented by `Responder` and `EmergencyHelicopter`.
    - Runtime polymorphism demonstrated via `Responder[] activeShiftRoster` calculating role-specific hazard pay.
- **1D & 2D Arrays + String Validation:**
    - **1D Array:** Tracks the last 5 scramble response times per helicopter (`recentScrambleMinutes`) to compute rolling averages.
    - **2D Array:** Manages ambulance and fire-truck staging zones adjacent to each helipad (`stagingBayGrid`).
    - **String Processing:** Validates and formats aircraft tail numbers (`4X-XXX`) using `length()`, `charAt()`, `substring()`, `equals()`, and `+` concatenation.
- **Custom Data Structures (Built from Scratch):**
    - **Queue (`AirspaceLandingQueue`):** Processes inbound helicopters in FIFO arrival order.
    - **Stack (`RadioLogStack`):** Records live radio/dispatch events in LIFO order with retract/undo support.
    - **Linked List (`TarmacFleetLinkedList`):** Manages dynamic aircraft additions, searches, and departures on the tarmac.
    - **Binary Search Tree (`ResponderBST`):** Stores emergency personnel keyed by ID for fast lookup and in-order sorted rosters.
- **Exception Handling & Atomic State Integrity:**
    - Handles built-in exceptions (`NumberFormatException`, `NoSuchElementException`) and custom `PadUnsafeOrOverweightException`.
    - Combined landing clearance validates pad occupancy, fire-suppression status, aircraft weight limits, and crew shift limits *before* mutating system state.

---

## How to Run

1. Open the project in **IntelliJ IDEA** (JDK 27).
2. Run `src/app/Main.java`.
3. Use the interactive menu (`0–11`) to manage inbound aircraft, clear landings, assign ground staging bays, query the responder BST, or run **Option 11** for the end-to-end verification demo.