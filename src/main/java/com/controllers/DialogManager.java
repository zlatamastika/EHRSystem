package com.controllers;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.Optional;

/**
 * Класс для управления диалоговыми окнами
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за диалоги
 */
public class DialogManager {

    private final Stage primaryStage;

    public DialogManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    /**
     * Показать информационное сообщение
     */
    public void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Показать сообщение об ошибке
     */
    public void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Показать диалог подтверждения
     */
    public boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        ButtonType yesButton = new ButtonType("Да", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("Нет", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yesButton;
    }

    /**
     * Показать диалог с отчетом
     */
    public void showReportDialog(String title, String content) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(title);
        dialog.initOwner(primaryStage);

        VBox dialogBox = new VBox(10);
        dialogBox.setPadding(new Insets(20));

        TextArea reportArea = new TextArea(content);
        reportArea.setEditable(false);
        reportArea.setWrapText(true);
        reportArea.setPrefSize(600, 400);

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Button exportCsvButton = new Button("Экспорт в CSV");
        exportCsvButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        exportCsvButton.setOnAction(e -> {
            // Здесь будет логика экспорта
            showInfo("Экспорт", "Функция экспорта CSV");
            dialog.close();
        });

        Button exportTxtButton = new Button("Экспорт в TXT");
        exportTxtButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        exportTxtButton.setOnAction(e -> {
            showInfo("Экспорт", "Функция экспорта TXT");
            dialog.close();
        });

        Button closeButton = new Button("Закрыть");
        closeButton.setOnAction(e -> dialog.close());

        buttons.getChildren().addAll(exportCsvButton, exportTxtButton, closeButton);
        dialogBox.getChildren().addAll(reportArea, buttons);

        Scene scene = new Scene(dialogBox);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    /**
     * Показать диалог "О программе"
     */
    public void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("EHR System - Электронная медицинская карта");
        alert.setContentText("Версия: 1.0\n" +
                "Разработчик: Деденев Михаил Алексеевич\n" +
                "© 2025 Медицинская информационная система\n\n" +
                "Система предназначена для управления медицинскими данными,\n" +
                "анализа статистики и моделирования работы медицинских учреждений.");

        alert.getDialogPane().setPrefSize(400, 250);
        alert.showAndWait();
    }
}