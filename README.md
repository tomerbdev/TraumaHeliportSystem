# Trauma Heliport & Emergency Dispatch Control System

An object-oriented Java information management system simulating airside, helipad, and ground staging operations for an **Emergency Services & Trauma Heliport Facility** (supporting EMS/Medevac, Fire-Rescue aviation, landing pad safety clearance, and ground ambulance staging bays).

---

## Project Architecture

```text
src/
├── app/
│   └── Main.java                           # Sub-screen interactive CLI menu & exhaustive test suite
├── exceptions/
│   ├── HelicopterNotReadyException.java    # Custom exception for aircraft readiness/fuel/duplicate tail checks
│   ├── PadUnsafeOrOverweightException.java # Custom exception for helipad weight, occupancy & fire-system safety
│   └── ResponderUnavailableException.java  # Custom exception for crew fatigue, off-duty & duplicate ID checks
├── model/
│   ├── EmergencyDeployable.java            # Interface for dispatch-ready aircraft and crew
│   ├── Responder.java                      # Abstract base class for emergency personnel
│   ├── FlightParamedic.java                # Responder subclass (trauma certification & patient tracking)
│   ├── FireRescueSpecialist.java           # Responder subclass (hazmat & foam canister deployment)
│   ├── EmergencyHelicopter.java            # Base aircraft entity (1D scramble array & tail validation)
│   ├── HeavyFireChopper.java               # Helicopter subclass (water bucket & thermal imaging camera)
│   ├── LandingPad.java                     # Helipad entity (2D ground staging grid & weight limits)
│   └── EmergencyMission.java               # Cross-entity mission linking aircraft, responder & pad
├── service/
│   └── HeliportOperationsManager.java      # Core controller, polymorphism, interface audit & atomic landing clearance
└── structures/
    ├── LandingQueueADT.java                # Interface (ADT) for FIFO airspace holding queue
    ├── AirspaceLandingQueue.java           # Custom FIFO Queue implementation
    ├── LogStackADT.java                    # Interface (ADT) for LIFO radio dispatch log stack
    ├── RadioLogStack.java                  # Custom LIFO Stack implementation
    ├── FleetListADT.java                   # Interface (ADT) for tarmac helicopter linked list
    ├── TarmacFleetLinkedList.java          # Custom Singly Linked List implementation
    ├── ResponderTreeADT.java               # Interface (ADT) for sorted responder directory BST
    └── ResponderBST.java                   # Custom Binary Search Tree implementation
```

---

## Core Features & OOP Highlights

- **Encapsulation & Defensive Validation:** All entity attributes are `private` with getters/setters that enforce domain invariants (e.g., positive weights/fuel, 0–24 shift hours, non-empty identifiers) and throw `IllegalArgumentException` on invalid input.
- **Inheritance, Interfaces & Polymorphism:**
  - `Responder` (abstract) extended by `FlightParamedic` and `FireRescueSpecialist`.
  - `EmergencyHelicopter` extended by `HeavyFireChopper`.
  - `EmergencyDeployable` interface implemented by `Responder` and `EmergencyHelicopter`, audited polymorphically via `EmergencyDeployable[]`.
  - Runtime polymorphism demonstrated via `Responder[] activeShiftRoster` calculating role-specific hazard pay (`calculateHazardPay`).
- **1D & 2D Arrays + String Processing:**
  - **1D Array:** Tracks the last 5 scramble response times per helicopter (`recentScrambleMinutes`) to compute rolling averages.
  - **2D Array:** Manages ambulance and fire-truck staging zones adjacent to each helipad (`stagingBayGrid`).
  - **String Validation:** Validates and formats tail numbers (`4X-XXX`) using `length()`, `charAt()`, `substring()`, `equals()`, and `+` concatenation.
- **Custom Data Structures (Built from Scratch Behind ADT Interfaces):**
  - **Queue (`LandingQueueADT` / `AirspaceLandingQueue`):** Processes inbound helicopters in FIFO arrival order and prevents duplicate active tail numbers.
  - **Stack (`LogStackADT` / `RadioLogStack`):** Records live radio/dispatch events in LIFO order with peek and retract/pop support.
  - **Linked List (`FleetListADT` / `TarmacFleetLinkedList`):** Manages dynamic aircraft additions, searches, and departures on the tarmac.
  - **Binary Search Tree (`ResponderTreeADT` / `ResponderBST`):** Stores emergency personnel keyed by ID for fast lookup, duplicate ID prevention, and in-order sorted rosters.
- **Custom Exceptions & Atomic State Integrity:**
  - Handles built-in exceptions (`NumberFormatException`, `IllegalArgumentException`, `NoSuchElementException`) alongside three custom domain exceptions (`PadUnsafeOrOverweightException`, `HelicopterNotReadyException`, `ResponderUnavailableException`).
  - Combined landing clearance (`clearNextChopperToLand`) validates pad occupancy, fire-suppression status, aircraft weight limits, and crew shift limits *before* mutating system state.

---

## How to Run

1. Open the project in **IntelliJ IDEA** (JDK 27).
2. Run `src/app/Main.java`.
3. Navigate the **Main Dispatch Console (`0–5`)**:
  - **1:** Airspace & Flight Operations (Queue, Tarmac Linked List, Combined Landing Clearance, Launch)
  - **2:** Landing Pads & 2D Staging Bays
  - **3:** Responder Crew Directory (BST In-Order/Search/Insert, Polymorphic Hazard Pay, Interface Readiness Audit)
  - **4:** Radio Communication Logs (Stack View/Peek/Pop)
  - **5:** Run Full Automated Verification Suite (`[G1a]–[G6]` Good Scenarios & `[B1a]–[B10]` Bad/Edge Scenarios)