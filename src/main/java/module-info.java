module org.example.expenses {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.expenses to javafx.fxml;
    exports org.example.expenses;
}