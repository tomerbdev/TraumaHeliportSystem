/*
 * Course: Advanced Object-Oriented Programming & Java - Final Project
 * System: Emergency Services & Trauma Heliport Operations System
 */
package app;

import exceptions.HelicopterNotReadyException;
import exceptions.PadUnsafeOrOverweightException;
import exceptions.ResponderUnavailableException;
import model.EmergencyDeployable;
import model.EmergencyHelicopter;
import model.EmergencyMission;
import model.FireRescueSpecialist;
import model.FlightParamedic;
import model.HeavyFireChopper;
import model.LandingPad;
import model.Responder;
import service.HeliportOperationsManager;
import structures.AirspaceLandingQueue;
import structures.FleetListADT;
import structures.LandingQueueADT;
import structures.LogStackADT;
import structures.RadioLogStack;
import structures.ResponderBST;
import structures.ResponderTreeADT;
import structures.TarmacFleetLinkedList;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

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
            System.out.println(" 5. Run Full Automated Verification Suite (40 Good, Boundary & Bad Cases)");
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

    // ==================== SUB-SCREEN 5: FULL 40-TEST VERIFICATION SUITE ====================
    public static void runExhaustiveVerificationSuite() {
        totalTests = 0;
        passedTests = 0;
        failedTests = 0;

        System.out.println("\n=================================================================");
        System.out.println("   TRAUMA HELIPORT SYSTEM - EXHAUSTIVE VERIFICATION SUITE (40)   ");
        System.out.println("=================================================================");

        // --- GROUP 1: RESPONDER HIERARCHY & DEFENSIVE VALIDATIONS ---
        System.out.println("\n--- [GROUP 1] Responder, FlightParamedic & FireRescueSpecialist ---");

        runTest("UT-01: FlightParamedic valid construction normalizes ID & trims name", () -> {
            FlightParamedic p = new FlightParamedic("  r-201 ", "  Dana Mor  ", 4, true, "Critical-Care", 10);
            assertEquals("R-201", p.getResponderId());
            assertEquals("Dana Mor", p.getFullName());
            assertEquals(4, p.getActiveShiftHours());
            assertTrue(p.isOnDuty());
            assertEquals("Critical-Care", p.getTraumaCertificationLevel());
            assertEquals(10, p.getPatientsTreatedCount());
        });

        runTest("UT-02: Responder rejects null or blank ID", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    new FlightParamedic(null, "Dana", 2, true, "EMT", 0));
            assertThrows(IllegalArgumentException.class, () ->
                    new FlightParamedic("   ", "Dana", 2, true, "EMT", 0));
        });

        runTest("UT-03: Responder rejects null or blank full name", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    new FlightParamedic("R-1", null, 2, true, "EMT", 0));
            assertThrows(IllegalArgumentException.class, () ->
                    new FlightParamedic("R-1", "   ", 2, true, "EMT", 0));
        });

        runTest("UT-04: Responder rejects shift hours < 0 or > 24", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    new FireRescueSpecialist("R-1", "Avi", -1, true, true, 2));
            assertThrows(IllegalArgumentException.class, () ->
                    new FireRescueSpecialist("R-1", "Avi", 25, true, true, 2));
        });

        runTest("UT-05: Responder logShiftHours adds hours & blocks exceeding 24h", () -> {
            Responder r = new FlightParamedic("R-1", "Avi", 10, true, "EMT", 0);
            r.logShiftHours(5);
            assertEquals(15, r.getActiveShiftHours());
            assertThrows(IllegalArgumentException.class, () -> r.logShiftHours(0));
            assertThrows(IllegalArgumentException.class, () -> r.logShiftHours(-2));
            assertThrows(IllegalArgumentException.class, () -> r.logShiftHours(10));
        });

        runTest("UT-06: FlightParamedic rejects blank certification or negative patients", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    new FlightParamedic("R-1", "Avi", 2, true, "", 0));
            assertThrows(IllegalArgumentException.class, () ->
                    new FlightParamedic("R-1", "Avi", 2, true, "EMT", -1));
        });

        runTest("UT-07: FlightParamedic recordPatientTreatment & canHandleCriticalTrauma", () -> {
            FlightParamedic p = new FlightParamedic("R-1", "Maya", 4, true, "Critical-Care", 5);
            assertTrue(p.canHandleCriticalTrauma());
            p.recordPatientTreatment(3);
            assertEquals(8, p.getPatientsTreatedCount());
            assertThrows(IllegalArgumentException.class, () -> p.recordPatientTreatment(0));

            FlightParamedic basic = new FlightParamedic("R-2", "Noa", 4, true, "EMT-P", 5);
            assertFalse(basic.canHandleCriticalTrauma());
        });

        runTest("UT-08: FireRescueSpecialist foam deployment, restock & negative guard", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    new FireRescueSpecialist("R-1", "Omer", 2, true, true, -1));
            FireRescueSpecialist f = new FireRescueSpecialist("R-1", "Omer", 2, true, true, 1);
            assertTrue(f.deployFoamCanister());
            assertEquals(0, f.getFoamCanistersAvailable());
            assertFalse(f.deployFoamCanister());
            f.restockFoam(4);
            assertEquals(4, f.getFoamCanistersAvailable());
            assertThrows(IllegalArgumentException.class, () -> f.restockFoam(0));
        });

        // --- GROUP 2: HELICOPTER HIERARCHY ---
        System.out.println("\n--- [GROUP 2] EmergencyHelicopter & HeavyFireChopper ---");

        runTest("UT-09: EmergencyHelicopter valid construction & defensive array copy", () -> {
            EmergencyHelicopter h = new EmergencyHelicopter("4X-EMS", "MDA", 3.2, 450.0, 12);
            assertEquals("4X-EMS", h.getTailNumber());
            assertEquals("MDA", h.getAgencyName());
            assertEquals(3.2, h.getWeightTons(), 0.001);
            assertEquals(450.0, h.getFuelLiters(), 0.001);
            assertEquals(12, h.getHoursUntilMaintenance());

            int[] copy = h.getRecentScrambleMinutes();
            copy[0] = 999;
            assertEquals(0.0, h.calculateAverageScrambleTime(), 0.001);
        });

        runTest("UT-10: EmergencyHelicopter rejects invalid agency, weight, fuel, or maintenance", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    new EmergencyHelicopter("4X-EMS", " ", 3.0, 400, 10));
            assertThrows(IllegalArgumentException.class, () ->
                    new EmergencyHelicopter("4X-EMS", "MDA", 0.0, 400, 10));
            assertThrows(IllegalArgumentException.class, () ->
                    new EmergencyHelicopter("4X-EMS", "MDA", 25.1, 400, 10));
            assertThrows(IllegalArgumentException.class, () ->
                    new EmergencyHelicopter("4X-EMS", "MDA", 3.0, -1.0, 10));
            assertThrows(IllegalArgumentException.class, () ->
                    new EmergencyHelicopter("4X-EMS", "MDA", 3.0, 400, -1));
        });

        runTest("UT-11: Refuel & completeFlightLeg update fuel and maintenance safely", () -> {
            EmergencyHelicopter h = new EmergencyHelicopter("4X-EMS", "MDA", 3.0, 200.0, 5);
            h.refuel(150.0);
            assertEquals(350.0, h.getFuelLiters(), 0.001);
            assertThrows(IllegalArgumentException.class, () -> h.refuel(0));

            h.completeFlightLeg(400.0, 8);
            assertEquals(0.0, h.getFuelLiters(), 0.001);
            assertEquals(0, h.getHoursUntilMaintenance());
            assertThrows(IllegalArgumentException.class, () -> h.completeFlightLeg(-10, 1));
        });

        runTest("UT-12: HeavyFireChopper validates water capacity & current water bounds", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    new HeavyFireChopper("4X-FIR", "FIRE", 5.5, 600, 10, 0, 0, true));
            assertThrows(IllegalArgumentException.class, () ->
                    new HeavyFireChopper("4X-FIR", "FIRE", 5.5, 600, 10, 2000, -5, true));
            assertThrows(IllegalArgumentException.class, () ->
                    new HeavyFireChopper("4X-FIR", "FIRE", 5.5, 600, 10, 2000, 2001, true));
        });

        runTest("UT-13: HeavyFireChopper pre-dispatch check fails on faulted thermal cam or empty water", () -> {
            HeavyFireChopper noCam = new HeavyFireChopper("4X-CAM", "FIRE", 5.5, 600, 10, 2000, 2000, false);
            assertFalse(noCam.isReadyForDispatch());
            assertThrows(HelicopterNotReadyException.class, noCam::performPreDispatchCheck);

            HeavyFireChopper noWater = new HeavyFireChopper("4X-DRY", "FIRE", 5.5, 600, 10, 2000, 0, true);
            assertFalse(noWater.isReadyForDispatch());
            assertThrows(HelicopterNotReadyException.class, noWater::performPreDispatchCheck);
        });

        runTest("UT-14: HeavyFireChopper dropWaterLoad & refillWaterTank lifecycle", () -> {
            HeavyFireChopper chopper = new HeavyFireChopper("4X-H2O", "FIRE", 5.5, 600, 10, 3000, 2500, true);
            assertEquals(2500, chopper.dropWaterLoad());
            assertEquals(0, chopper.getCurrentWaterLiters());
            chopper.refillWaterTank();
            assertEquals(3000, chopper.getCurrentWaterLiters());
        });

        // --- GROUP 3: LANDING PAD & MISSION ---
        System.out.println("\n--- [GROUP 3] LandingPad & EmergencyMission ---");

        runTest("UT-15: LandingPad validates ID, max weight, and positive grid dimensions", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    new LandingPad("", 5.0, true, 2, 2));
            assertThrows(IllegalArgumentException.class, () ->
                    new LandingPad("PAD-1", 0.0, true, 2, 2));
            assertThrows(IllegalArgumentException.class, () ->
                    new LandingPad("PAD-1", 5.0, true, 0, 2));
            assertThrows(IllegalArgumentException.class, () ->
                    new LandingPad("PAD-1", 5.0, true, 2, -1));
        });

        runTest("UT-16: LandingPad landHelicopter & clearPad toggle occupancy state", () -> {
            LandingPad pad = new LandingPad("PAD-1", 5.0, true, 2, 2);
            assertFalse(pad.isOccupied());
            assertEquals("NONE", pad.getCurrentHelicopterTail());

            pad.landHelicopter("4X-MDA");
            assertTrue(pad.isOccupied());
            assertEquals("4X-MDA", pad.getCurrentHelicopterTail());

            pad.clearPad();
            assertFalse(pad.isOccupied());
            assertEquals("NONE", pad.getCurrentHelicopterTail());
        });

        runTest("UT-17: EmergencyMission rejects null arguments or blank mission/incident IDs", () -> {
            LandingPad pad = new LandingPad("PAD-1", 5.0, true, 2, 2);
            FlightParamedic p = new FlightParamedic("R-1", "Maya", 2, true, "EMT", 0);
            EmergencyHelicopter h = new EmergencyHelicopter("4X-MDA", "EMS", 2.8, 400, 10);

            assertThrows(IllegalArgumentException.class, () -> new EmergencyMission("", "FIRE", h, p, pad));
            assertThrows(IllegalArgumentException.class, () -> new EmergencyMission("M-1", " ", h, p, pad));
            assertThrows(IllegalArgumentException.class, () -> new EmergencyMission("M-1", "FIRE", null, p, pad));
            assertThrows(IllegalArgumentException.class, () -> new EmergencyMission("M-1", "FIRE", h, null, pad));
            assertThrows(IllegalArgumentException.class, () -> new EmergencyMission("M-1", "FIRE", h, p, null));
        });

        runTest("UT-18: EmergencyMission closeMission updates chopper, responder, pad & becomes inactive", () -> {
            LandingPad pad = new LandingPad("PAD-1", 5.0, true, 2, 2);
            pad.landHelicopter("4X-MDA");
            FlightParamedic p = new FlightParamedic("R-1", "Maya", 3, true, "EMT", 0);
            EmergencyHelicopter h = new EmergencyHelicopter("4X-MDA", "EMS", 2.8, 500, 10);

            EmergencyMission m = new EmergencyMission("m-101", "trauma", h, p, pad);
            assertEquals("M-101", m.getMissionId());
            assertEquals("TRAUMA", m.getIncidentType());
            assertTrue(m.isActive());

            m.closeMission(120, 150.0, 4);
            assertFalse(m.isActive());
            assertFalse(pad.isOccupied());
            assertEquals(350.0, h.getFuelLiters(), 0.001);
            assertEquals(8, h.getHoursUntilMaintenance());
            assertEquals(5, p.getActiveShiftHours());

            m.closeMission(120, 150.0, 4);
            assertEquals(350.0, h.getFuelLiters(), 0.001);
        });

        // --- GROUP 4: 1D/2D ARRAYS & STRINGS ---
        System.out.println("\n--- [GROUP 4] 1D/2D Arrays & String Validation ---");

        runTest("UT-19: Tail number validation preserves canonical 4X-XXX", () -> {
            assertEquals("4X-MDA", EmergencyHelicopter.formatAndValidateTailNumber("4x-mda"));
        });

        runTest("UT-20: Tail number validation converts 3-char & short codes to 4X-XXX", () -> {
            assertEquals("4X-EMS", EmergencyHelicopter.formatAndValidateTailNumber("ems"));
            assertEquals("4X-AB", EmergencyHelicopter.formatAndValidateTailNumber("ab"));
        });

        runTest("UT-21: Tail number validation rejects null or empty strings", () -> {
            assertThrows(IllegalArgumentException.class, () ->
                    EmergencyHelicopter.formatAndValidateTailNumber(null));
            assertThrows(IllegalArgumentException.class, () ->
                    EmergencyHelicopter.formatAndValidateTailNumber("   "));
        });

        runTest("UT-22: 1D scramble array rolling window evicts oldest entry after 5 scrambles", () -> {
            EmergencyHelicopter h = new EmergencyHelicopter("4X-SCR", "EMS", 3.0, 500, 15);
            assertThrows(IllegalArgumentException.class, () -> h.recordScrambleTime(0));
            h.recordScrambleTime(20);
            h.recordScrambleTime(2);
            h.recordScrambleTime(4);
            h.recordScrambleTime(6);
            h.recordScrambleTime(8);
            h.recordScrambleTime(5);
            assertEquals(5.0, h.calculateAverageScrambleTime(), 0.001);
        });

        runTest("UT-23: 2D staging grid assigns, releases, counts, and blocks overflow", () -> {
            LandingPad pad = new LandingPad("PAD-A", 6.0, true, 2, 2);
            assertEquals(4, pad.countAvailableBays());
            assertTrue(pad.assignGroundUnitToBay("amb-1"));
            assertTrue(pad.assignGroundUnitToBay("amb-2"));
            assertTrue(pad.assignGroundUnitToBay("fire-1"));
            assertTrue(pad.assignGroundUnitToBay("fire-2"));
            assertEquals(0, pad.countAvailableBays());
            assertFalse(pad.assignGroundUnitToBay("amb-3"));

            assertTrue(pad.releaseGroundUnit("AMB-2"));
            assertFalse(pad.releaseGroundUnit("AMB-2"));
            assertEquals(1, pad.countAvailableBays());
            assertThrows(IllegalArgumentException.class, () -> pad.assignGroundUnitToBay(" "));
        });

        // --- GROUP 5: POLYMORPHISM & INTERFACES ---
        System.out.println("\n--- [GROUP 5] Polymorphism & EmergencyDeployable Interface ---");

        runTest("UT-24: Polymorphic hazard pay calculation across Responder array", () -> {
            Responder[] crew = new Responder[]{
                    new FlightParamedic("R-1", "Maya", 2, true, "Critical-Care", 4),
                    new FireRescueSpecialist("R-2", "Omer", 2, true, true, 3),
                    new FireRescueSpecialist("R-3", "Dan", 2, true, false, 3)
            };
            double total = 0;
            for (Responder r : crew) {
                total += r.calculateHazardPay(60);
            }
            assertEquals(396.0, total, 0.001);
            assertThrows(IllegalArgumentException.class, () -> crew[0].calculateHazardPay(0));
        });

        runTest("UT-25: EmergencyDeployable polymorphic array checks mixed crew & aircraft", () -> {
            EmergencyDeployable[] assets = new EmergencyDeployable[]{
                    new FlightParamedic("R-1", "Maya", 4, true, "EMT", 1),
                    new FlightParamedic("R-2", "Noa", 4, false, "EMT", 1),
                    new EmergencyHelicopter("4X-OK1", "EMS", 3.0, 150.0, 5),
                    new EmergencyHelicopter("4X-MNT", "EMS", 3.0, 500.0, 0)
            };
            assertTrue(assets[0].isReadyForDispatch());
            assertFalse(assets[1].isReadyForDispatch());
            assertTrue(assets[2].isReadyForDispatch());
            assertFalse(assets[3].isReadyForDispatch());
        });

        // --- GROUP 6: ALL 4 CUSTOM DATA STRUCTURE ADTs ---
        System.out.println("\n--- [GROUP 6] All 4 Custom Data Structure ADTs ---");

        runTest("UT-26: LandingQueueADT FIFO enqueue, peek, dequeue & null guard", () -> {
            LandingQueueADT q = new AirspaceLandingQueue();
            assertTrue(q.isEmpty());
            assertThrows(IllegalArgumentException.class, () -> q.enqueue(null));

            q.enqueue(new EmergencyHelicopter("4X-001", "EMS", 2.5, 400, 10));
            q.enqueue(new EmergencyHelicopter("4X-002", "EMS", 2.5, 400, 10));
            q.enqueue(new EmergencyHelicopter("4X-003", "EMS", 2.5, 400, 10));

            assertEquals(3, q.getSize());
            assertEquals("4X-001", q.peek().getTailNumber());
            assertEquals("4X-001", q.dequeue().getTailNumber());
            assertEquals("4X-002", q.dequeue().getTailNumber());
            assertEquals("4X-003", q.dequeue().getTailNumber());
            assertTrue(q.isEmpty());
            assertThrows(NoSuchElementException.class, q::dequeue);
        });

        runTest("UT-27: LogStackADT LIFO push, peek, pop & blank guard", () -> {
            LogStackADT stack = new RadioLogStack();
            assertTrue(stack.isEmpty());
            assertThrows(IllegalArgumentException.class, () -> stack.push(null));
            assertThrows(IllegalArgumentException.class, () -> stack.push("   "));

            stack.push("FIRST");
            stack.push("SECOND");
            assertEquals(2, stack.getSize());
            assertEquals("SECOND", stack.peek());
            assertEquals("SECOND", stack.pop());
            assertEquals("FIRST", stack.pop());
            assertTrue(stack.isEmpty());
            assertThrows(NoSuchElementException.class, stack::peek);
        });

        runTest("UT-28: FleetListADT add, search, and remove head/middle/tail/missing", () -> {
            FleetListADT list = new TarmacFleetLinkedList();
            assertThrows(IllegalArgumentException.class, () -> list.add(null));
            assertThrows(NoSuchElementException.class, () -> list.removeByTailNumber("4X-AAA"));

            list.add(new EmergencyHelicopter("4X-AAA", "EMS", 2.5, 400, 10));
            list.add(new EmergencyHelicopter("4X-BBB", "EMS", 2.5, 400, 10));
            list.add(new EmergencyHelicopter("4X-CCC", "EMS", 2.5, 400, 10));

            assertTrue(list.removeByTailNumber("4X-ZZZ") == null);
            assertEquals("4X-BBB", list.removeByTailNumber("4X-BBB").getTailNumber());
            assertEquals("4X-AAA", list.removeByTailNumber("4X-AAA").getTailNumber());
            assertEquals("4X-CCC", list.removeByTailNumber("4X-CCC").getTailNumber());
            assertTrue(list.isEmpty());
        });

        runTest("UT-29: ResponderTreeADT insert, left/right search, duplicate & empty guards", () -> {
            ResponderTreeADT bst = new ResponderBST();
            assertTrue(bst.isEmpty());
            assertThrows(NoSuchElementException.class, () -> bst.search("R-101"));
            assertThrows(IllegalArgumentException.class, () -> bst.insert(null));

            bst.insert(new FlightParamedic("R-105", "Root", 0, true, "EMT", 0));
            bst.insert(new FlightParamedic("R-102", "Left", 0, true, "EMT", 0));
            bst.insert(new FlightParamedic("R-108", "Right", 0, true, "EMT", 0));
            bst.insert(new FlightParamedic("R-101", "LeftLeft", 0, true, "EMT", 0));

            assertEquals("LeftLeft", bst.search("r-101").getFullName());
            assertEquals("Right", bst.search("R-108").getFullName());
            assertTrue(bst.search("R-999") == null);
            assertThrows(IllegalArgumentException.class, () -> bst.search(" "));
            assertThrows(ResponderUnavailableException.class, () ->
                    bst.insert(new FlightParamedic("R-102", "Clone", 0, true, "EMT", 0)));
        });

        // --- GROUP 7: MANAGER & ATOMIC INTEGRITY ---
        System.out.println("\n--- [GROUP 7] HeliportOperationsManager & Atomic Integrity ---");

        runTest("UT-30: Combined landing clearance succeeds and updates all 4 structures", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            int logsBefore = mgr.getRadioLogStack().getSize();

            EmergencyMission mission = mgr.clearNextChopperToLand("PAD-NORTH", "R-101", "FOREST-FIRE");
            assertEquals("4X-FIR", mission.getHelicopter().getTailNumber());
            assertTrue(mgr.findPadById("PAD-NORTH").isOccupied());
            assertTrue(mgr.getLandingQueue().isEmpty());
            assertTrue(mgr.getTarmacFleet().searchByTailNumber("4X-FIR") != null);
            assertEquals(logsBefore + 1, mgr.getRadioLogStack().getSize());
        });

        runTest("UT-31: Overweight landing rejected atomically without mutating queue or pad", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            assertThrows(PadUnsafeOrOverweightException.class, () ->
                    mgr.clearNextChopperToLand("PAD-ROOF", "R-101", "ROOF-RESCUE"));

            assertEquals("4X-FIR", mgr.getLandingQueue().peek().getTailNumber());
            assertTrue(mgr.getTarmacFleet().searchByTailNumber("4X-FIR") == null);
            assertFalse(mgr.findPadById("PAD-ROOF").isOccupied());
        });

        runTest("UT-32: Occupied pad rejects second landing atomically", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            mgr.clearNextChopperToLand("PAD-NORTH", "R-101", "FIRST");
            mgr.registerInboundHelicopter(new EmergencyHelicopter("4X-NEW", "EMS", 2.5, 400, 10));

            assertThrows(PadUnsafeOrOverweightException.class, () ->
                    mgr.clearNextChopperToLand("PAD-NORTH", "R-102", "SECOND"));
            assertEquals("4X-NEW", mgr.getLandingQueue().peek().getTailNumber());
            assertEquals("4X-FIR", mgr.findPadById("PAD-NORTH").getCurrentHelicopterTail());
        });

        runTest("UT-33: Disarmed fire system rejects landing atomically", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            mgr.findPadById("PAD-NORTH").setFireSuppressionArmed(false);

            assertThrows(PadUnsafeOrOverweightException.class, () ->
                    mgr.clearNextChopperToLand("PAD-NORTH", "R-101", "FIRE"));
            assertEquals(1, mgr.getLandingQueue().getSize());
        });

        runTest("UT-34: Off-duty or fatigued responder rejects landing atomically", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            mgr.getResponderDirectory().search("R-101").setOnDuty(false);

            assertThrows(ResponderUnavailableException.class, () ->
                    mgr.clearNextChopperToLand("PAD-NORTH", "R-101", "FIRE"));
            assertFalse(mgr.findPadById("PAD-NORTH").isOccupied());
            assertEquals(1, mgr.getLandingQueue().getSize());
        });

        runTest("UT-35: Duplicate tail registration rejected across both tarmac and queue", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            assertThrows(HelicopterNotReadyException.class, () ->
                    mgr.registerInboundHelicopter(new EmergencyHelicopter("4X-MDA", "EMS", 2.8, 400, 10)));
            assertThrows(HelicopterNotReadyException.class, () ->
                    mgr.registerInboundHelicopter(new EmergencyHelicopter("4X-FIR", "FIRE", 5.8, 800, 20)));
        });

        runTest("UT-36: Launch rejects aircraft not on tarmac or below readiness requirements", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            assertThrows(HelicopterNotReadyException.class, () ->
                    mgr.launchHelicopterFromTarmac("4X-FIR", 60, 100, 4));

            mgr.getTarmacFleet().searchByTailNumber("4X-MDA").completeFlightLeg(350.0, 1);
            assertThrows(HelicopterNotReadyException.class, () ->
                    mgr.launchHelicopterFromTarmac("4X-MDA", 60, 50, 4));
        });

        // --- GROUP 8: EXACT BOUNDARY THRESHOLDS ---
        System.out.println("\n--- [GROUP 8] Exact Boundary Thresholds ---");

        runTest("UT-37: Boundary - Weight exactly equal to pad limit (3.5t == 3.5t) succeeds", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            mgr.getLandingQueue().dequeue();
            mgr.registerInboundHelicopter(new EmergencyHelicopter("4X-EXA", "EMS", 3.5, 400, 10));

            EmergencyMission m = mgr.clearNextChopperToLand("PAD-ROOF", "R-102", "BOUNDARY-TEST");
            assertEquals("4X-EXA", m.getHelicopter().getTailNumber());
            assertTrue(mgr.findPadById("PAD-ROOF").isOccupied());
        });

        runTest("UT-38: Boundary - Weight 0.01t above pad limit (3.51t > 3.5t) fails", () -> {
            HeliportOperationsManager mgr = new HeliportOperationsManager();
            mgr.getLandingQueue().dequeue();
            mgr.registerInboundHelicopter(new EmergencyHelicopter("4X-OVR", "EMS", 3.51, 400, 10));

            assertThrows(PadUnsafeOrOverweightException.class, () ->
                    mgr.clearNextChopperToLand("PAD-ROOF", "R-102", "BOUNDARY-FAIL"));
        });

        runTest("UT-39: Boundary - Fuel exactly 150.0L is ready; 149.9L is not ready", () -> {
            EmergencyHelicopter atMin = new EmergencyHelicopter("4X-150", "EMS", 2.5, 150.0, 1);
            EmergencyHelicopter belowMin = new EmergencyHelicopter("4X-149", "EMS", 2.5, 149.9, 1);
            assertTrue(atMin.isReadyForDispatch());
            assertFalse(belowMin.isReadyForDispatch());
        });

        runTest("UT-40: Boundary - Shift hours at 11h is ready; at 12h is unavailable", () -> {
            Responder r11 = new FlightParamedic("R-11", "Eleven", 11, true, "EMT", 0);
            Responder r12 = new FlightParamedic("R-12", "Twelve", 12, true, "EMT", 0);
            assertTrue(r11.isReadyForDispatch());
            assertFalse(r12.isReadyForDispatch());
        });

        System.out.println("\n=================================================================");
        System.out.println("   FINAL SCOREBOARD: " + passedTests + " / " + totalTests + " PASSED" +
                (failedTests > 0 ? " (" + failedTests + " FAILED)" : " [100% ALL GREEN]"));
        System.out.println("=================================================================");
    }

    // ==================== TEST ASSERTION HELPERS ====================
    private static void runTest(String testName, ThrowingRunnable testBody) {
        totalTests++;
        try {
            testBody.run();
            passedTests++;
            System.out.println("  [PASS] " + testName);
        } catch (AssertionError | Exception e) {
            failedTests++;
            System.out.println("  [FAIL] " + testName + " -> " + e.getMessage());
        }
    }

    private static void assertTrue(boolean condition) {
        if (!condition) throw new AssertionError("Expected true, but got false.");
    }

    private static void assertFalse(boolean condition) {
        if (condition) throw new AssertionError("Expected false, but got true.");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null && actual == null) return;
        if (expected != null && expected.equals(actual)) return;
        throw new AssertionError("Expected <" + expected + "> but got <" + actual + ">");
    }

    private static void assertEquals(double expected, double actual, double delta) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError("Expected <" + expected + "> +/- " + delta + " but got <" + actual + ">");
        }
    }

    private static <T extends Throwable> void assertThrows(Class<T> expectedType, ThrowingRunnable action) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                return;
            }
            throw new AssertionError("Expected exception " + expectedType.getSimpleName() +
                    " but caught " + actual.getClass().getSimpleName() + ": " + actual.getMessage());
        }
        throw new AssertionError("Expected exception " + expectedType.getSimpleName() + " to be thrown, but nothing was thrown.");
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