package model;

public class HeavyFireChopper extends EmergencyHelicopter {

    //fields
    private int waterBucketCapacityLiters;
    private int currentWaterLiters;
    private boolean thermalCameraOperational;

    //Ctor (assuming valid input)
    public HeavyFireChopper(String tailNumber, String agencyName, double weightTons,
                            double fuelLiters, int hoursUntilMaintenance,
                            int waterBucketCapacityLiters, int currentWaterLiters,
                            boolean thermalCameraOperational) {
        super(tailNumber, agencyName, weightTons, fuelLiters, hoursUntilMaintenance);
        this.waterBucketCapacityLiters = waterBucketCapacityLiters;
        this.currentWaterLiters = currentWaterLiters;
        this.thermalCameraOperational = thermalCameraOperational;
    }

    //Getters and Setters (assuming valid input)
    public int getWaterBucketCapacityLiters() {return waterBucketCapacityLiters;}
    public void setWaterBucketCapacityLiters(int waterBucketCapacityLiters) {this.waterBucketCapacityLiters = waterBucketCapacityLiters;}
    public int getCurrentWaterLiters() {return currentWaterLiters;}
    public void setCurrentWaterLiters(int currentWaterLiters) {this.currentWaterLiters = currentWaterLiters;}
    public boolean isThermalCameraOperational() {return thermalCameraOperational;}
    public void setThermalCameraOperational(boolean thermalCameraOperational) {this.thermalCameraOperational = thermalCameraOperational;}

    //Domain methods
    public int dropWaterLoad() {
        int dropped = currentWaterLiters;
        currentWaterLiters = 0;
        return dropped;
    }

    public void refillWaterTank() {
        currentWaterLiters = waterBucketCapacityLiters;
    }

    @Override
    public boolean isReadyForDispatch() {
        return super.isReadyForDispatch() &&
                thermalCameraOperational &&
                currentWaterLiters > 0;
    }

    @Override
    public String toString() {
        return super.toString() +
                " | Type: Heavy Fire Chopper | Water: " + currentWaterLiters + "/" + waterBucketCapacityLiters + "L" +
                " | Thermal Cam: " + (thermalCameraOperational ? "OK" : "FAULT");
    }
}