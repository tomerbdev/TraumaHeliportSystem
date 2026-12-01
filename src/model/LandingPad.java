package model;

public class LandingPad {

    //fields
    private String padId;
    private double maxWeightLimitTons;
    private boolean fireSuppressionArmed;
    private boolean occupied;
    private String currentHelicopterTail;
    private String[][] stagingBayGrid; // 2D Array: rows = zones, cols = ambulance/fire bays

    //Ctor (assuming valid input)
    public LandingPad(String padId, double maxWeightLimitTons, boolean fireSuppressionArmed, int rows, int cols) {
        this.padId = padId;
        this.maxWeightLimitTons = maxWeightLimitTons;
        this.fireSuppressionArmed = fireSuppressionArmed;
        this.occupied = false;
        this.currentHelicopterTail = "NONE";
        this.stagingBayGrid = new String[rows][cols];
        initializeGrid();
    }

    private void initializeGrid() {
        for (int r = 0; r < stagingBayGrid.length; r++) {
            for (int c = 0; c < stagingBayGrid[r].length; c++) {
                stagingBayGrid[r][c] = "EMPTY";
            }
        }
    }

    //Getters and Setters (assuming valid input)
    public String getPadId() {return padId;}
    public void setPadId(String padId) {this.padId = padId;}
    public double getMaxWeightLimitTons() {return maxWeightLimitTons;}
    public void setMaxWeightLimitTons(double maxWeightLimitTons) {this.maxWeightLimitTons = maxWeightLimitTons;}
    public boolean isFireSuppressionArmed() {return fireSuppressionArmed;}
    public void setFireSuppressionArmed(boolean fireSuppressionArmed) {this.fireSuppressionArmed = fireSuppressionArmed;}
    public boolean isOccupied() {return occupied;}
    public String getCurrentHelicopterTail() {return currentHelicopterTail;}

    //Domain methods
    public boolean assignGroundUnitToBay(String unitCode) {
        if (unitCode == null || unitCode.length() == 0) {
            return false;
        }
        for (int r = 0; r < stagingBayGrid.length; r++) {
            for (int c = 0; c < stagingBayGrid[r].length; c++) {
                if ("EMPTY".equals(stagingBayGrid[r][c])) {
                    stagingBayGrid[r][c] = unitCode;
                    return true;
                }
            }
        }
        return false;
    }

    public boolean releaseGroundUnit(String unitCode) {
        if (unitCode == null) {
            return false;
        }
        for (int r = 0; r < stagingBayGrid.length; r++) {
            for (int c = 0; c < stagingBayGrid[r].length; c++) {
                if (stagingBayGrid[r][c].equals(unitCode)) {
                    stagingBayGrid[r][c] = "EMPTY";
                    return true;
                }
            }
        }
        return false;
    }

    public int countAvailableBays() {
        int free = 0;
        for (int r = 0; r < stagingBayGrid.length; r++) {
            for (int c = 0; c < stagingBayGrid[r].length; c++) {
                if ("EMPTY".equals(stagingBayGrid[r][c])) {
                    free++;
                }
            }
        }
        return free;
    }

    public String formatStagingGrid() {
        String gridDisplay = "Staging Grid for " + padId + ":\n";
        for (int r = 0; r < stagingBayGrid.length; r++) {
            gridDisplay = gridDisplay + "  Zone " + (r + 1) + ": ";
            for (int c = 0; c < stagingBayGrid[r].length; c++) {
                gridDisplay = gridDisplay + "[" + stagingBayGrid[r][c] + "] ";
            }
            gridDisplay = gridDisplay + "\n";
        }
        return gridDisplay;
    }

    public void landHelicopter(String tailNumber) {
        occupied = true;
        currentHelicopterTail = tailNumber;
    }

    public void clearPad() {
        occupied = false;
        currentHelicopterTail = "NONE";
    }

    @Override
    public String toString() {
        return "LandingPad [" + padId + "] | Max Weight: " + maxWeightLimitTons + "t" +
                " | Fire System: " + (fireSuppressionArmed ? "ARMED" : "OFFLINE") +
                " | Occupied: " + (occupied ? "YES (" + currentHelicopterTail + ")" : "NO") +
                " | Free Ground Bays: " + countAvailableBays();
    }
}