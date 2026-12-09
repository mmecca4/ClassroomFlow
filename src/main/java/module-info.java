module com.mycompany.classroomflow {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.classroomflow.ui to javafx.fxml;
    opens com.mycompany.classroomflow.model to javafx.base;
    exports com.mycompany.classroomflow.ui;
}