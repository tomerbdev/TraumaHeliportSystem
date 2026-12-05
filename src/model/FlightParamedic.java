package model;

public class FlightParamedic extends Responder {

    private String traumaCertificationLevel;
    private int patientsTreatedCount;

    public FlightParamedic(String responderId, String fullName,
                           int activeShiftHours, boolean onDuty,
                           String traumaCertificationLevel, int patientsTreatedCount) {
        super(responderId, fullName, activeShiftHours, onDuty);
        setTraumaCertificationLevel(traumaCertificationLevel);
        setPatientsTreatedCount(patientsTreatedCount);
    }

    public String getTraumaCertificationLevel() { return traumaCertificationLevel; }
    public void setTraumaCertificationLevel(String traumaCertificationLevel) {
        if (traumaCertificationLevel == null || traumaCertificationLevel.trim().isEmpty()) {
            throw new IllegalArgumentException("Trauma certification level cannot be empty.");
        }
        this.traumaCertificationLevel = traumaCertificationLevel.trim();
    }

    public int getPatientsTreatedCount() { return patientsTreatedCount; }
    public void setPatientsTreatedCount(int patientsTreatedCount) {
        if (patientsTreatedCount < 0) {
            throw new IllegalArgumentException("Patients treated count cannot be negative.");
        }
        this.patientsTreatedCount = patientsTreatedCount;
    }

    public void recordPatientTreatment(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Patient treatment increment must be greater than 0.");
        }
        patientsTreatedCount += count;
    }

    public boolean canHandleCriticalTrauma() {
        return traumaCertificationLevel.equals("Critical-Care") && isReadyForDispatch();
    }

    @Override
    public double calculateHazardPay(int missionMinutes) {
        if (missionMinutes <= 0) {
            throw new IllegalArgumentException("Mission minutes must be greater than 0.");
        }
        return (missionMinutes * 1.5) + (patientsTreatedCount * 10.0);
    }

    @Override
    public String toString() {
        return super.toString() + " | Role: Flight Paramedic (" +
                traumaCertificationLevel + ")" +
                " | Patients Treated: " + patientsTreatedCount;
    }
}