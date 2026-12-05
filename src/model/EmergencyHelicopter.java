package model;

import exceptions.HelicopterNotReadyException;

public class EmergencyHelicopter implements EmergencyDeployable {

    private String tailNumber;
    private String agencyName;
    private double weightTons;
    private double fuelLiters;
    private int hoursUntilMaintenance;
    private int[] recentScrambleMinutes;

    public EmergencyHelicopter(String tailNumber, String agencyName, double weightTons,
                               double fuelLiters, int hoursUntilMaintenance) {
        setTailNumber(tailNumber);
        setAgencyName(agencyName);
        setWeightTons(weightTons);
        setFuelLiters(fuelLiters);
        setHoursUntilMaintenance(hoursUntilMaintenance);
        this.recentScrambleMinutes = new int[5];
    }

    public static String formatAndValidateTailNumber(String rawTail) {
        if (rawTail == null) {
            throw new IllegalArgumentException("Tail number cannot be null or empty.");
        }

        // Remove spaces and convert lowercase letters to uppercase using only Presentation 4 methods
        String clean = "";
        for (int i = 0; i < rawTail.length(); i++) {
            char ch = rawTail.charAt(i);
            if (ch != ' ') {
                if (ch >= 'a' && ch <= 'z') {
                    ch = (char) (ch - ('a' - 'A'));
                }
                clean = clean + ch;
            }
        }

        if (clean.length() == 0) {
            throw new IllegalArgumentException("Tail number cannot be null or empty.");
        }

        if (clean.length() == 6 && clean.charAt(2) == '-') {
            String prefix = clean.substring(0, 2);
            String suffix = clean.substring(3, 6);
            if (prefix.equals("4X") && suffix.length() == 3) {
                return prefix + "-" + suffix;
            }
        }

        if (clean.length() >= 3) {
            String cleanCode = "" + clean.charAt(0) + clean.charAt(1) + clean.charAt(2);
            return "4X-" + cleanCode;
        }

        return "4X-" + clean;
    }

    public String getTailNumber() { return tailNumber; }
    public void setTailNumber(String tailNumber) {
        this.tailNumber = formatAndValidateTailNumber(tailNumber);
    }

    public String getAgencyName() { return agencyName; }
    public void setAgencyName(String agencyName) {
        if (agencyName == null || agencyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Agency name cannot be empty.");
        }
        this.agencyName = agencyName.trim();
    }

    public double getWeightTons() { return weightTons; }
    public void setWeightTons(double weightTons) {
        if (weightTons <= 0 || weightTons > 25.0) {
            throw new IllegalArgumentException("Helicopter weight must be between 0.1 and 25.0 tons.");
        }
        this.weightTons = weightTons;
    }

    public double getFuelLiters() { return fuelLiters; }
    public void setFuelLiters(double fuelLiters) {
        if (fuelLiters < 0) {
            throw new IllegalArgumentException("Fuel liters cannot be negative.");
        }
        this.fuelLiters = fuelLiters;
    }

    public int getHoursUntilMaintenance() { return hoursUntilMaintenance; }
    public void setHoursUntilMaintenance(int hoursUntilMaintenance) {
        if (hoursUntilMaintenance < 0) {
            throw new IllegalArgumentException("Hours until maintenance cannot be negative.");
        }
        this.hoursUntilMaintenance = hoursUntilMaintenance;
    }

    public int[] getRecentScrambleMinutes() {
        return recentScrambleMinutes.clone();
    }

    public void recordScrambleTime(int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("Scramble response time must be greater than 0 minutes.");
        }
        for (int i = 0; i < recentScrambleMinutes.length - 1; i++) {
            recentScrambleMinutes[i] = recentScrambleMinutes[i + 1];
        }
        recentScrambleMinutes[recentScrambleMinutes.length - 1] = minutes;
    }

    public double calculateAverageScrambleTime() {
        int sum = 0, count = 0;
        for (int time : recentScrambleMinutes) {
            if (time > 0) {
                sum += time;
                count++;
            }
        }
        return count == 0 ? 0.0 : (double) sum / count;
    }

    public void completeFlightLeg(double fuelUsed, int flightHours) {
        if (fuelUsed < 0 || flightHours < 0) {
            throw new IllegalArgumentException("Fuel used and flight hours cannot be negative.");
        }
        fuelLiters = Math.max(0, fuelLiters - fuelUsed);
        hoursUntilMaintenance = Math.max(0, hoursUntilMaintenance - flightHours);
    }

    public void refuel(double liters) {
        if (liters <= 0) {
            throw new IllegalArgumentException("Refuel amount must be greater than 0 liters.");
        }
        fuelLiters += liters;
    }

    @Override
    public boolean isReadyForDispatch() {
        return fuelLiters >= 150.0 && hoursUntilMaintenance > 0;
    }

    @Override
    public String getCallSignOrId() { return tailNumber; }

    @Override
    public String getOperationalStatusSummary() {
        return tailNumber + " | Fuel: " + fuelLiters + "L (min 150L) | Maint: " + hoursUntilMaintenance + "h";
    }

    @Override
    public void performPreDispatchCheck() throws HelicopterNotReadyException {
        if (!isReadyForDispatch()) {
            throw new HelicopterNotReadyException();
        }
    }

    @Override
    public String toString() {
        return "Helicopter [" + tailNumber + "] (" + agencyName + ")" +
                " | Weight: " + weightTons + "t" +
                " | Fuel: " + fuelLiters + "L" +
                " | Maint. Left: " + hoursUntilMaintenance + "h" +
                " | Avg Scramble: " + String.format("%.1f", calculateAverageScrambleTime()) + "m";
    }
}