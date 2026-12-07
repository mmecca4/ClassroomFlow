module com.mycompany.classroomflow {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.classroomflow.ui to javafx.fxml;
    exports com.mycompany.classroomflow.ui;
}
