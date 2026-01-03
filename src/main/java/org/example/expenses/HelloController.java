package org.example.expenses;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.io.*;
import java.time.LocalDate;
import java.util.Optional;
import java.util.function.UnaryOperator;

public class HelloController {

    @FXML private Label totalLabel, ExpensesLabel, staticTotal;
    @FXML private TextField enterTotal, txnName, txnAmount;
    @FXML private DatePicker txnDate;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TableView<Transaction> expensesTable;
    @FXML private TableColumn<Transaction, String> colName, colCategory, colDate;
    @FXML private TableColumn<Transaction, Double> colAmount;

    private double currentBalance = 0.0;
    private double initialBalance = 0.0;
    private final ObservableList<Transaction> transactionList = FXCollections.observableArrayList();
    private final String DATA_FILE = "expenses_data.txt";

    @FXML
    public void initialize() {
        categoryCombo.setItems(FXCollections.observableArrayList(
                "Foods", "Health", "Bills", "Transports", "Entertainments", "Clothing", "Savings", "Charity", "Debt"
        ));

        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        colAmount.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText((empty || amount == null) ? null : String.format("%.2f", amount));
            }
        });

        expensesTable.setItems(transactionList);
        applyNumericFilter(txnAmount);
        applyNumericFilter(enterTotal);
        loadDataFromFile();
    }

    private void applyNumericFilter(TextField field) {
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d*(\\.\\d{0,2})?")) return change;
            return null;
        };
        field.setTextFormatter(new TextFormatter<>(filter));
    }

    @FXML
    void addTransaction() {
        try {
            String name = txnName.getText();
            String category = categoryCombo.getValue();
            LocalDate dateValue = txnDate.getValue();

            if (txnAmount.getText().isEmpty() || name.isEmpty() || category == null || dateValue == null) {
                showError("Input Error", "Please fill in all fields.");
                return;
            }

            double amount = Double.parseDouble(txnAmount.getText());
            transactionList.add(new Transaction(name, category, amount, dateValue.toString()));
            currentBalance -= amount;
            updateUI();
            saveDataToFile();

            txnName.clear(); txnAmount.clear(); txnDate.setValue(null);
        } catch (NumberFormatException e) { showError("Error", "Invalid amount."); }
    }

    @FXML
    void deleteTransaction() {
        Transaction selected = expensesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            currentBalance += selected.getAmount();
            transactionList.remove(selected);
            updateUI();
            saveDataToFile();
        }
    }

    @FXML
    void deleteAll() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Clear All Data");
        alert.setContentText("Are you sure you want to delete all transactions?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            transactionList.clear();
            currentBalance = initialBalance;
            updateUI();
            saveDataToFile();
        }
    }

    @FXML
    void updateTotalBalance() {
        try {
            if (!enterTotal.getText().isEmpty()) {
                initialBalance = Double.parseDouble(enterTotal.getText());
                currentBalance = initialBalance;
                updateUI();
                saveDataToFile();
                enterTotal.clear();
            }
        } catch (NumberFormatException e) { showError("Error", "Invalid total."); }
    }

    private void updateUI() {
        totalLabel.setText(String.format("%.2f", currentBalance));
        staticTotal.setText(String.format("%.2f", initialBalance));
        double totalExp = transactionList.stream().mapToDouble(Transaction::getAmount).sum();
        ExpensesLabel.setText(String.format("%.2f", totalExp));
    }

    private void saveDataToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            writer.println(currentBalance);
            writer.println(initialBalance);
            for (Transaction t : transactionList) {
                writer.println(t.getName() + "|" + t.getCategory() + "|" + t.getAmount() + "|" + t.getDate());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadDataFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String balLine = reader.readLine();
            String initLine = reader.readLine();
            if (balLine != null) currentBalance = Double.parseDouble(balLine);
            if (initLine != null) initialBalance = Double.parseDouble(initLine);
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 4) transactionList.add(new Transaction(p[0], p[1], Double.parseDouble(p[2]), p[3]));
            }
            updateUI();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showError(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle(t); a.setContentText(m); a.show();
    }

    @FXML void inputName() {}
    @FXML void inputAmount() {}
    @FXML void inputTotal() {}
    @FXML void showCategory() {}
}