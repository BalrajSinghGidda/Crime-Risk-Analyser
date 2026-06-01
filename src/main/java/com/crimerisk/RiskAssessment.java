package com.crimerisk;

import java.text.DecimalFormat;

public class RiskAssessment {
    private static final DecimalFormat INDEX_FORMAT = new DecimalFormat("0.0");

    private final double index;
    private final String category;
    private final String guidance;

    private RiskAssessment(double index, String category, String guidance) {
        this.index = index;
        this.category = category;
        this.guidance = guidance;
    }

    public double getIndex() {
        return index;
    }

    public String getIndexFormatted() {
        return INDEX_FORMAT.format(index);
    }

    public String getCategory() {
        return category;
    }

    public String getGuidance() {
        return guidance;
    }

    public static RiskAssessment fromRecord(CrimeRecord record) {
        double population = record.getPopulation();
        double theftRate = ratePerThousand(record.getTheft(), population);
        double assaultRate = ratePerThousand(record.getAssault(), population);
        double burglaryRate = ratePerThousand(record.getBurglary(), population);

        double weightedRate = (0.35 * theftRate) + (0.45 * assaultRate) + (0.20 * burglaryRate);

        double density = record.getPopulationDensity();
        double densityFactor = Math.min(1.0, density / 5000.0);

        double index = Math.min(100.0, (weightedRate * 4.0) + (densityFactor * 15.0));

        String category = categoryFor(index);
        String guidance = guidanceFor(category, record);
        return new RiskAssessment(index, category, guidance);
    }

    private static double ratePerThousand(int count, double population) {
        if (population <= 0.0) {
            return 0.0;
        }
        return (count / population) * 1000.0;
    }

    private static String categoryFor(double index) {
        if (index < 25.0) {
            return "Low";
        }
        if (index < 50.0) {
            return "Moderate";
        }
        if (index < 75.0) {
            return "High";
        }
        return "Severe";
    }

    private static String guidanceFor(String category, CrimeRecord record) {
        return switch (category) {
            case "Low" -> "Maintain community policing and continue awareness programs. Focus on lighting, CCTV coverage, and neighborhood watch groups.";
            case "Moderate" -> "Increase patrols during peak hours and run targeted awareness drives. Improve reporting channels and youth engagement programs.";
            case "High" -> "Deploy focused hotspot policing, strengthen rapid response, and coordinate with local bodies for surveillance upgrades.";
            default -> "Activate emergency response planning, allocate additional patrol units, and prioritize crime prevention infrastructure.";
        };
    }
}
