package model;

public abstract class Responder implements EmergencyDeployable {

    //fields
    private String responderId;
    private String fullName;
    private int activeShiftHours;
    private boolean onDuty;

    //Ctor (assuming valid input)
    public Responder(String responderId, String fullName,
                     int activeShiftHours, boolean onDuty){
        this.responderId = responderId;
        this.fullName = fullName;
        this.activeShiftHours = activeShiftHours;
        this.onDuty = onDuty;
    }

    //Getters and Setters (assuming valid input)
    public String getResponderId(){return responderId;}
    public void setResponderId(String responderId){this.responderId = responderId;}
    public String getFullName(){return fullName;}
    public void setFullName(String fullName){this.fullName = fullName;}
    public int getActiveShiftHours(){return activeShiftHours;}
    public void setActiveShiftHours(int activeShiftHours){this.activeShiftHours = activeShiftHours;}
    public boolean isOnDuty(){return onDuty;}
    public void setOnDuty(boolean onDuty){this.onDuty = onDuty;}

    //Domain methods
    public void logShiftHours(int hours){
        if(hours>0)activeShiftHours+=hours;
    }
    public void startNewShift(){
        activeShiftHours = 0;
        onDuty = true;
    }

    @Override
    public boolean isReadyForDispatch(){return onDuty && activeShiftHours < 12;}

    @Override
    public String getCallSignOrId(){return responderId;}

    //abstract method for polymorphism across responder roles
    public abstract double calculateHazardPay(int missionMinutes);

    @Override
    public String toString(){
        return "Responder [" + responderId + "] " +
                fullName + " | On Duty: " + onDuty +
                " | Shift Hours: " + activeShiftHours + "/12";
    }

}
