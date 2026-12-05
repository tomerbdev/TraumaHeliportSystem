package model;

import exceptions.ResponderUnavailableException;

public abstract class Responder implements EmergencyDeployable {

    private String responderId;
    private String fullName;
    private int activeShiftHours;
    private boolean onDuty;

    public Responder(String responderId, String fullName, int activeShiftHours, boolean onDuty) {
        setResponderId(responderId);
        setFullName(fullName);
        setActiveShiftHours(activeShiftHours);
        setOnDuty(onDuty);
    }

    public String getResponderId() { return responderId; }
    public void setResponderId(String responderId) {
        if (responderId == null || responderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Responder ID cannot be null or empty.");
        }
        this.responderId = responderId.trim().toUpperCase();
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Responder full name cannot be null or empty.");
        }
        this.fullName = fullName.trim();
    }

    public int getActiveShiftHours() { return activeShiftHours; }
    public void setActiveShiftHours(int activeShiftHours) {
        if (activeShiftHours < 0 || activeShiftHours > 24) {
            throw new IllegalArgumentException("Active shift hours must be between 0 and 24.");
        }
        this.activeShiftHours = activeShiftHours;
    }

    public boolean isOnDuty() { return onDuty; }
    public void setOnDuty(boolean onDuty) { this.onDuty = onDuty; }

    public void logShiftHours(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Logged shift hours must be greater than 0.");
        }
        if (activeShiftHours + hours > 24) {
            throw new IllegalArgumentException("Total shift hours cannot exceed 24 hours.");
        }
        activeShiftHours += hours;
    }

    public void startNewShift() {
        activeShiftHours = 0;
        onDuty = true;
    }

    @Override
    public boolean isReadyForDispatch() {
        return onDuty && activeShiftHours < 12;
    }

    @Override
    public String getCallSignOrId() { return responderId; }

    @Override
    public String getOperationalStatusSummary() {
        return responderId + " (" + fullName + ") | Duty: " + onDuty + " | Hours: " + activeShiftHours + "/12";
    }

    @Override
    public void performPreDispatchCheck() throws ResponderUnavailableException {
        if (!isReadyForDispatch()) {
            throw new ResponderUnavailableException();
        }
    }

    public abstract double calculateHazardPay(int missionMinutes);

    @Override
    public String toString() {
        return "Responder [" + responderId + "] " +
                fullName + " | On Duty: " + onDuty +
                " | Shift Hours: " + activeShiftHours + "/12";
    }
}