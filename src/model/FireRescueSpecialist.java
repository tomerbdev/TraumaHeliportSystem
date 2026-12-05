package model;

public class FireRescueSpecialist extends Responder {

    private boolean hazmatCertified;
    private int foamCanistersAvailable;

    public FireRescueSpecialist(String responderId, String fullName,
                                int activeShiftHours, boolean onDuty,
                                boolean hazmatCertified, int foamCanistersAvailable) {
        super(responderId, fullName, activeShiftHours, onDuty);
        setHazmatCertified(hazmatCertified);
        setFoamCanistersAvailable(foamCanistersAvailable);
    }

    public boolean isHazmatCertified() { return hazmatCertified; }
    public void setHazmatCertified(boolean hazmatCertified) {
        this.hazmatCertified = hazmatCertified;
    }

    public int getFoamCanistersAvailable() { return foamCanistersAvailable; }
    public void setFoamCanistersAvailable(int foamCanistersAvailable) {
        if (foamCanistersAvailable < 0) {
            throw new IllegalArgumentException("Foam canisters available cannot be negative.");
        }
        this.foamCanistersAvailable = foamCanistersAvailable;
    }

    public void restockFoam(int canisters) {
        if (canisters <= 0) {
            throw new IllegalArgumentException("Restock canisters must be greater than 0.");
        }
        foamCanistersAvailable += canisters;
    }

    public boolean deployFoamCanister() {
        if (foamCanistersAvailable > 0) {
            foamCanistersAvailable--;
            return true;
        }
        return false;
    }

    @Override
    public double calculateHazardPay(int missionMinutes) {
        if (missionMinutes <= 0) {
            throw new IllegalArgumentException("Mission minutes must be greater than 0.");
        }
        return (missionMinutes * 1.8) + (hazmatCertified ? 50.0 : 0.0);
    }

    @Override
    public String toString() {
        return super.toString() +
                " | Role: Fire Rescue Specialist | Hazmat: " + hazmatCertified +
                " | Foam Canisters: " + foamCanistersAvailable;
    }
}