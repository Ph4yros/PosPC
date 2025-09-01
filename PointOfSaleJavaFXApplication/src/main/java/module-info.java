module com.pos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.apache.pdfbox;
    requires org.controlsfx.controls;
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;
    requires org.apache.logging.log4j;
    requires org.apache.logging.log4j.core;
    requires java.desktop;
    requires com.zaxxer.hikari;

    opens pos.app to javafx.fxml;
    opens pos.controller to javafx.fxml;
    opens pos.model to javafx.base, javafx.fxml;

    exports pos.app;
    exports pos.controller;
    exports pos.model;
    exports pos.dao;
}
