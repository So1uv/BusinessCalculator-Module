package com.calculator;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InvestmentCalculator extends Application {

    private TableView<InvestmentResult> resultsTable;
    private ObservableList<InvestmentResult> data = FXCollections.observableArrayList();
    private TextField principalField, rateField, timeField, monthlyContributionField;
    private ComboBox<String> compoundingFrequency;
    private Label resultLabel;
    private BarChart<String, Number> chart;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Investment Calculator - Compound Interest");
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        VBox inputPanel = createInputPanel();
        VBox tablePanel = createTablePanel();
        VBox chartPanel = createChartPanel();

        HBox topSection = new HBox(20);
        topSection.getChildren().addAll(inputPanel, tablePanel);
        root.setTop(topSection);
        root.setCenter(chartPanel);

        Scene scene = new Scene(root, 1200, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createInputPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-radius: 5;");
        panel.setPrefWidth(350);

        Label title = new Label("Investment Parameters");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        principalField = new TextField();
        principalField.setPromptText("e.g., 10000");
        rateField = new TextField();
        rateField.setPromptText("e.g., 7.5");
        timeField = new TextField();
        timeField.setPromptText("e.g., 10");
        monthlyContributionField = new TextField();
        monthlyContributionField.setPromptText("e.g., 500");

        compoundingFrequency = new ComboBox<>();
        compoundingFrequency.setItems(FXCollections.observableArrayList(
            "Annually (1)", "Semi-annually (2)", "Quarterly (4)", "Monthly (12)", "Daily (365)"
        ));
        compoundingFrequency.setValue("Monthly (12)");
        compoundingFrequency.setPrefWidth(200);

        Button calculateBtn = new Button("Calculate Investment");
        calculateBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        calculateBtn.setPrefWidth(200);
        calculateBtn.setOnAction(e -> calculateInvestment());

        Button saveBtn = new Button("Save Results to File");
        saveBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        saveBtn.setPrefWidth(200);
        saveBtn.setOnAction(e -> saveToFile());

        resultLabel = new Label("");
        resultLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2E7D32;");
        resultLabel.setWrapText(true);
        resultLabel.setPrefWidth(320);

        panel.getChildren().addAll(title, new Separator(),
            new Label("Initial Investment ($):"), principalField,
            new Label("Annual Interest Rate (%):"), rateField,
            new Label("Investment Period (years):"), timeField,
            new Label("Monthly Contribution ($):"), monthlyContributionField,
            new Label("Compounding Frequency:"), compoundingFrequency,
            new Separator(), calculateBtn, saveBtn, new Separator(), resultLabel
        );
        return panel;
    }

    private VBox createTablePanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(450);

        Label title = new Label("Calculation History");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        resultsTable = new TableView<>();
        resultsTable.setItems(data);
        resultsTable.setPrefHeight(300);

        TableColumn<InvestmentResult, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        timeCol.setPrefWidth(120);

        TableColumn<InvestmentResult, Double> principalCol = new TableColumn<>("Principal");
        principalCol.setCellValueFactory(new PropertyValueFactory<>("principal"));
        principalCol.setPrefWidth(80);

        TableColumn<InvestmentResult, Double> rateCol = new TableColumn<>("Rate %");
        rateCol.setCellValueFactory(new PropertyValueFactory<>("rate"));
        rateCol.setPrefWidth(60);

        TableColumn<InvestmentResult, Integer> yearsCol = new TableColumn<>("Years");
        yearsCol.setCellValueFactory(new PropertyValueFactory<>("years"));
        yearsCol.setPrefWidth(50);

        TableColumn<InvestmentResult, Double> monthlyCol = new TableColumn<>("Monthly");
        monthlyCol.setCellValueFactory(new PropertyValueFactory<>("monthly"));
        monthlyCol.setPrefWidth(70);

        TableColumn<InvestmentResult, Double> resultCol = new TableColumn<>("Final Value");
        resultCol.setCellValueFactory(new PropertyValueFactory<>("finalValue"));
        resultCol.setPrefWidth(90);

        resultsTable.getColumns().addAll(timeCol, principalCol, rateCol, yearsCol, monthlyCol, resultCol);

        Button clearBtn = new Button("Clear History");
        clearBtn.setOnAction(e -> { data.clear(); updateChart(); });

        panel.getChildren().addAll(title, resultsTable, clearBtn);
        return panel;
    }

    private VBox createChartPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        Label title = new Label("Investment Growth Visualization");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Calculation #");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Final Value ($)");

        chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Final Investment Values");
        chart.setPrefHeight(300);
        chart.setLegendVisible(false);

        panel.getChildren().addAll(title, chart);
        return panel;
    }

    private void calculateInvestment() {
        try {
            double principal = validatePositiveDouble(principalField.getText(), "Initial Investment");
            double rate = validatePositiveDouble(rateField.getText(), "Interest Rate");
            int years = validatePositiveInt(timeField.getText(), "Investment Period");
            double monthlyContribution = validateNonNegativeDouble(
                monthlyContributionField.getText().isEmpty() ? "0" : monthlyContributionField.getText(), 
                "Monthly Contribution"
            );
            int n = getCompoundingFrequency();

            InvestmentCalculations calc = new InvestmentCalculations();
            double finalValue = calc.calculateCompoundInterest(principal, rate, years, n, monthlyContribution);

            double totalContributions = principal + (monthlyContribution * 12 * years);
            double earnings = finalValue - totalContributions;

            resultLabel.setText(String.format(
                "Final Value: $%.2f\nTotal Contributions: $%.2f\nTotal Earnings: $%.2f\nROI: %.2f%%",
                finalValue, totalContributions, earnings, (earnings / totalContributions * 100)
            ));

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd HH:mm:ss"));
            InvestmentResult result = new InvestmentResult(timestamp, principal, rate, years, monthlyContribution, finalValue);
            data.add(result);
            updateChart();

        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Calculation error: " + e.getMessage());
        }
    }

    private int getCompoundingFrequency() {
        String selected = compoundingFrequency.getValue();
        if (selected.contains("(1)")) return 1;
        if (selected.contains("(2)")) return 2;
        if (selected.contains("(4)")) return 4;
        if (selected.contains("(12)")) return 12;
        if (selected.contains("(365)")) return 365;
        return 12;
    }

    private void updateChart() {
        chart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        int count = 1;
        for (InvestmentResult result : data) {
            series.getData().add(new XYChart.Data<>("#" + count, result.getFinalValue()));
            count++;
        }
        chart.getData().add(series);
    }

    private double validatePositiveDouble(String input, String fieldName) throws ValidationException {
        if (input == null || input.trim().isEmpty()) 
            throw new ValidationException(fieldName + " cannot be empty!");
        try {
            double value = Double.parseDouble(input.trim());
            if (value <= 0) throw new ValidationException(fieldName + " must be positive!");
            if (Double.isInfinite(value) || Double.isNaN(value)) 
                throw new ValidationException(fieldName + " contains invalid value!");
            return value;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a valid number!");
        }
    }

    private double validateNonNegativeDouble(String input, String fieldName) throws ValidationException {
        if (input == null || input.trim().isEmpty()) return 0.0;
        try {
            double value = Double.parseDouble(input.trim());
            if (value < 0) throw new ValidationException(fieldName + " cannot be negative!");
            if (Double.isInfinite(value) || Double.isNaN(value)) 
                throw new ValidationException(fieldName + " contains invalid value!");
            return value;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a valid number!");
        }
    }

    private int validatePositiveInt(String input, String fieldName) throws ValidationException {
        if (input == null || input.trim().isEmpty()) 
            throw new ValidationException(fieldName + " cannot be empty!");
        try {
            int value = Integer.parseInt(input.trim());
            if (value <= 0) throw new ValidationException(fieldName + " must be positive!");
            return value;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a valid integer!");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Input Error");
        alert.setHeaderText("Invalid Input");
        alert.setContentText(message);
        alert.showAndWait();
        resultLabel.setText("");
    }

    private void saveToFile() {
        if (data.isEmpty()) { showError("No calculations to save!"); return; }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Calculation Results");
        fileChooser.setInitialFileName("investment_results.txt");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("=== INVESTMENT CALCULATOR RESULTS ===\n\n");
                writer.write(String.format("%-20s %-12s %-10s %-8s %-12s %-15s\n",
                    "Timestamp", "Principal", "Rate %", "Years", "Monthly", "Final Value"));
                writer.write("=".repeat(85) + "\n");

                for (InvestmentResult result : data) {
                    writer.write(String.format("%-20s $%-11.2f %-10.2f %-8d $%-11.2f $%-14.2f\n",
                        result.getTimestamp(), result.getPrincipal(), result.getRate(),
                        result.getYears(), result.getMonthly(), result.getFinalValue()
                    ));
                }
                writer.write("\n=== END OF REPORT ===\n");

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setContentText("Results saved to: " + file.getAbsolutePath());
                alert.showAndWait();
            } catch (IOException e) {
                showError("Error saving file: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) { launch(args); }
}
