module com.contactmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.contactmanager.model to javafx.base;
    opens com.contactmanager.controller to javafx.fxml;
    exports com.contactmanager;
    exports com.contactmanager.controller;
    exports com.contactmanager.service;
    exports com.contactmanager.dao;
    exports com.contactmanager.model;
}
