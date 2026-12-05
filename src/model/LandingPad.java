package model;

public class LandingPad {

    private String padId;
    private double maxWeightLimitTons;
    private boolean fireSuppressionArmed;
    private boolean occupied;
    private String currentHelicopterTail;
    private String[][] stagingBayGrid;

    public LandingPad(String padId, double maxWeightLimitTons, boolean fireSuppressionArmed, int rows, int cols) {
        setPadId(padId);
        setMaxWeightLimitTons(maxWeightLimitTons);
        setFireSuppressionArmed(fireSuppressionArmed);
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Staging grid rows and columns must be greater than 0.");
        }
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

    public String getPadId() { return padId; }
    public void setPadId(String padId) {
        if (padId == null || padId.trim().isEmpty()) {
            throw new IllegalArgumentException("Pad ID cannot be null or empty.");
        }
        this.padId = padId.trim().toUpperCase();
    }

    public double getMaxWeightLimitTons() { return maxWeightLimitTons; }
    public void setMaxWeightLimitTons(double maxWeightLimitTons) {
        if (maxWeightLimitTons <= 0) {
            throw new IllegalArgumentException("Max weight limit must be greater than 0 tons.");
        }
        this.maxWeightLimitTons = maxWeightLimitTons;
    }

    public boolean isFireSuppressionArmed() { return fireSuppressionArmed; }
    public void setFireSuppressionArmed(boolean fireSuppressionArmed) {
        this.fireSuppressionArmed = fireSuppressionArmed;
    }

    public boolean isOccupied() { return occupied; }
    public String getCurrentHelicopterTail() { return currentHelicopterTail; }

    public boolean assignGroundUnitToBay(String unitCode) {
        if (unitCode == null || unitCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Ground unit callsign cannot be empty.");
        }
        String cleanUnit = unitCode.trim().toUpperCase();
        for (int r = 0; r < stagingBayGrid.length; r++) {
            for (int c = 0; c < stagingBayGrid[r].length; c++) {
                if ("EMPTY".equals(stagingBayGrid[r][c])) {
                    stagingBayGrid[r][c] = cleanUnit;
                    return true;
                }
            }
        }
        return false;
    }

    public boolean releaseGroundUnit(String unitCode) {
        if (unitCode == null || unitCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Ground unit callsign cannot be empty.");
        }
        String cleanUnit = unitCode.trim().toUpperCase();
        for (int r = 0; r < stagingBayGrid.length; r++) {
            for (int c = 0; c < stagingBayGrid[r].length; c++) {
                if (stagingBayGrid[r][c].equals(cleanUnit)) {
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