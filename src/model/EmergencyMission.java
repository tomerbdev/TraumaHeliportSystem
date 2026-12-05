package model;

public class EmergencyMission {

    private String missionId;
    private String incidentType;
    private EmergencyHelicopter helicopter;
    private Responder leadResponder;
    private LandingPad assignedPad;
    private boolean active;

    public EmergencyMission(String missionId, String incidentType, EmergencyHelicopter helicopter,
                            Responder leadResponder, LandingPad assignedPad) {
        setMissionId(missionId);
        setIncidentType(incidentType);
        if (helicopter == null || leadResponder == null || assignedPad == null) {
            throw new IllegalArgumentException("Mission requires non-null helicopter, responder, and landing pad.");
        }
        this.helicopter = helicopter;
        this.leadResponder = leadResponder;
        this.assignedPad = assignedPad;
        this.active = true;
    }

    public String getMissionId() { return missionId; }
    public void setMissionId(String missionId) {
        if (missionId == null || missionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mission ID cannot be empty.");
        }
        this.missionId = missionId.trim().toUpperCase();
    }

    public String getIncidentType() { return incidentType; }
    public void setIncidentType(String incidentType) {
        if (incidentType == null || incidentType.trim().isEmpty()) {
            throw new IllegalArgumentException("Incident type cannot be empty.");
        }
        this.incidentType = incidentType.trim().toUpperCase();
    }

    public EmergencyHelicopter getHelicopter() { return helicopter; }
    public Responder getLeadResponder() { return leadResponder; }
    public LandingPad getAssignedPad() { return assignedPad; }
    public boolean isActive() { return active; }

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