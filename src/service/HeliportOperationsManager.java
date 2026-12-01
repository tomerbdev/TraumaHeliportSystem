package service;

import exceptions.PadUnsafeOrOverweightException;
import model.EmergencyHelicopter;
import model.EmergencyMission;
import model.FireRescueSpecialist;
import model.FlightParamedic;
import model.HeavyFireChopper;
import model.LandingPad;
import model.Responder;
import structures.AirspaceLandingQueue;
import structures.RadioLogStack;
import structures.ResponderBST;
import structures.TarmacFleetLinkedList;

public class HeliportOperationsManager {

    //fields
    private AirspaceLandingQueue landingQueue;
    private RadioLogStack radioLogStack;
    private TarmacFleetLinkedList tarmacFleet;
    private ResponderBST responderDirectory;
    private LandingPad[] landingPads;
    private Responder[] activeShiftRoster; // Polymorphic array holding Paramedics & Fire Specialists
    private EmergencyMission[] activeMissions;
    private int missionCount;

    //Ctor
    public HeliportOperationsManager() {
        this.landingQueue = new AirspaceLandingQueue();
        this.radioLogStack = new RadioLogStack();
        this.tarmacFleet = new TarmacFleetLinkedList();
        this.responderDirectory = new ResponderBST();
        this.landingPads = new LandingPad[2];
        this.activeShiftRoster = new Responder[4];
        this.activeMissions = new EmergencyMission[10];
        this.missionCount = 0;
        seedInitialFacilityData();
    }

    //Pre-populates realistic facility data so every feature can be tested immediately
    private void seedInitialFacilityData() {
        //Initialize 2 Landing Pads with 2D ground staging grids
        landingPads[0] = new LandingPad("PAD-NORTH", 6.5, true, 2, 2);
        landingPads[0].assignGroundUnitToBay("AMB-101");
        landingPads[0].assignGroundUnitToBay("FIRE-04");

        landingPads[1] = new LandingPad("PAD-ROOF", 3.5, true, 2, 2);
        landingPads[1].assignGroundUnitToBay("AMB-202");

        //Initialize Polymorphic Responder Roster (Paramedics + Fire-Rescue Specialists)
        FlightParamedic p1 = new FlightParamedic("R-102", "Maya Levi", 4, true, "Critical-Care", 14);
        FireRescueSpecialist f1 = new FireRescueSpecialist("R-101", "Omer Ben-David", 6, true, true, 5);
        FlightParamedic p2 = new FlightParamedic("R-104", "Noa Shapira", 2, true, "EMT-P", 8);
        FireRescueSpecialist f2 = new FireRescueSpecialist("R-103", "Daniel Cohen", 11, true, false, 2);

        activeShiftRoster[0] = p1;
        activeShiftRoster[1] = f1;
        activeShiftRoster[2] = p2;
        activeShiftRoster[3] = f2;

        //Also insert into Responder BST for fast ID lookup and sorted roster reports
        for (Responder r : activeShiftRoster) responderDirectory.insert(r);

        //Initialize Helicopters on the Tarmac (Linked List) & Airspace Queue
        EmergencyHelicopter medevac1 = new EmergencyHelicopter("4X-MDA", "MDA-EMS", 2.8, 420.0, 18);
        medevac1.recordScrambleTime(4);
        medevac1.recordScrambleTime(3);

        HeavyFireChopper fireHawk = new HeavyFireChopper("4X-FIR", "FIRE-RESCUE", 5.8, 850.0, 25, 3000, 3000, true);
        fireHawk.recordScrambleTime(6);

        tarmacFleet.add(medevac1);
        landingQueue.enqueue(fireHawk);

        radioLogStack.push("SYSTEM INIT: Trauma Heliport operational. PAD-NORTH & PAD-ROOF online.");
    }

    //Getters
    public AirspaceLandingQueue getLandingQueue() {return landingQueue;}
    public RadioLogStack getRadioLogStack() { return radioLogStack;}
    public TarmacFleetLinkedList getTarmacFleet() {return tarmacFleet;}
    public ResponderBST getResponderDirectory() { return responderDirectory;}
    public LandingPad[] getLandingPads() {return landingPads;}
    public LandingPad findPadById(String padId) {
        if (padId == null) return null;
        for (LandingPad pad : landingPads)
            if (pad != null && pad.getPadId().equals(padId))return pad;
        return null;
    }

    //True Polymorphism demonstration across Responder subclasses
    public void calculateAndDisplayShiftHazardPay(int missionMinutes) {
        System.out.println("\n--- Polymorphic Shift Hazard Pay Report (" +
                missionMinutes + " min mission) ---");
        double totalPayout = 0.0;
        for (Responder responder : activeShiftRoster) {
            if (responder != null) {
                // Calls overridden calculateHazardPay() dynamically based on actual runtime class
                double pay = responder.calculateHazardPay(missionMinutes);
                totalPayout += pay;
                System.out.println("  " + responder.getFullName() + " [" + responder.getResponderId() +
                        "] -> Hazard Pay: $" + String.format("%.2f", pay));
            }
        }
        System.out.println("  Total Crew Hazard Payout: $" +
                String.format("%.2f", totalPayout));
    }

    /*Combined Use Case (3 entities: Helicopter + Responder + LandingPad,
    uses Queue + LinkedList + Stack, validates safety conditions, preserves state on failure)*/
    public EmergencyMission clearNextChopperToLand(String padId, String leadResponderId, String incidentType)
            throws PadUnsafeOrOverweightException {

        //Peek at next helicopter in Queue WITHOUT removing it yet (preserves state if validation fails)
        EmergencyHelicopter nextChopper = landingQueue.peek();

        //Look up LandingPad and Lead Responder (via BST)
        LandingPad targetPad = findPadById(padId);
        if (targetPad == null) {
            throw new PadUnsafeOrOverweightException("Landing failed: Pad ID '" +
                    padId + "' does not exist.");
        }

        Responder leadResponder = responderDirectory.search(leadResponderId);
        if (leadResponder == null) {
            throw new PadUnsafeOrOverweightException("Landing failed: Responder ID '" +
                    leadResponderId + "' not found.");
        }

        //Validate all safety, structural, and crew conditions BEFORE mutating any state
        if (targetPad.isOccupied()) {
            throw new PadUnsafeOrOverweightException(
                    "Landing rejected: " + targetPad.getPadId() + " is currently occupied by " +
                            targetPad.getCurrentHelicopterTail() + "."
            );
        }

        if (!targetPad.isFireSuppressionArmed()) {
            throw new PadUnsafeOrOverweightException(
                    "Landing rejected: Fire suppression system on " +
                            targetPad.getPadId() + " is OFFLINE."
            );
        }

        if (nextChopper.getWeightTons() > targetPad.getMaxWeightLimitTons()) {
            throw new PadUnsafeOrOverweightException(
                    "Landing rejected: " + nextChopper.getTailNumber() + " (" + nextChopper.getWeightTons() +
                            "t) exceeds " + targetPad.getPadId() + " max weight limit (" + targetPad.getMaxWeightLimitTons() + "t)."
            );
        }

        if (!leadResponder.isReadyForDispatch()) {
            throw new PadUnsafeOrOverweightException(
                    "Landing rejected: Lead responder " + leadResponder.getFullName() +
                            " is off-duty or over 12h shift limit."
            );
        }

        //All conditions passed! Commit state changes atomically across all structures & entities
        EmergencyHelicopter clearedChopper = landingQueue.dequeue();
        targetPad.landHelicopter(clearedChopper.getTailNumber());
        tarmacFleet.add(clearedChopper);

        String missionId = "MSN-" + (100 + missionCount + 1);
        EmergencyMission mission = new EmergencyMission(missionId, incidentType, clearedChopper, leadResponder, targetPad);
        if (missionCount < activeMissions.length) {
            activeMissions[missionCount] = mission;
            missionCount++;
        }

        radioLogStack.push("CLEARED TO LAND: " + clearedChopper.getTailNumber() +
                " on " + targetPad.getPadId() + " | Lead: " + leadResponder.getFullName() +
                " | Incident: " + incidentType);

        return mission;
    }

    //Multi-object dispatch operation: launches a helicopter from the tarmac & clears its pad
    public void launchHelicopterFromTarmac(String tailNumber, int durationMinutes, double fuelUsed, int scrambleMinutes)
            throws PadUnsafeOrOverweightException {

        EmergencyHelicopter chopper = tarmacFleet.searchByTailNumber(tailNumber);
        if (chopper == null) {
            throw new PadUnsafeOrOverweightException("Launch rejected: Helicopter " +
                    tailNumber + " is not on the tarmac.");
        }

        if (!chopper.isReadyForDispatch()) {
            throw new PadUnsafeOrOverweightException(
                    "Launch rejected: Helicopter " + tailNumber +
                            " failed pre-flight readiness (check fuel/maintenance/equipment)."
            );
        }

        //Clear any pad currently holding this helicopter
        for (LandingPad pad : landingPads) {
            if (pad != null && pad.isOccupied() && pad.getCurrentHelicopterTail().equals(tailNumber))
                pad.clearPad();
        }

        //Close any active mission tied to this helicopter
        for (int i = 0; i < missionCount; i++) {
            if (activeMissions[i] != null && activeMissions[i].isActive()
                    && activeMissions[i].getHelicopter().getTailNumber().equals(tailNumber)) {
                activeMissions[i].closeMission(durationMinutes, fuelUsed, scrambleMinutes);
            }
        }

        tarmacFleet.removeByTailNumber(tailNumber);
        radioLogStack.push("DEPARTED: " + tailNumber +
                " launched from tarmac (" + durationMinutes + "m sortie).");
    }

    public void printAllPadsAndGrids() {
        for (LandingPad pad : landingPads) {
            if (pad != null) {
                System.out.println("  " + pad);
                System.out.print(pad.formatStagingGrid());
            }
        }
    }
}