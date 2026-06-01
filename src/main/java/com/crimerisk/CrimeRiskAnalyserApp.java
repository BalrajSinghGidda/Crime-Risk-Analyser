package com.crimerisk;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CrimeRiskAnalyserApp extends Application {
    private final ObservableList<CrimeRecord> dataset = FXCollections.observableArrayList();

    private final TextField districtField = new TextField();
    private final TextField populationField = new TextField();
    private final TextField areaField = new TextField();
    private final TextField theftField = new TextField();
    private final TextField assaultField = new TextField();
    private final TextField burglaryField = new TextField();

    private final Label indexValueLabel = new Label("--");
    private final Label categoryValueLabel = new Label("--");
    private final TextArea guidanceArea = new TextArea();

    private final BarChart<String, Number> crimeChart;

    private final TableView<CrimeRecord> tableView = new TableView<>();
    private final Label datasetSummaryLabel = new Label();

    private final TextArea reportArea = new TextArea();

    public CrimeRiskAnalyserApp() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Crime Type");
        yAxis.setLabel("Cases");
        crimeChart = new BarChart<>(xAxis, yAxis);
    }

    @Override
    public void start(Stage stage) {
        seedDataset();

        Label title = new Label("Crime Risk Analyser");
        title.getStyleClass().add("title");
        Label subtitle = new Label("JavaFX Mini Project - Risk Index & Dataset Insights");
        subtitle.getStyleClass().add("subtitle");
        VBox header = new VBox(4, title, subtitle);
        header.setPadding(new Insets(10, 10, 0, 10));

        TabPane tabPane = new TabPane(
                buildCalculatorTab(),
                buildDatasetTab(),
                buildReportTab()
        );
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(getClass().getResource("/app.css").toExternalForm());

        stage.setTitle("Crime Risk Analyser");
        stage.setScene(scene);
        stage.show();

        updateDatasetSummary();
    }

    private Tab buildCalculatorTab() {
        Tab tab = new Tab("Risk Calculator");

        districtField.setPromptText("District or City");
        populationField.setPromptText("Population");
        areaField.setPromptText("Area (sq km)");
        theftField.setPromptText("Theft cases");
        assaultField.setPromptText("Assault cases");
        burglaryField.setPromptText("Burglary cases");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("District"), districtField);
        form.addRow(1, new Label("Population"), populationField);
        form.addRow(2, new Label("Area (sq km)"), areaField);
        form.addRow(3, new Label("Theft cases"), theftField);
        form.addRow(4, new Label("Assault cases"), assaultField);
        form.addRow(5, new Label("Burglary cases"), burglaryField);

        Button calculateButton = new Button("Calculate Risk");
        calculateButton.setOnAction(event -> handleCalculate());
        Button addButton = new Button("Add to Dataset");
        addButton.setOnAction(event -> handleAddRecord());
        HBox buttonBar = new HBox(10, calculateButton, addButton);

        Label resultTitle = new Label("Risk Result");
        resultTitle.getStyleClass().add("section-title");
        GridPane resultGrid = new GridPane();
        resultGrid.setHgap(10);
        resultGrid.setVgap(6);
        resultGrid.addRow(0, new Label("Risk Index"), indexValueLabel);
        resultGrid.addRow(1, new Label("Risk Category"), categoryValueLabel);
        indexValueLabel.getStyleClass().add("result-value");
        categoryValueLabel.getStyleClass().add("result-value");

        guidanceArea.setWrapText(true);
        guidanceArea.setEditable(false);
        guidanceArea.setPromptText("Safety guidance will appear here...");

        VBox leftPane = new VBox(14, form, buttonBar, resultTitle, resultGrid, guidanceArea);
        leftPane.setPadding(new Insets(20));
        leftPane.setPrefWidth(420);

        crimeChart.setTitle("Crime Breakdown");
        crimeChart.setLegendVisible(false);
        crimeChart.setAnimated(false);

        VBox chartPane = new VBox(10, crimeChart);
        chartPane.setPadding(new Insets(20, 20, 20, 0));
        VBox.setVgrow(crimeChart, Priority.ALWAYS);

        HBox content = new HBox(10, leftPane, chartPane);
        HBox.setHgrow(chartPane, Priority.ALWAYS);

        tab.setContent(content);
        return tab;
    }

    private Tab buildDatasetTab() {
        Tab tab = new Tab("Dataset");

        TableColumn<CrimeRecord, String> districtCol = new TableColumn<>("District");
        districtCol.setCellValueFactory(new PropertyValueFactory<>("district"));

        TableColumn<CrimeRecord, Integer> populationCol = new TableColumn<>("Population");
        populationCol.setCellValueFactory(new PropertyValueFactory<>("population"));

        TableColumn<CrimeRecord, Double> areaCol = new TableColumn<>("Area (sq km)");
        areaCol.setCellValueFactory(new PropertyValueFactory<>("areaSqKm"));

        TableColumn<CrimeRecord, Integer> totalCrimesCol = new TableColumn<>("Total Crimes");
        totalCrimesCol.setCellValueFactory(data -> {
            CrimeRecord record = data.getValue();
            return new javafx.beans.property.SimpleIntegerProperty(record.getTotalCrimes()).asObject();
        });

        TableColumn<CrimeRecord, String> riskIndexCol = new TableColumn<>("Risk Index");
        riskIndexCol.setCellValueFactory(data -> {
            RiskAssessment assessment = RiskAssessment.fromRecord(data.getValue());
            return new javafx.beans.property.SimpleStringProperty(assessment.getIndexFormatted());
        });

        TableColumn<CrimeRecord, String> riskCategoryCol = new TableColumn<>("Category");
        riskCategoryCol.setCellValueFactory(data -> {
            RiskAssessment assessment = RiskAssessment.fromRecord(data.getValue());
            return new javafx.beans.property.SimpleStringProperty(assessment.getCategory());
        });

        tableView.getColumns().addAll(districtCol, populationCol, areaCol, totalCrimesCol, riskIndexCol, riskCategoryCol);
        tableView.setItems(dataset);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Button useSelectedButton = new Button("Use Selected in Calculator");
        useSelectedButton.setOnAction(event -> handleUseSelectedRecord());

        VBox container = new VBox(10, tableView, datasetSummaryLabel, useSelectedButton);
        container.setPadding(new Insets(20));
        VBox.setVgrow(tableView, Priority.ALWAYS);

        tab.setContent(container);
        return tab;
    }

    private Tab buildReportTab() {
        Tab tab = new Tab("Report");

        reportArea.setEditable(false);
        reportArea.setWrapText(true);
        reportArea.setPromptText("Click Generate Report to build a summary from the dataset.");

        Button generateButton = new Button("Generate Report");
        generateButton.setOnAction(event -> reportArea.setText(buildReport()));

        Button copyButton = new Button("Copy to Clipboard");
        copyButton.setOnAction(event -> copyReportToClipboard());

        HBox buttonBar = new HBox(10, generateButton, copyButton);
        VBox container = new VBox(12, reportArea, buttonBar);
        container.setPadding(new Insets(20));
        VBox.setVgrow(reportArea, Priority.ALWAYS);

        tab.setContent(container);
        return tab;
    }

    private void handleCalculate() {
        CrimeRecord record = readInputs();
        if (record == null) {
            return;
        }
        RiskAssessment assessment = RiskAssessment.fromRecord(record);
        updateResult(assessment);
        updateChart(record);
    }

    private void handleAddRecord() {
        CrimeRecord record = readInputs();
        if (record == null) {
            return;
        }
        dataset.add(record);
        tableView.getSelectionModel().select(record);
        updateDatasetSummary();
        updateChart(record);
        updateResult(RiskAssessment.fromRecord(record));
    }

    private void handleUseSelectedRecord() {
        CrimeRecord selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a record from the table first.");
            return;
        }
        populateFields(selected);
        updateChart(selected);
        updateResult(RiskAssessment.fromRecord(selected));
    }

    private void updateResult(RiskAssessment assessment) {
        indexValueLabel.setText(assessment.getIndexFormatted());
        categoryValueLabel.setText(assessment.getCategory());
        guidanceArea.setText(assessment.getGuidance());

        categoryValueLabel.getStyleClass().removeAll("badge-low", "badge-moderate", "badge-high", "badge-severe");
        switch (assessment.getCategory()) {
            case "Low" -> categoryValueLabel.getStyleClass().add("badge-low");
            case "Moderate" -> categoryValueLabel.getStyleClass().add("badge-moderate");
            case "High" -> categoryValueLabel.getStyleClass().add("badge-high");
            default -> categoryValueLabel.getStyleClass().add("badge-severe");
        }
    }

    private void updateChart(CrimeRecord record) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Theft", record.getTheft()));
        series.getData().add(new XYChart.Data<>("Assault", record.getAssault()));
        series.getData().add(new XYChart.Data<>("Burglary", record.getBurglary()));
        crimeChart.getData().setAll(series);
    }

    private void updateDatasetSummary() {
        if (dataset.isEmpty()) {
            datasetSummaryLabel.setText("No dataset records available yet.");
            return;
        }

        double totalIndex = 0.0;
        CrimeRecord highest = null;
        double maxIndex = Double.MIN_VALUE;
        for (CrimeRecord record : dataset) {
            double index = RiskAssessment.fromRecord(record).getIndex();
            totalIndex += index;
            if (index > maxIndex) {
                maxIndex = index;
                highest = record;
            }
        }

        double average = totalIndex / dataset.size();
        datasetSummaryLabel.setText(String.format(
                "Records: %d | Avg Risk Index: %.1f | Highest: %s (%.1f)",
                dataset.size(),
                average,
                highest != null ? highest.getDistrict() : "--",
                maxIndex
        ));
    }

    private CrimeRecord readInputs() {
        String district = districtField.getText().trim();
        if (district.isEmpty()) {
            showAlert("District name is required.");
            return null;
        }

        Integer population = parseInt(populationField, "Population", 1);
        if (population == null) {
            return null;
        }

        Double area = parseDouble(areaField, "Area (sq km)", 0.1);
        if (area == null) {
            return null;
        }

        Integer theft = parseInt(theftField, "Theft cases", 0);
        if (theft == null) {
            return null;
        }

        Integer assault = parseInt(assaultField, "Assault cases", 0);
        if (assault == null) {
            return null;
        }

        Integer burglary = parseInt(burglaryField, "Burglary cases", 0);
        if (burglary == null) {
            return null;
        }

        return new CrimeRecord(district, population, area, theft, assault, burglary);
    }

    private void populateFields(CrimeRecord record) {
        districtField.setText(record.getDistrict());
        populationField.setText(String.valueOf(record.getPopulation()));
        areaField.setText(String.valueOf(record.getAreaSqKm()));
        theftField.setText(String.valueOf(record.getTheft()));
        assaultField.setText(String.valueOf(record.getAssault()));
        burglaryField.setText(String.valueOf(record.getBurglary()));
    }

    private Integer parseInt(TextField field, String label, int minValue) {
        String value = field.getText().trim();
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < minValue) {
                showAlert(label + " must be at least " + minValue + ".");
                return null;
            }
            return parsed;
        } catch (NumberFormatException ex) {
            showAlert("Enter a valid number for " + label + ".");
            return null;
        }
    }

    private Double parseDouble(TextField field, String label, double minValue) {
        String value = field.getText().trim();
        try {
            double parsed = Double.parseDouble(value);
            if (parsed < minValue) {
                showAlert(label + " must be at least " + minValue + ".");
                return null;
            }
            return parsed;
        } catch (NumberFormatException ex) {
            showAlert("Enter a valid number for " + label + ".");
            return null;
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Input Required");
        alert.setHeaderText("Please check the input values");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void seedDataset() {
        dataset.addAll(
                new CrimeRecord("Metro North", 620000, 145.0, 1200, 640, 420),
                new CrimeRecord("Riverdale", 380000, 95.5, 580, 310, 260),
                new CrimeRecord("Hillview", 210000, 120.0, 220, 140, 90),
                new CrimeRecord("Lakeside", 470000, 80.0, 890, 510, 430),
                new CrimeRecord("Old Town", 150000, 60.5, 240, 180, 120)
        );
    }

    private String buildReport() {
        StringBuilder report = new StringBuilder();
        report.append("Crime Risk Analyser - Report\n");
        report.append("Generated on: ").append(LocalDate.now().format(DateTimeFormatter.ISO_DATE)).append("\n\n");

        if (dataset.isEmpty()) {
            report.append("No dataset records available. Add records from the calculator tab.");
            return report.toString();
        }

        double totalIndex = 0.0;
        CrimeRecord highest = null;
        CrimeRecord lowest = null;
        double maxIndex = Double.MIN_VALUE;
        double minIndex = Double.MAX_VALUE;

        for (CrimeRecord record : dataset) {
            double index = RiskAssessment.fromRecord(record).getIndex();
            totalIndex += index;
            if (index > maxIndex) {
                maxIndex = index;
                highest = record;
            }
            if (index < minIndex) {
                minIndex = index;
                lowest = record;
            }
        }

        double average = totalIndex / dataset.size();
        report.append(String.format("Total Records: %d%n", dataset.size()));
        report.append(String.format("Average Risk Index: %.1f%n", average));
        report.append(String.format("Highest Risk: %s (%.1f)%n", highest != null ? highest.getDistrict() : "--", maxIndex));
        report.append(String.format("Lowest Risk: %s (%.1f)%n%n", lowest != null ? lowest.getDistrict() : "--", minIndex));

        List<CrimeRecord> sorted = new ArrayList<>(dataset);
        sorted.sort(Comparator.comparingDouble(record -> -RiskAssessment.fromRecord(record).getIndex()));

        report.append("District Summary\n");
        report.append(String.format("%-18s %-12s %-10s %-11s %-10s%n", "District", "Population", "Crimes", "Risk Index", "Category"));
        report.append("-------------------------------------------------------------------\n");
        for (CrimeRecord record : sorted) {
            RiskAssessment assessment = RiskAssessment.fromRecord(record);
            report.append(String.format(
                    "%-18s %-12d %-10d %-11s %-10s%n",
                    record.getDistrict(),
                    record.getPopulation(),
                    record.getTotalCrimes(),
                    assessment.getIndexFormatted(),
                    assessment.getCategory()
            ));
        }

        report.append("\nMethod Notes\n");
        report.append("Risk Index combines weighted crime rates per 1,000 residents with population density.\n");
        report.append("Weights: Theft 35%, Assault 45%, Burglary 20%. Density adds up to 15 points.\n");
        return report.toString();
    }

    private void copyReportToClipboard() {
        if (reportArea.getText().isBlank()) {
            showAlert("Generate the report before copying.");
            return;
        }
        ClipboardContent content = new ClipboardContent();
        content.putString(reportArea.getText());
        Clipboard.getSystemClipboard().setContent(content);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
