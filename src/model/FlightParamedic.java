package model;

public class FlightParamedic extends Responder {

    //fields
    private String traumaCertificationLevel;
    private int patientsTreatedCount;

    //Ctor (assuming valid input)
    public FlightParamedic(String responderId, String fullName,
                           int activeShiftHours, boolean onDuty,
                           String traumaCertificationLevel, int patientsTreatedCount){
        super(responderId, fullName, activeShiftHours, onDuty);
        this.traumaCertificationLevel = traumaCertificationLevel;
        this.patientsTreatedCount = patientsTreatedCount;
    }

    //Getters and Setters (assuming valid input)
    public String getTraumaCertificationLevel(){return traumaCertificationLevel;}
    public void setTraumaCertificationLevel(String traumaCertificationLevel){this.traumaCertificationLevel = traumaCertificationLevel;}
    public int getPatientsTreatedCount(){return patientsTreatedCount;}
    public void setPatientsTreatedCount(int patientsTreatedCount){this.patientsTreatedCount=patientsTreatedCount;}

    //Domain methods
    public void recordPaitentTreatment(int count){
        if(count>0) patientsTreatedCount += count;
    }

    public boolean canHandleCriticalTrauma(){
        return traumaCertificationLevel.equalsIgnoreCase("Critical-Care")
                && isReadyForDispatch();
    }

    //Flight paramedics get x1.5 per minute and x10 per patient
    @Override
    public double calculateHazardPay(int missionMinutes){
        return (missionMinutes * 1.5) + (patientsTreatedCount * 10.0);
    }

    @Override
    public String toString(){
      return super.toString() + " | Role: Flight Paramedic (" +
      traumaCertificationLevel + ")" +
      " | Patients Treated: " + patientsTreatedCount;
    }

}
