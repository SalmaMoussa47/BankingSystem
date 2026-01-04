module com.bankingsystem {
    requires transitive javafx.controls;
    requires transitive javafx.fxml;
    requires transitive javafx.graphics;
    requires org.mongodb.driver.sync.client;
    requires org.mongodb.driver.core;
    requires org.mongodb.bson;
    requires jbcrypt;
    requires java.desktop;

    opens com.bankingsystem to javafx.fxml, javafx.graphics;
    opens com.bankingsystem.controller to javafx.fxml, javafx.base;
    opens com.bankingsystem.model.user to javafx.base;
    opens com.bankingsystem.model.account to javafx.base;
    opens com.bankingsystem.model.transaction to javafx.base;
    opens com.bankingsystem.model.loan to javafx.base;
    opens com.bankingsystem.model.card to javafx.base;
    opens com.bankingsystem.model.common to javafx.base;
    opens com.bankingsystem.model.support to javafx.base;

    exports com.bankingsystem;
    exports com.bankingsystem.controller;
    exports com.bankingsystem.model.user;
    exports com.bankingsystem.model.account;
    exports com.bankingsystem.model.transaction;
    exports com.bankingsystem.model.loan;
    exports com.bankingsystem.model.card;
    exports com.bankingsystem.model.common;
    exports com.bankingsystem.model.support;
    exports com.bankingsystem.service;
    exports com.bankingsystem.dao;
    exports com.bankingsystem.config;
}
