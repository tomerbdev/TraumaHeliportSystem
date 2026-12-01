package model;

public class EmergencyMission {

    //fields
    private String missionId;
    private String incidentType; // e.g., "MEDEVAC", "HIGH-RISE-FIRE"
    private EmergencyHelicopter helicopter;
    private Responder leadResponder;
    private LandingPad assignedPad;
    private boolean active;

    //Ctor (assuming valid input)
    public EmergencyMission(String missionId, String incidentType, EmergencyHelicopter helicopter,
                            Responder leadResponder, LandingPad assignedPad) {
        this.missionId = missionId;
        this.incidentType = incidentType;
        this.helicopter = helicopter;
        this.leadResponder = leadResponder;
        this.assignedPad = assignedPad;
        this.active = true;
    }

    //Getters and Setters (assuming valid input)
    public String getMissionId() {return missionId;}
    public String getIncidentType() {return incidentType;}
    public EmergencyHelicopter getHelicopter() {return helicopter;}
    public Responder getLeadResponder() {return leadResponder;}
    public LandingPad getAssignedPad() {return assignedPad;}
    public boolean isActive() {return active;}

    // Multi-object domain methods
    public void closeMission(int durationMinutes, double fuelConsumed, int scrambleMinutes) {
        if (!this.active) return;
        int flightHours = Math.max(1, durationMinutes / 60);
        this.helicopter.completeFlightLeg(fuelConsumed, flightHours);
        this.helicopter.recordScrambleTime(scrambleMinutes);
        this.leadResponder.logShiftHours(flightHours);
        this.assignedPad.clearPad();
        this.active = false;
    }

    @Override
    public String toString() {
        return "Mission [" + missionId + "] (" + incidentType + ")" +
                " | Chopper: " + helicopter.getTailNumber() +
                " | Lead: " + leadResponder.getFullName() +
                " | Pad: " + assignedPad.getPadId() +
                " | Active: " + active;
    }
}