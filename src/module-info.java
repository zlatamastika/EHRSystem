// module-info.java должен быть в корне src/ (не в подпапках!)
module com.ehrsystem.ehrsystem2 {
    requires javafx.controls;
    requires javafx.fxml;

    // Экспортируем пакеты
    exports com.models;
    exports com.repositories;
    exports com.services;
    exports com.controllers;
    exports com.ehrsystem.ehrsystem2;

    // Открываем для рефлексии (если используете FXML)
    opens controllers to javafx.fxml;
    opens models to javafx.base;
}