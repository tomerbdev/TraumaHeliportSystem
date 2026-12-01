/*
 * Course: Advanced Object-Oriented Programming & Java - Final Project
 * System: Emergency Services & Trauma Heliport Operations System
 */
package app;

import exceptions.PadUnsafeOrOverweightException;
import model.EmergencyHelicopter;
import model.EmergencyMission;
import model.FireRescueSpecialist;
import model.FlightParamedic;
import model.HeavyFireChopper;
import model.LandingPad;
import model.Responder;
import service.HeliportOperationsManager;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HeliportOperationsManager manager = new HeliportOperationsManager();
        boolean running = true;

        System.out.println("==========================================================");
        System.out.println("   TRAUMA HELIPORT & EMERGENCY DISPATCH CONTROL SYSTEM    ");
        System.out.println("==========================================================");

        while (running) {
            printMenu();
            System.out.print("Select an option (0-11): ");
            String choiceInput = scanner.nextLine();

            try {
                int choice = Integer.parseInt(choiceInput);

                switch (choice) {
                    case 1:
                        viewFacilityDashboard(manager);
                        break;
                    case 2:
                        registerInboundHelicopter(scanner, manager);
                        break;
                    case 3:
                        executeClearToLand(scanner, manager);
                        break;
                    case 4:
                        executeLaunchFromTarmac(scanner, manager);
                        break;
                    case 5:
                        refuelOrServiceTarmacChopper(scanner, manager);
                        break;
                    case 6:
                        manageStagingBayGrid(scanner, manager);
                        break;
                    case 7:
                        registerNewResponder(scanner, manager);
                        break;
                    case 8:
                        searchResponderInBST(scanner, manager);
                        break;
                    case 9:
                        viewOrUndoRadioLogs(scanner, manager);
                        break;
                    case 10:
                        runPolymorphicHazardPayReport(scanner, manager);
                        break;
                    case 11:
                        runAutomatedVerificationDemo(manager);
                        break;
                    case 0:
                        running = false;
                        System.out.println("Shutting down Heliport Control System. Stay safe!");
                        break;
                    default:
                        System.out.println("[!] Invalid menu option. Please choose a number between 0 and 11.");
                }
            } catch (NumberFormatException e) {
                //Built-in Java exception handling: prevents crash when non-numeric input is entered
                System.out.println("[INPUT ERROR] Please enter a valid integer number (" + e.getMessage() + ").");
            } catch (PadUnsafeOrOverweightException e) {
                //Custom exception handling: displays domain safety message and preserves system state
                System.out.println("[SAFETY ALERT - ACTION REJECTED] " + e.getMessage());
            } catch (NoSuchElementException e) {
                //Built-in Java exception handling: catches operations attempted on empty custom data structures
                System.out.println("[DATA STRUCTURE EMPTY] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[UNEXPECTED ERROR] " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n---------------------- CONTROL MENU ----------------------");
        System.out.println(" 1. View Facility Status (Pads, 2D Grids, Queue, Tarmac)");
        System.out.println(" 2. Register Inbound Helicopter to Airspace Queue");
        System.out.println(" 3. [COMBINED SCENARIO] Clear Next Helicopter to Land");
        System.out.println(" 4. Launch Helicopter from Tarmac (Complete Sortie)");
        System.out.println(" 5. Refuel / Refill Water on Tarmac Helicopter");
        System.out.println(" 6. Assign or Release Ground Unit in 2D Staging Grid");
        System.out.println(" 7. Add New Responder to BST Directory");
        System.out.println(" 8. Search Responder by ID (BST) & Print Sorted Roster");
        System.out.println(" 9. View or Pop Latest Radio Log (Stack)");
        System.out.println("10. Calculate Crew Hazard Pay (Polymorphism Demo)");
        System.out.println("11. Run End-to-End Success & Failure Scenario Demo");
        System.out.println(" 0. Exit");
        System.out.println("----------------------------------------------------------");
    }

    private static void viewFacilityDashboard(HeliportOperationsManager manager) {
        System.out.println("\n=== LANDING PADS & 2D STAGING BAYS ===");
        manager.printAllPadsAndGrids();

        System.out.println("=== AIRSPACE LANDING QUEUE (FIFO) ===");
        manager.getLandingQueue().printQueue();

        System.out.println("\n=== TARMAC FLEET (LINKED LIST) ===");
        manager.getTarmacFleet().printAllHelicopters();
    }

    private static void registerInboundHelicopter(Scanner scanner, HeliportOperationsManager manager) {
        System.out.print("Helicopter Type (1 = Medevac Chopper, 2 = Heavy Fire Chopper): ");
        int type = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter Tail Number (e.g., 4X-EMS or ABC): ");
        String tail = scanner.nextLine();

        System.out.print("Enter Agency Name (e.g., MDA-EMS / FIRE-RESCUE): ");
        String agency = scanner.nextLine();

        System.out.print("Enter Weight in Tons (e.g., 3.0 or 5.8): ");
        double weight = Double.parseDouble(scanner.nextLine());

        System.out.print("Enter Current Fuel in Liters (e.g., 500): ");
        double fuel = Double.parseDouble(scanner.nextLine());

        System.out.print("Enter Hours Until Next Maintenance (e.g., 15): ");
        int maintHours = Integer.parseInt(scanner.nextLine());

        EmergencyHelicopter chopper;
        if (type == 2) {
            System.out.print("Enter Water Tank Capacity in Liters (e.g., 3000): ");
            int waterCap = Integer.parseInt(scanner.nextLine());
            chopper = new HeavyFireChopper(tail, agency, weight, fuel, maintHours, waterCap, waterCap, true);
        } else {
            chopper = new EmergencyHelicopter(tail, agency, weight, fuel, maintHours);
        }

        manager.getLandingQueue().enqueue(chopper);
        manager.getRadioLogStack().push("INBOUND: " + chopper.getTailNumber() + " (" + weight + "t) entered airspace holding queue.");
        System.out.println("[OK] Added to airspace landing queue: " + chopper);
    }

    private static void executeClearToLand(Scanner scanner, HeliportOperationsManager manager)
            throws PadUnsafeOrOverweightException {
        System.out.println("Next in queue: " + manager.getLandingQueue().peek());
        System.out.print("Target Landing Pad ID (PAD-NORTH [6.5t max] or PAD-ROOF [3.5t max]): ");
        String padId = scanner.nextLine();

        System.out.print("Lead Responder ID (e.g., R-101, R-102, R-103, R-104): ");
        String responderId = scanner.nextLine();

        System.out.print("Incident Type (e.g., TRAUMA-TRANSFER, WILDFIRE-SUPPORT): ");
        String incident = scanner.nextLine();

        EmergencyMission mission = manager.clearNextChopperToLand(padId, responderId, incident);
        System.out.println("[SUCCESS] Clearance granted! " + mission);
    }

    private static void executeLaunchFromTarmac(Scanner scanner, HeliportOperationsManager manager)
            throws PadUnsafeOrOverweightException {
        System.out.print("Enter Tail Number on Tarmac to launch (e.g., 4X-MDA): ");
        String rawTail = scanner.nextLine();
        String formattedTail = EmergencyHelicopter.formatAndValidateTailNumber(rawTail);

        System.out.print("Estimated Sortie Duration in Minutes (e.g., 60): ");
        int duration = Integer.parseInt(scanner.nextLine());

        System.out.print("Fuel Consumed in Liters (e.g., 120): ");
        double fuelUsed = Double.parseDouble(scanner.nextLine());

        System.out.print("Scramble Response Time in Minutes (e.g., 4): ");
        int scramble = Integer.parseInt(scanner.nextLine());

        manager.launchHelicopterFromTarmac(formattedTail, duration, fuelUsed, scramble);
        System.out.println("[SUCCESS] " + formattedTail + " has departed and pad is now clear.");
    }

    private static void refuelOrServiceTarmacChopper(Scanner scanner, HeliportOperationsManager manager) {
        System.out.print("Enter Tail Number on Tarmac (e.g., 4X-MDA): ");
        String tail = EmergencyHelicopter.formatAndValidateTailNumber(scanner.nextLine());
        EmergencyHelicopter chopper = manager.getTarmacFleet().searchByTailNumber(tail);

        if (chopper == null) {
            System.out.println("[!] Helicopter " + tail + " not found on the tarmac.");
            return;
        }

        System.out.print("Liters of fuel to add: ");
        double liters = Double.parseDouble(scanner.nextLine());
        chopper.refuel(liters);

        if (chopper instanceof HeavyFireChopper) {
            ((HeavyFireChopper) chopper).refillWaterTank();
            System.out.println("[OK] Refueled and refilled water tank on " + tail);
        } else {
            System.out.println("[OK] Refueled " + tail + ". New fuel level: " + chopper.getFuelLiters() + "L");
        }
    }

    private static void manageStagingBayGrid(Scanner scanner, HeliportOperationsManager manager) {
        System.out.print("Select Pad (PAD-NORTH or PAD-ROOF): ");
        String padId = scanner.nextLine();
        LandingPad pad = manager.findPadById(padId);

        if (pad == null) {
            System.out.println("[!] Pad not found.");
            return;
        }

        System.out.print("Action (1 = Assign Ground Unit to Bay, 2 = Release Ground Unit): ");
        int action = Integer.parseInt(scanner.nextLine());
        System.out.print("Ground Unit Callsign (e.g., AMB-305 or FIRE-09): ");
        String unitCode = scanner.nextLine();

        if (action == 1) {
            boolean assigned = pad.assignGroundUnitToBay(unitCode);
            System.out.println(assigned ? "[OK] Unit parked in staging bay." : "[!] No empty bays available on " + padId);
        } else if (action == 2) {
            boolean released = pad.releaseGroundUnit(unitCode);
            System.out.println(released ? "[OK] Unit cleared from staging bay." : "[!] Unit not found in grid.");
        }
        System.out.print(pad.formatStagingGrid());
    }

    private static void registerNewResponder(Scanner scanner, HeliportOperationsManager manager) {
        System.out.print("Role (1 = Flight Paramedic, 2 = Fire-Rescue Specialist): ");
        int role = Integer.parseInt(scanner.nextLine());

        System.out.print("Responder ID (e.g., R-105): ");
        String id = scanner.nextLine();

        System.out.print("Full Name: ");
        String name = scanner.nextLine();

        if (role == 1) {
            System.out.print("Trauma Certification (e.g., Critical-Care or EMT-P): ");
            String cert = scanner.nextLine();
            manager.getResponderDirectory().insert(new FlightParamedic(id, name, 0, true, cert, 0));
        } else {
            System.out.print("Hazmat Certified? (true/false): ");
            boolean hazmat = Boolean.parseBoolean(scanner.nextLine());
            manager.getResponderDirectory().insert(new FireRescueSpecialist(id, name, 0, true, hazmat, 4));
        }

        manager.getRadioLogStack().push("CREW CHECK-IN: Responder " + name + " [" + id + "] added to BST.");
        System.out.println("[OK] Responder registered in BST directory.");
    }

    private static void searchResponderInBST(Scanner scanner, HeliportOperationsManager manager) {
        System.out.print("Enter Responder ID to search (e.g., R-101): ");
        String id = scanner.nextLine();
        Responder found = manager.getResponderDirectory().search(id);

        if (found != null) {
            System.out.println("[FOUND] " + found);
        } else {
            System.out.println("[NOT FOUND] No responder with ID: " + id);
        }

        System.out.println("\n--- Full Responder Roster (In-Order BST Traversal) ---");
        manager.getResponderDirectory().printInOrder();
    }

    private static void viewOrUndoRadioLogs(Scanner scanner, HeliportOperationsManager manager) {
        System.out.println("\n--- Radio Log Stack (Newest First) ---");
        manager.getRadioLogStack().printAllLogs();

        System.out.print("Do you want to POP (retract) the top log entry? (1 = Yes, 0 = No): ");
        int popChoice = Integer.parseInt(scanner.nextLine());
        if (popChoice == 1) {
            String popped = manager.getRadioLogStack().pop();
            System.out.println("[POPPED] Removed entry: " + popped);
        }
    }

    private static void runPolymorphicHazardPayReport(Scanner scanner, HeliportOperationsManager manager) {
        System.out.print("Enter mission duration in minutes for hazard pay calculation (e.g., 90): ");
        int minutes = Integer.parseInt(scanner.nextLine());
        manager.calculateAndDisplayShiftHazardPay(minutes);
    }

    /*Demonstrates both a rejected combined scenario (state preserved)
    and a successful combined scenario in one clean run*/
    private static void runAutomatedVerificationDemo(HeliportOperationsManager manager) {
        System.out.println("\n=== RUNNING SECTION 7 COMBINED USE-CASE VERIFICATION ===");

        //FAILURE CASE: HeavyFireChopper 4X-FIR (5.8t) tries to land on PAD-ROOF (3.5t limit)
        System.out.println("\n[TEST A - EXPECTED FAILURE] Attempting to land 5.8t HeavyFireChopper on 3.5t PAD-ROOF...");
        try {
            manager.clearNextChopperToLand("PAD-ROOF", "R-101", "ROOFTOP-TRANSFER");
        } catch (PadUnsafeOrOverweightException e) {
            System.out.println("  Caught Expected Exception -> " + e.getMessage());
            System.out.println("  Verifying state integrity: Queue size is still " +
                    manager.getLandingQueue().getSize() +
                    ", PAD-ROOF occupied = " + manager.findPadById("PAD-ROOF").isOccupied());
        }

        //SUCCESS CASE: HeavyFireChopper 4X-FIR (5.8t) lands on PAD-NORTH (6.5t limit)
        System.out.println("\n[TEST B - EXPECTED SUCCESS] Redirecting 4X-FIR to heavy-duty PAD-NORTH (6.5t limit)...");
        try {
            EmergencyMission mission = manager.clearNextChopperToLand("PAD-NORTH", "R-101", "HIGH-RISE-FIRE");
            System.out.println("  Mission Created -> " + mission);
            System.out.println("  Verifying updated state: Queue size is now " +
                    manager.getLandingQueue().getSize() +
                    ", PAD-NORTH occupied = " + manager.findPadById("PAD-NORTH").isOccupied() +
                    ", Tarmac fleet count = " + manager.getTarmacFleet().getSize());
        } catch (PadUnsafeOrOverweightException e) {
            System.out.println("  Unexpected failure: " + e.getMessage());
        }
    }
}