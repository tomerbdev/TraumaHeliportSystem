package service;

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
import structures.AirspaceLandingQueue;
import structures.FleetListADT;
import structures.LandingQueueADT;
import structures.LogStackADT;
import structures.RadioLogStack;
import structures.ResponderBST;
import structures.ResponderTreeADT;
import structures.TarmacFleetLinkedList;

public class HeliportOperationsManager {

    private LandingQueueADT landingQueue;
    private LogStackADT radioLogStack;
    private FleetListADT tarmacFleet;
    private ResponderTreeADT responderDirectory;
    private LandingPad[] landingPads;
    private Responder[] activeShiftRoster;
    private EmergencyMission[] activeMissions;
    private int missionCount;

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

    private void seedInitialFacilityData() {
        try {
            landingPads[0] = new LandingPad("PAD-NORTH", 6.5, true, 2, 2);
            landingPads[0].assignGroundUnitToBay("AMB-101");
            landingPads[0].assignGroundUnitToBay("FIRE-04");

            landingPads[1] = new LandingPad("PAD-ROOF", 3.5, true, 2, 2);
            landingPads[1].assignGroundUnitToBay("AMB-202");

            FlightParamedic p1 = new FlightParamedic("R-102", "Maya Levi", 4, true, "Critical-Care", 14);
            FireRescueSpecialist f1 = new FireRescueSpecialist("R-101", "Omer Ben-David", 6, true, true, 5);
            FlightParamedic p2 = new FlightParamedic("R-104", "Noa Shapira", 2, true, "EMT-P", 8);
            FireRescueSpecialist f2 = new FireRescueSpecialist("R-103", "Daniel Cohen", 11, true, false, 2);

            activeShiftRoster[0] = p1;
            activeShiftRoster[1] = f1;
            activeShiftRoster[2] = p2;
            activeShiftRoster[3] = f2;

            for (Responder r : activeShiftRoster) {
                responderDirectory.insert(r);
            }

            EmergencyHelicopter medevac1 = new EmergencyHelicopter("4X-MDA", "MDA-EMS", 2.8, 420.0, 18);
            medevac1.recordScrambleTime(4);
            medevac1.recordScrambleTime(3);

            HeavyFireChopper fireHawk = new HeavyFireChopper("4X-FIR", "FIRE-RESCUE", 5.8, 850.0, 25, 3000, 3000, true);
            fireHawk.recordScrambleTime(6);

            tarmacFleet.add(medevac1);
            landingQueue.enqueue(fireHawk);

            radioLogStack.push("SYSTEM INIT: Trauma Heliport operational. PAD-NORTH & PAD-ROOF online.");
        } catch (ResponderUnavailableException e) {
            System.out.println("Seed warning: " + e.getMessage());
        }
    }

    public LandingQueueADT getLandingQueue() { return landingQueue; }
    public LogStackADT getRadioLogStack() { return radioLogStack; }
    public FleetListADT getTarmacFleet() { return tarmacFleet; }
    public ResponderTreeADT getResponderDirectory() { return responderDirectory; }
    public LandingPad[] getLandingPads() { return landingPads.clone(); }

    public LandingPad findPadById(String padId) {
        if (padId == null) return null;
        String cleanId = padId.trim().toUpperCase();
        for (LandingPad pad : landingPads) {
            if (pad != null && pad.getPadId().equals(cleanId)) return pad;
        }
        return null;
    }

    public void registerInboundHelicopter(EmergencyHelicopter chopper) throws HelicopterNotReadyException {
        if (chopper == null) {
            throw new IllegalArgumentException("Helicopter cannot be null.");
        }
        String tail = chopper.getTailNumber();
        if (landingQueue.containsTailNumber(tail) || tarmacFleet.searchByTailNumber(tail) != null) {
            throw new HelicopterNotReadyException(
                    "Duplicate Tail Number rejected: " + tail + " is already active in airspace or on the tarmac."
            );
        }
        landingQueue.enqueue(chopper);
        radioLogStack.push("INBOUND: " + tail + " (" + chopper.getWeightTons() + "t) entered airspace holding queue.");
    }

    public void calculateAndDisplayShiftHazardPay(int missionMinutes) {
        System.out.println("\n--- Polymorphic Shift Hazard Pay Report (" + missionMinutes + " min mission) ---");
        double totalPayout = 0.0;
        for (Responder responder : activeShiftRoster) {
            if (responder != null) {
                double pay = responder.calculateHazardPay(missionMinutes);
                totalPayout += pay;
                System.out.println("  " + responder.getFullName() + " [" + responder.getResponderId() +
                        "] -> Hazard Pay: $" + String.format("%.2f", pay));
            }
        }
        System.out.println("  Total Crew Hazard Payout: $" + String.format("%.2f", totalPayout));
    }

    public void runInterfaceReadinessAudit() {
        System.out.println("\n--- EmergencyDeployable Interface Fleet & Crew Audit ---");
        EmergencyDeployable[] assets = new EmergencyDeployable[activeShiftRoster.length + 1];
        for (int i = 0; i < activeShiftRoster.length; i++) {
            assets[i] = activeShiftRoster[i];
        }
        assets[activeShiftRoster.length] = tarmacFleet.searchByTailNumber("4X-MDA");

        for (EmergencyDeployable asset : assets) {
            if (asset != null) {
                System.out.println("  [" + (asset.isReadyForDispatch() ? "READY" : "NOT READY") + "] " +
                        asset.getOperationalStatusSummary());
            }
        }
    }

    public EmergencyMission clearNextChopperToLand(String padId, String leadResponderId, String incidentType)
            throws PadUnsafeOrOverweightException, ResponderUnavailableException {

        EmergencyHelicopter nextChopper = landingQueue.peek();

        LandingPad targetPad = findPadById(padId);
        if (targetPad == null) {
            throw new PadUnsafeOrOverweightException("Landing rejected: Pad ID '" + padId + "' does not exist.");
        }

        Responder leadResponder = responderDirectory.search(leadResponderId);
        if (leadResponder == null) {
            throw new ResponderUnavailableException();
        }

        if (targetPad.isOccupied() || !targetPad.isFireSuppressionArmed()) {
            throw new PadUnsafeOrOverweightException();
        }

        if (nextChopper.getWeightTons() > targetPad.getMaxWeightLimitTons()) {
            throw new PadUnsafeOrOverweightException("Landing rejected: " + nextChopper.getTailNumber() +
                    " (" + nextChopper.getWeightTons() + "t) exceeds " + targetPad.getPadId() +
                    " max weight limit (" + targetPad.getMaxWeightLimitTons() + "t).");
        }

        leadResponder.performPreDispatchCheck();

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

    public void launchHelicopterFromTarmac(String tailNumber, int durationMinutes, double fuelUsed, int scrambleMinutes)
            throws HelicopterNotReadyException {

        String formattedTail = EmergencyHelicopter.formatAndValidateTailNumber(tailNumber);
        EmergencyHelicopter chopper = tarmacFleet.searchByTailNumber(formattedTail);
        if (chopper == null) {
            throw new HelicopterNotReadyException("Launch rejected: Helicopter " + formattedTail + " is not on the tarmac.");
        }

        chopper.performPreDispatchCheck();

        for (LandingPad pad : landingPads) {
            if (pad != null && pad.isOccupied() && pad.getCurrentHelicopterTail().equals(formattedTail)) {
                pad.clearPad();
            }
        }

        boolean closedActiveMission = false;
        for (int i = 0; i < missionCount; i++) {
            if (activeMissions[i] != null && activeMissions[i].isActive()
                    && activeMissions[i].getHelicopter().getTailNumber().equals(formattedTail)) {
                activeMissions[i].closeMission(durationMinutes, fuelUsed, scrambleMinutes);
                closedActiveMission = true;
            }
        }

        if (!closedActiveMission) {
            int flightHours = Math.max(1, durationMinutes / 60);
            chopper.completeFlightLeg(fuelUsed, flightHours);
            chopper.recordScrambleTime(scrambleMinutes);
        }

        tarmacFleet.removeByTailNumber(formattedTail);
        radioLogStack.push("DEPARTED: " + formattedTail + " launched from tarmac (" + durationMinutes + "m sortie).");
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