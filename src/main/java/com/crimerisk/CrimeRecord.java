package com.crimerisk;

public class CrimeRecord {
    private final String district;
    private final int population;
    private final double areaSqKm;
    private final int theft;
    private final int assault;
    private final int burglary;

    public CrimeRecord(String district, int population, double areaSqKm, int theft, int assault, int burglary) {
        this.district = district;
        this.population = population;
        this.areaSqKm = areaSqKm;
        this.theft = theft;
        this.assault = assault;
        this.burglary = burglary;
    }

    public String getDistrict() {
        return district;
    }

    public int getPopulation() {
        return population;
    }

    public double getAreaSqKm() {
        return areaSqKm;
    }

    public int getTheft() {
        return theft;
    }

    public int getAssault() {
        return assault;
    }

    public int getBurglary() {
        return burglary;
    }

    public int getTotalCrimes() {
        return theft + assault + burglary;
    }

    public double getPopulationDensity() {
        if (areaSqKm <= 0.0) {
            return 0.0;
        }
        return population / areaSqKm;
    }
}
