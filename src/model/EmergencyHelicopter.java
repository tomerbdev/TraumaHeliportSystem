package model;

public class EmergencyHelicopter implements EmergencyDeployable {

    //fields
    private String tailNumber;
    private String agencyName; // e.g., "MDA-EMS", "FIRE-RESCUE"
    private double weightTons;
    private double fuelLiters;
    private int hoursUntilMaintenance;
    private int[] recentScrambleMinutes; // 1D Array: last 5 scramble response times

    //Ctor (assuming valid input)
    public EmergencyHelicopter(String tailNumber, String agencyName, double weightTons,
                               double fuelLiters, int hoursUntilMaintenance) {
        this.tailNumber = formatAndValidateTailNumber(tailNumber);
        this.agencyName = agencyName;
        this.weightTons = weightTons;
        this.fuelLiters = fuelLiters;
        this.hoursUntilMaintenance = hoursUntilMaintenance;
        this.recentScrambleMinutes = new int[5];
    }

    /* Explicitly uses the 5 String operations required from the PowerPoint
    / length(), charAt(), substring(), equals(), and + (concatenation)*/
    public static String formatAndValidateTailNumber(String rawTail) {
        if (rawTail == null || rawTail.length() == 0) {//could use isEmpty()
            return "4X" + "-" + "UNK"; // + concatenation
        }

        // Check if already formatted like "4X-BHA" (length 6, '-' at charAt(2), prefix "4X")
        if (rawTail.length() == 6 && rawTail.charAt(2) == '-') {
            String prefix = rawTail.substring(0, 2);
            String suffix = rawTail.substring(3, 6);
            if (prefix.equals("4X") && suffix.length() == 3) {
                return prefix + "-" + suffix;
            }
        }

        // Otherwise build a valid "4X-XXX" tail number using substring, charAt, and +
        if (rawTail.length() >= 3) {
            String cleanCode = "" + rawTail.charAt(0) +
                    rawTail.charAt(1) + rawTail.charAt(2);
            return "4X-" + cleanCode;
        }

        return "4X-" + rawTail;
    }

    //Getters and Setters (assuming valid input)
    public String getTailNumber() {return tailNumber;}
    public void setTailNumber(String tailNumber) {this.tailNumber = formatAndValidateTailNumber(tailNumber);}
    public String getAgencyName() {return agencyName;}
    public void setAgencyName(String agencyName) {this.agencyName = agencyName;}
    public double getWeightTons() {return weightTons;}
    public void setWeightTons(double weightTons) {this.weightTons = weightTons;}
    public double getFuelLiters() {return fuelLiters;}
    public void setFuelLiters(double fuelLiters) {this.fuelLiters = fuelLiters;}
    public int getHoursUntilMaintenance() {return hoursUntilMaintenance;}
    public void setHoursUntilMaintenance(int hoursUntilMaintenance) {this.hoursUntilMaintenance = hoursUntilMaintenance;}
    public int[] getRecentScrambleMinutes() {return recentScrambleMinutes;}

    // 1D Array functional method 1: shift old logs and record latest scramble time
    public void recordScrambleTime(int minutes) {
        if (minutes <= 0) {
            return;
        }
        for (int i = 0; i < recentScrambleMinutes.length - 1; i++) {
            recentScrambleMinutes[i] = recentScrambleMinutes[i + 1];
        }
        recentScrambleMinutes[recentScrambleMinutes.length - 1] = minutes;
    }

    // 1D Array functional method 2: calculate average from non-zero entries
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

    //Domain methods
    public void completeFlightLeg(double fuelUsed, int flightHours) {
        if (fuelUsed > 0)
            fuelLiters = Math.max(0, fuelLiters - fuelUsed);
        if (flightHours > 0)
            hoursUntilMaintenance = Math.max(0, hoursUntilMaintenance - flightHours);
    }

    public void refuel(double liters) {
        if (liters > 0) fuelLiters += liters;
    }

    @Override
    public boolean isReadyForDispatch() {
        return fuelLiters >= 150.0 && hoursUntilMaintenance > 0;
    }

    @Override
    public String getCallSignOrId() {return tailNumber;}

    @Override
    public String toString() {
        return "Helicopter [" + tailNumber + "] (" + agencyName + ")" +
                " | Weight: " + weightTons + "t" +
                " | Fuel: " + fuelLiters + "L" +
                " | Maint. Left: " + hoursUntilMaintenance + "h" +
                " | Avg Scramble: " + String.format("%.1f", calculateAverageScrambleTime()) + "m";
    }
}