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
  - **1D Array (`recentScrambleMinutes`):** Maintains a rolling 5-mission