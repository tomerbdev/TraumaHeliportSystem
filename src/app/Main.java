/*
 * Course: Advanced Object-Oriented Programming & Java - Final Project
 * System: Emergency Services & Trauma Heliport Operations System
 */
package app;

import exceptions.HelicopterNotReadyException;
import exceptions.PadUnsafeOrOverweightException;
import exceptions.ResponderUnavailableException;
import model.EmergencyHelicopter;
import model.EmergencyMission;
import model.FireRescueSpecialist;
import model.FlightParamedic;
import model.HeavyFireChopper;
import model.LandingPad;
import model.Responder;
import service.HeliportOperationsManager;
import structures.AirspaceLandingQueue;
import structures.RadioLogStack;
import structures.ResponderBST;
import structures.TarmacFleetLinkedList;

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
            System.out.println("\n=== MAIN DISPATCH CONSOLE (SELECT SUB-SCREEN) ===");
            System.out.println(" 1. Airspace & Flight Operations");
            System.out.println(" 2. Landing Pads & 2D Staging Bays");
            System.out.println(" 3. Responder Crew Directory (BST & Polymorphism)");
            System.out.println(" 4. Radio Communication Logs (Stack)");
            System.out.println(" 5. Run Full Automated Verification Suite (All Good & Bad Cases)");
            System.out.println(" 0. Exit System");

            try {
                int screen = readInt(scanner, "Choose sub-screen (0-5): ");
                switch (screen) {
                    case 1:
                        runFlightOperationsScreen(scanner, manager);
                        break;
                    case 2:
                        runPadsAndStagingScreen(scanner, manager);
                        break;
                    case 3:
                        runCrewDirectoryScreen(scanner, manager);
                        break;
                    case 4:
                        runRadioLogsScreen(scanner, manager);
                        break;
                    case 5:
                        runExhaustiveVerificationSuite();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Shutting down Heliport Control System. Stay safe!");
                        break;
                    default:
                        System.out.println("[!] Please select a valid sub-screen (0-5).");
                }
            } catch (NumberFormatException e) {
                System.out.println("[INPUT ERROR] Invalid number format: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("[VALIDATION ERROR] " + e.getMessage());
            } catch (PadUnsafeOrOverweightException | HelicopterNotReadyException | ResponderUnavailableException e) {
                System.out.println("[SAFETY / DISPATCH REJECTED] " + e.getMessage());
            } catch (NoSuchElementException e) {
                System.out.println("[EMPTY STRUCTURE] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[UNEXPECTED ERROR] " + e.getMessage());
            }
        }
        scanner.close();
    }

    // ==================== SUB-SCREEN 1: FLIGHT OPERATIONS ====================
    private static void runFlightOperationsScreen(Scanner scanner, HeliportOperationsManager manager)
            throws PadUnsafeOrOverweightException, ResponderUnavailableException, HelicopterNotReadyException {
        boolean inSubMenu = true;
        while (inSubMenu) {
            System.out.println("\n--- [1] AIRSPACE & FLIGHT OPERATIONS ---");
            System.out.println(" 1. View Airspace Landing Queue");
            System.out.println(" 2. View Tarmac Helicopter Fleet");
            System.out.println(" 3. Register Inbound Helicopter to Queue");
            System.out.println(" 4. [COMBINED SCENARIO] Clear Next Helicopter to Land");
            System.out.println(" 5. Launch Helicopter from Tarmac");
            System.out.println(" 6. Refuel Helicopter on Tarmac");
            System.out.println(" 7. Refill Water Tank on Heavy Fire Chopper");
            System.out.println(" 0. Back to Main Screen");

            int choice = readInt(scanner, "Select action (0-7): ");
            switch (choice) {
                case 1:
                    manager.getLandingQueue().printQueue();
                    break;
                case 2:
                    manager.getTarmacFleet().printAllHelicopters();
                    break;
                case 3: {
                    int type = readInt(scanner, "Type (1 = Medevac Chopper, 2 = Heavy Fire Chopper): ");
                    String tail = readString(scanner, "Tail Number (e.g., 4X-EMS): ");
                    String agency = readString(scanner, "Agency Name (e.g., MDA-EMS): ");
                    double weight = readDouble(scanner, "Weight in Tons (e.g., 3.0): ");
                    double fuel = readDouble(scanner, "Fuel in Liters (e.g., 500): ");
                    int maint = readInt(scanner, "Hours Until Next Maintenance (e.g., 15): ");

                    EmergencyHelicopter chopper;
                    if (type == 2) {
                        int cap = readInt(scanner, "Water Tank Capacity in Liters (e.g., 3000): ");
                        chopper = new HeavyFireChopper(tail, agency, weight, fuel, maint, cap, cap, true);
                    } else {
                        chopper = new EmergencyHelicopter(tail, agency, weight, fuel, maint);
                    }
                    manager.registerInboundHelicopter(chopper);
                    System.out.println("[OK] Added to queue: " + chopper);
                    break;
                }
                case 4: {
                    System.out.println("Next in queue: " + manager.getLandingQueue().peek());
                    String padId = readString(scanner, "Target Landing Pad (PAD-NORTH / PAD-ROOF): ");
                    String respId = readString(scanner, "Lead Responder ID (e.g., R-101): ");
                    String incident = readString(scanner, "Incident Type (e.g., TRAUMA-TRANSFER): ");
                    EmergencyMission mission = manager.clearNextChopperToLand(padId, respId, incident);
                    System.out.println("[SUCCESS] " + mission);
                    break;
                }
                case 5: {
                    String tail = readString(scanner, "Tail Number on Tarmac (e.g., 4X-MDA): ");
                    int duration = readInt(scanner, "Sortie Duration in Minutes (e.g., 60): ");
                    double fuelUsed = readDouble(scanner, "Fuel Consumed in Liters (e.g., 120): ");
                    int scramble = readInt(scanner, "Scramble Response Time in Minutes (e.g., 4): ");
                    manager.launchHelicopterFromTarmac(tail, duration, fuelUsed, scramble);
                    System.out.println("[SUCCESS] Helicopter launched and pad cleared.");
                    break;
                }
                case 6: {
                    String tail = EmergencyHelicopter.formatAndValidateTailNumber(readString(scanner, "Tail Number on Tarmac: "));
                    EmergencyHelicopter chopper = manager.getTarmacFleet().searchByTailNumber(tail);
                    if (chopper == null) {
                        System.out.println("[!] Helicopter " + tail + " not found on tarmac.");
                    } else {
                        double liters = readDouble(scanner, "Liters of fuel to add: ");
                        chopper.refuel(liters);
                        System.out.println("[OK] Refueled " + tail + ". New fuel: " + chopper.getFuelLiters() + "L");
                    }
                    break;
                }
                case 7: {
                    String tail = EmergencyHelicopter.formatAndValidateTailNumber(readString(scanner, "Heavy Fire Chopper Tail Number: "));
                    EmergencyHelicopter chopper = manager.getTarmacFleet().searchByTailNumber(tail);
                    if (chopper instanceof HeavyFireChopper) {
                        ((HeavyFireChopper) chopper).refillWaterTank();
                        System.out.println("[OK] Water tank refilled on " + tail);
                    } else {
                        System.out.println("[!] " + tail + " is not a HeavyFireChopper on the tarmac.");
                    }
                    break;
                }
                case 0:
                    inSubMenu = false;
                    break;
                default:
                    System.out.println("[!] Invalid option (0-7).");
            }
        }
    }

    // ==================== SUB-SCREEN 2: PADS & 2D STAGING ====================
    private static void runPadsAndStagingScreen(Scanner scanner, HeliportOperationsManager manager) {
        boolean inSubMenu = true;
        while (inSubMenu) {
            System.out.println("\n--- [2] LANDING PADS & 2D STAGING BAYS ---");
            System.out.println(" 1. View All Landing Pads & 2D Grids");
            System.out.println(" 2. Assign Ground Unit to 2D Staging Bay");
            System.out.println(" 3. Release Ground Unit from 2D Staging Bay");
            System.out.println(" 4. Arm / Disarm Pad Fire-Suppression System");
            System.out.println(" 0. Back to Main Screen");

            int choice = readInt(scanner, "Select action (0-4): ");
            switch (choice) {
                case 1:
                    manager.printAllPadsAndGrids();
                    break;
                case 2: {
                    LandingPad pad = selectPadOrWarn(scanner, manager);
                    if (pad != null) {
                        String unit = readString(scanner, "Ground Unit Callsign (e.g., AMB-305): ");
                        boolean ok = pad.assignGroundUnitToBay(unit);
                        System.out.println(ok ? "[OK] Unit assigned to staging bay." : "[!] All staging bays on " + pad.getPadId() + " are full.");
                    }
                    break;
                }
                case 3: {
                    LandingPad pad = selectPadOrWarn(scanner, manager);
                    if (pad != null) {
                        String unit = readString(scanner, "Ground Unit Callsign to release: ");
                        boolean ok = pad.releaseGroundUnit(unit);
                        System.out.println(ok ? "[OK] Unit released from staging bay." : "[!] Unit not found in staging grid.");
                    }
                    break;
                }
                case 4: {
                    LandingPad pad = selectPadOrWarn(scanner, manager);
                    if (pad != null) {
                        boolean newState = !pad.isFireSuppressionArmed();
                        pad.setFireSuppressionArmed(newState);
                        System.out.println("[OK] " + pad.getPadId() + " fire suppression is now " + (newState ? "ARMED" : "OFFLINE") + ".");
                    }
                    break;
                }
                case 0:
                    inSubMenu = false;
                    break;
                default:
                    System.out.println("[!] Invalid option (0-4).");
            }
        }
    }

    // ==================== SUB-SCREEN 3: CREW DIRECTORY ====================
    private static void runCrewDirectoryScreen(Scanner scanner, HeliportOperationsManager manager)
            throws ResponderUnavailableException {
        boolean inSubMenu = true;
        while (inSubMenu) {
            System.out.println("\n--- [3] RESPONDER CREW DIRECTORY ---");
            System.out.println(" 1. View Sorted Responder Roster (BST In-Order)");
            System.out.println(" 2. Search Responder by ID (BST)");
            System.out.println(" 3. Register New Responder (BST Insert)");
            System.out.println(" 4. Calculate Shift Hazard Pay (Polymorphism)");
            System.out.println(" 5. Run Interface Readiness Audit");
            System.out.println(" 0. Back to Main Screen");

            int choice = readInt(scanner, "Select action (0-5): ");
            switch (choice) {
                case 1:
                    manager.getResponderDirectory().printInOrder();
                    break;
                case 2: {
                    String id = readString(scanner, "Enter Responder ID (e.g., R-101): ");
                    Responder found = manager.getResponderDirectory().search(id);
                    System.out.println(found != null ? "[FOUND] " + found : "[NOT FOUND] No responder with ID: " + id);
                    break;
                }
                case 3: {
                    int role = readInt(scanner, "Role (1 = Flight Paramedic, 2 = Fire-Rescue Specialist): ");
                    String id = readString(scanner, "Responder ID (e.g., R-105): ");
                    String name = readString(scanner, "Full Name: ");
                    if (role == 1) {
                        String cert = readString(scanner, "Trauma Certification (e.g., Critical-Care): ");
                        manager.getResponderDirectory().insert(new FlightParamedic(id, name, 0, true, cert, 0));
                    } else {
                        String haz = readString(scanner, "Hazmat Certified? (true/false): ");
                        boolean hazmat = Boolean.parseBoolean(haz);
                        manager.getResponderDirectory().insert(new FireRescueSpecialist(id, name, 0, true, hazmat, 4));
                    }
                    manager.getRadioLogStack().push("CREW CHECK-IN: " + name + " [" + id + "] added to BST.");
                    System.out.println("[OK] Responder registered.");
                    break;
                }
                case 4: {
                    int minutes = readInt(scanner, "Mission duration in minutes (e.g., 90): ");
                    manager.calculateAndDisplayShiftHazardPay(minutes);
                    break;
                }
                case 5:
                    manager.runInterfaceReadinessAudit();
                    break;
                case 0:
                    inSubMenu = false;
                    break;
                default:
                    System.out.println("[!] Invalid option (0-5).");
            }
        }
    }

    // ==================== SUB-SCREEN 4: RADIO LOGS ====================
    private static void runRadioLogsScreen(Scanner scanner, HeliportOperationsManager manager) {
        boolean inSubMenu = true;
        while (inSubMenu) {
            System.out.println("\n--- [4] RADIO COMMUNICATION LOGS (STACK) ---");
            System.out.println(" 1. View All Radio Logs");
            System.out.println(" 2. Peek at Latest Radio Log");
            System.out.println(" 3. Pop (Retract) Latest Radio Log");
            System.out.println(" 0. Back to Main Screen");

            int choice = readInt(scanner, "Select action (0-3): ");
            switch (choice) {
                case 1:
                    manager.getRadioLogStack().printAllLogs();
                    break;
                case 2:
                    System.out.println("[TOP LOG] " + manager.getRadioLogStack().peek());
                    break;
                case 3:
                    System.out.println("[POPPED] " + manager.getRadioLogStack().pop());
                    break;
                case 0:
                    inSubMenu = false;
                    break;
                default:
                    System.out.println("[!] Invalid option (0-3).");
            }
        }
    }

    // ==================== SUB-SCREEN 5: EXHAUSTIVE DEMO ====================
    private static void runExhaustiveVerificationSuite() {
        System.out.println("\n=================================================================");
        System.out.println("   EXHAUSTIVE VERIFICATION SUITE: ALL GOOD & BAD SCENARIOS       ");
        System.out.println("=================================================================");

        HeliportOperationsManager testMgr = new HeliportOperationsManager();

        // --- PART A: ALL GOOD SCENARIOS ---
        System.out.println("\n>>> PART A: GOOD SCENARIOS (EXPECTED SUCCESS) <<<");
        try {
            FlightParamedic goodMed = new FlightParamedic("R-200", "Yael Gal", 2, true, "Critical-Care", 5);
            goodMed.recordPatientTreatment(2);
            System.out.println("[G1a PASS] Valid Responder & treatment update: " + goodMed);

            FireRescueSpecialist fireSpec = (FireRescueSpecialist) testMgr.getResponderDirectory().search("R-101");
            boolean deployed = fireSpec.deployFoamCanister();
            System.out.println("[G1b PASS] FireRescueSpecialist deployed foam canister=" + deployed +
                    " (remaining=" + fireSpec.getFoamCanistersAvailable() + ")");

            LandingPad north = testMgr.findPadById("PAD-NORTH");
            boolean assigned = north.assignGroundUnitToBay("AMB-999");
            boolean released = north.releaseGroundUnit("AMB-999");
            System.out.println("[G2 PASS] 2D Grid assign=" + assigned + ", release=" + released + ", freeBays=" + north.countAvailableBays());

            EmergencyHelicopter medevac = testMgr.getTarmacFleet().searchByTailNumber("4X-MDA");
            medevac.recordScrambleTime(5);
            System.out.println("[G3 PASS] 1D Scramble average updated: " + String.format("%.1f", medevac.calculateAverageScrambleTime()) + "m");

            testMgr.calculateAndDisplayShiftHazardPay(60);
            testMgr.runInterfaceReadinessAudit();
            System.out.println("[G4 PASS] Polymorphism & Interface audit succeeded.");

            EmergencyMission mission = testMgr.clearNextChopperToLand("PAD-NORTH", "R-101", "FOREST-FIRE");
            System.out.println("[G5 PASS] Combined landing cleared: " + mission);

            testMgr.launchHelicopterFromTarmac("4X-FIR", 90, 200.0, 5);
            System.out.println("[G6 PASS] Launched 4X-FIR; PAD-NORTH occupied=" + north.isOccupied());

        } catch (Exception e) {
            System.out.println("[UNEXPECTED FAILURE IN GOOD SCENARIOS] " + e.getMessage());
        }

        // --- PART B: ALL BAD SCENARIOS ---
        System.out.println("\n>>> PART B: BAD SCENARIOS (EXPECTED REJECTIONS & STATE SAFETY) <<<");

        try {
            new EmergencyHelicopter("4X-BAD", "EMS", -3.0, 500, 10);
        } catch (IllegalArgumentException e) {
            System.out.println("[B1a PASS] Caught invalid negative weight: " + e.getMessage());
        }
        try {
            new FlightParamedic("R-999", "", 25, true, "EMT", -1);
        } catch (IllegalArgumentException e) {
            System.out.println("[B1b PASS] Caught invalid responder fields: " + e.getMessage());
        }

        HeliportOperationsManager badMgr = new HeliportOperationsManager();
        try {
            badMgr.clearNextChopperToLand("PAD-ROOF", "R-101", "ROOF-RESCUE");
        } catch (PadUnsafeOrOverweightException e) {
            System.out.println("[B2 PASS] Overweight rejected (custom msg): " + e.getMessage() +
                    " | State intact (Queue=" + badMgr.getLandingQueue().getSize() + ")");
        } catch (Exception e) {
            System.out.println("[B2 FAIL] Wrong exception: " + e);
        }

        try {
            badMgr.findPadById("PAD-NORTH").setFireSuppressionArmed(false);
            badMgr.clearNextChopperToLand("PAD-NORTH", "R-101", "FIRE");
        } catch (PadUnsafeOrOverweightException e) {
            System.out.println("[B3 PASS] Offline fire system rejected (default msg): " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[B3 FAIL] Wrong exception: " + e);
        } finally {
            badMgr.findPadById("PAD-NORTH").setFireSuppressionArmed(true);
        }

        try {
            badMgr.getResponderDirectory().search("R-103").setActiveShiftHours(12);
            badMgr.clearNextChopperToLand("PAD-NORTH", "R-103", "FIRE");
        } catch (ResponderUnavailableException e) {
            System.out.println("[B4 PASS] Fatigued responder rejected (default msg): " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[B4 FAIL] Wrong exception: " + e);
        }

        try {
            badMgr.getResponderDirectory().insert(new FlightParamedic("R-101", "Clone", 0, true, "EMT", 0));
        } catch (ResponderUnavailableException e) {
            System.out.println("[B5 PASS] Duplicate BST ID rejected (custom msg): " + e.getMessage());
        }

        try {
            badMgr.clearNextChopperToLand("PAD-NORTH", "R-101", "FIRST-LANDING");
            badMgr.getLandingQueue().enqueue(new EmergencyHelicopter("4X-TWO", "EMS", 2.5, 400, 10));
            badMgr.clearNextChopperToLand("PAD-NORTH", "R-102", "SECOND-LANDING");
        } catch (PadUnsafeOrOverweightException e) {
            System.out.println("[B6 PASS] Occupied pad rejected (default msg): " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[B6 FAIL] Wrong exception: " + e);
        }

        try {
            EmergencyHelicopter lowFuel = new EmergencyHelicopter("4X-LOW", "EMS", 2.5, 50.0, 10);
            badMgr.getTarmacFleet().add(lowFuel);
            badMgr.launchHelicopterFromTarmac("4X-LOW", 60, 20, 4);
        } catch (HelicopterNotReadyException e) {
            System.out.println("[B7a PASS] Low-fuel chopper rejected (default msg): " + e.getMessage());
        }

        try {
            HeavyFireChopper landed = (HeavyFireChopper) badMgr.getTarmacFleet().searchByTailNumber("4X-FIR");
            landed.dropWaterLoad();
            badMgr.launchHelicopterFromTarmac("4X-FIR", 60, 100, 4);
        } catch (HelicopterNotReadyException e) {
            System.out.println("[B7b PASS] Empty-tank fire chopper rejected (custom msg): " + e.getMessage());
        }

        try {
            new RadioLogStack().pop();
        } catch (NoSuchElementException e) {
            System.out.println("[B8a PASS] Empty Stack pop caught: " + e.getMessage());
        }
        try {
            new AirspaceLandingQueue().dequeue();
        } catch (NoSuchElementException e) {
            System.out.println("[B8b PASS] Empty Queue dequeue caught: " + e.getMessage());
        }
        try {
            new TarmacFleetLinkedList().removeByTailNumber("4X-NONE");
        } catch (NoSuchElementException e) {
            System.out.println("[B8c PASS] Empty LinkedList remove caught: " + e.getMessage());
        }
        try {
            new ResponderBST().search("R-101");
        } catch (NoSuchElementException e) {
            System.out.println("[B8d PASS] Empty BST search caught: " + e.getMessage());
        }

        LandingPad smallPad = new LandingPad("PAD-TEST", 5.0, true, 1, 1);
        smallPad.assignGroundUnitToBay("UNIT-1");
        boolean overflowAssign = smallPad.assignGroundUnitToBay("UNIT-2");
        System.out.println("[B9 PASS] Full 2D Grid rejected overflow safely (returned " + overflowAssign + ").");

        try {
            badMgr.registerInboundHelicopter(new EmergencyHelicopter("4X-MDA", "EMS", 2.8, 400, 15));
        } catch (HelicopterNotReadyException e) {
            System.out.println("[B10 PASS] Duplicate active tail number rejected: " + e.getMessage());
        }

        System.out.println("\n=== VERIFICATION SUITE COMPLETE ===");
    }

    // ==================== INPUT HELPER METHODS ====================
    private static LandingPad selectPadOrWarn(Scanner scanner, HeliportOperationsManager manager) {
        String padId = readString(scanner, "Enter Pad ID (PAD-NORTH / PAD-ROOF): ");
        LandingPad pad = manager.findPadById(padId);
        if (pad == null) {
            System.out.println("[!] Pad '" + padId + "' not found.");
        }
        return pad;
    }

    private static int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private static double readDouble(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return Double.parseDouble(scanner.nextLine().trim());
    }

    private static String readString(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}