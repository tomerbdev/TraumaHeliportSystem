package model;

import exceptions.HelicopterNotReadyException;

public class HeavyFireChopper extends EmergencyHelicopter {

    private int waterBucketCapacityLiters;
    private int currentWaterLiters;
    private boolean thermalCameraOperational;

    public HeavyFireChopper(String tailNumber, String agencyName, double weightTons,
                            double fuelLiters, int hoursUntilMaintenance,
                            int waterBucketCapacityLiters, int currentWaterLiters,
                            boolean thermalCameraOperational) {
        super(tailNumber, agencyName, weightTons, fuelLiters, hoursUntilMaintenance);
        setWaterBucketCapacityLiters(waterBucketCapacityLiters);
        setCurrentWaterLiters(currentWaterLiters);
        setThermalCameraOperational(thermalCameraOperational);
    }

    public int getWaterBucketCapacityLiters() { return waterBucketCapacityLiters; }
    public void setWaterBucketCapacityLiters(int waterBucketCapacityLiters) {
        if (waterBucketCapacityLiters <= 0) {
            throw new IllegalArgumentException("Water bucket capacity must be greater than 0 liters.");
        }
        this.waterBucketCapacityLiters = waterBucketCapacityLiters;
    }

    public int getCurrentWaterLiters() { return currentWaterLiters; }
    public void setCurrentWaterLiters(int currentWaterLiters) {
        if (currentWaterLiters < 0 || currentWaterLiters > waterBucketCapacityLiters) {
            throw new IllegalArgumentException("Current water must be between 0 and " + waterBucketCapacityLiters + " liters.");
        }
        this.currentWaterLiters = currentWaterLiters;
    }

    public boolean isThermalCameraOperational() { return thermalCameraOperational; }
    public void setThermalCameraOperational(boolean thermalCameraOperational) {
        this.thermalCameraOperational = thermalCameraOperational;
    }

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
        return super.isReadyForDispatch() && thermalCameraOperational && currentWaterLiters > 0;
    }

    @Override
    public String getOperationalStatusSummary() {
        return super.getOperationalStatusSummary() +
                " | Water: " + currentWaterLiters + "/" + waterBucketCapacityLiters + "L" +
                " | Thermal: " + (thermalCameraOperational ? "OK" : "FAULT");
    }

    @Override
    public void performPreDispatchCheck() throws HelicopterNotReadyException {
        if (getFuelLiters() < 150.0 || getHoursUntilMaintenance() <= 0) {
            throw new HelicopterNotReadyException();
        }
        if (!thermalCameraOperational) {
            throw new HelicopterNotReadyException("HeavyFireChopper " + getTailNumber() + " thermal imaging camera is OFFLINE.");
        }
        if (currentWaterLiters <= 0) {
            throw new HelicopterNotReadyException("HeavyFireChopper " + getTailNumber() + " water tank is EMPTY (0L).");
        }
    }

    @Override
    public String toString() {
        return super.toString() +
                " | Type: Heavy Fire Chopper | Water: " + currentWaterLiters + "/" + waterBucketCapacityLiters + "L" +
                " | Thermal Cam: " + (thermalCameraOperational ? "OK" : "FAULT");
    }
}