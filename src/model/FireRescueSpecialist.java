package model;

public class FireRescueSpecialist extends Responder {

    //fields
    private boolean hazmatCertified;
    private int foamCanistersAvailable;

    //Ctor (assuming valid input)
    public FireRescueSpecialist(String responderId, String fullName,
                                int activeShiftHours, boolean onDuty,
                                boolean hazmatCertified, int foamCanistersAvailable) {
        super(responderId, fullName, activeShiftHours, onDuty);
        this.hazmatCertified = hazmatCertified;
        this.foamCanistersAvailable = foamCanistersAvailable;
    }

    //Getters and Setters (assuming valid input)
    public boolean isHazmatCertified(){return hazmatCertified;}
    public void setHazmatCertified(boolean hazmatCertified){this.hazmatCertified = hazmatCertified;}
    public int getFoamCanistersAvailable(){return foamCanistersAvailable;}
    public void setFoamCanistersAvailable(int foamCanistersAvailable){this.foamCanistersAvailable = foamCanistersAvailable;}

    //Domain methods
    public void restockFoam(int canisters){
        if(canisters>0)foamCanistersAvailable += canisters;
    }

    /*public boolean deployFoamCanister(){
        if(foamCanistersAvailable > 0){
            foamCanistersAvailable--;
            return true;
        }
        return false;
    }*/

    public boolean deployFoamCanister() {
        return foamCanistersAvailable > 0 && foamCanistersAvailable-- > 0;
    }

    //FireRescueSpecialist gets x1.8 per minutes and +50 for hazmat certification
    @Override
    public double calculateHazardPay(int missionMinutes){
        //double hazmatBonus = hazmatCertified ? 50.0 : 0.0;
        return (missionMinutes * 1.8) + (hazmatCertified ? 50.0 : 0.0);
    }

    @Override
    public String toString(){
     return super.toString() +
             " | Role: Fire Rescue Specialist | Hazmat: " + hazmatCertified +
             " | Foam Canisters: " + foamCanistersAvailable;
    }
}
