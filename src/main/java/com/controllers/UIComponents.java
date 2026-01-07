package com.controllers;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.control.ContentDisplay;

/**
 * Класс для создания повторно используемых UI-компонентов
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за создание UI-компонентов
 */
public class UIComponents {

    /**
     * Создание карточки статистики
     */
    public static VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(25, 20, 25, 20));
        card.setStyle("-fx-background-color: linear-gradient(to bottom, #2d3748, #4a5568); " +
                "-fx-background-radius: 15; " +
                "-fx-border-color: " + color + "; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 15; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 5);");
        card.setPrefWidth(220);
        card.setPrefHeight(150);

        // Иконка
        HBox iconBox = new HBox();
        iconBox.setAlignment(Pos.CENTER);

        Circle iconCircle = new Circle(30);
        iconCircle.setFill(Color.web(color + "20"));
        iconCircle.setStroke(Color.web(color));
        iconCircle.setStrokeWidth(2);

        Label iconLabel = new Label();
        iconLabel.setFont(Font.font("System", 24));
        iconLabel.setTextFill(Color.WHITE);

        if (title.contains("Пациент") || title.equals("Пациенты")) {
            iconLabel.setText("👤");
        } else if (title.contains("Врач") || title.equals("Врачи")) {
            iconLabel.setText("👨‍⚕️");
        } else if (title.contains("Отделен") || title.equals("Отделения")) {
            iconLabel.setText("🏥");
        } else if (title.contains("Медицинск") || title.contains("запис") || title.equals("Медицинские записи")) {
            iconLabel.setText("📋");
        } else {
            iconLabel.setText("📊");
        }

        StackPane iconStack = new StackPane(iconCircle, iconLabel);
        iconBox.getChildren().add(iconStack);

        // Заголовок
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.WHITE);

        // Значение
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        valueLabel.setTextFill(Color.web(color));

        card.getChildren().addAll(iconBox, titleLabel, valueLabel);

        // Анимация при наведении
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: " + color + "; " +
                    "-fx-background-radius: 15; " +
                    "-fx-border-color: " + color + "; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 15; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 20, 0, 0, 8);");

            iconLabel.setTextFill(Color.WHITE);
            titleLabel.setTextFill(Color.WHITE);

            iconStack.setScaleX(1.1);
            iconStack.setScaleY(1.1);
            card.setScaleX(1.05);
            card.setScaleY(1.05);
        });

        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: linear-gradient(to bottom, #2d3748, #4a5568); " +
                    "-fx-background-radius: 15; " +
                    "-fx-border-color: " + color + "; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 15; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 5);");

            iconLabel.setTextFill(Color.WHITE);
            titleLabel.setTextFill(Color.WHITE);

            iconStack.setScaleX(1.0);
            iconStack.setScaleY(1.0);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });

        return card;
    }

    /**
     * Создание кнопки для панели инструментов
     */
    public static Button createToolButton(String text, String emoji, Runnable handler) {
        Button button = new Button(emoji + " " + text);
        button.setStyle("-fx-background-color: transparent; " +
                "-fx-text-fill: white; -fx-font-size: 12px;");
        button.setOnAction(e -> handler.run());

        button.setOnMouseEntered(e ->
                button.setStyle("-fx-background-color: #3498db; " +
                        "-fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand;"));
        button.setOnMouseExited(e ->
                button.setStyle("-fx-background-color: transparent; " +
                        "-fx-text-fill: white; -fx-font-size: 12px;"));

        return button;
    }

    /**
     * Создание навигационной кнопки
     */
    public static Button createNavButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(180);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle("-fx-background-color: transparent; " +
                "-fx-text-fill: #2c3e50; -fx-font-size: 13px;");

        button.setOnMouseEntered(e ->
                button.setStyle("-fx-background-color: #3498db; " +
                        "-fx-text-fill: white; -fx-font-size: 13px; -fx-cursor: hand;"));
        button.setOnMouseExited(e ->
                button.setStyle("-fx-background-color: transparent; " +
                        "-fx-text-fill: #2c3e50; -fx-font-size: 13px;"));

        return button;
    }

    /**
     * Создание карточки быстрого действия
     */
    public static VBox createQuickActionCard(String title, String icon, String color, Runnable action) {
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(25));
        card.setPrefSize(180, 150);

        card.setStyle("-fx-background-color: linear-gradient(to bottom, #1a202c, #2d3748); " +
                "-fx-background-radius: 12; " +
                "-fx-border-color: " + color + "; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 12; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 12, 0, 0, 6);");

        // Иконка
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("System", 36));
        iconLabel.setTextFill(Color.WHITE);

        // Текст
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setTextAlignment(TextAlignment.CENTER);
        titleLabel.setWrapText(true);

        card.getChildren().addAll(iconLabel, titleLabel);

        final Label finalTitleLabel = titleLabel;
        final Label finalIconLabel = iconLabel;

        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: " + color + "; " +
                    "-fx-background-radius: 12; " +
                    "-fx-border-color: " + color + "; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 12; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 18, 0, 0, 10);");

            finalTitleLabel.setTextFill(Color.WHITE);
            finalIconLabel.setTextFill(Color.WHITE);

            card.setScaleX(1.08);
            card.setScaleY(1.08);
            card.setTranslateY(-5);
        });

        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: linear-gradient(to bottom, #1a202c, #2d3748); " +
                    "-fx-background-radius: 12; " +
                    "-fx-border-color: " + color + "; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 12; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 12, 0, 0, 6);");

            finalTitleLabel.setTextFill(Color.WHITE);
            finalIconLabel.setTextFill(Color.WHITE);

            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setTranslateY(0);
        });

        card.setOnMouseClicked(e -> action.run());

        return card;
    }

    /**
     * Создание кнопки для отчета
     */
    public static Button createReportButton(String title, String description, Runnable handler) {
        VBox buttonContent = new VBox(5);
        buttonContent.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("System", 11));
        descLabel.setTextFill(Color.GRAY);

        buttonContent.getChildren().addAll(titleLabel, descLabel);

        Button button = new Button();
        button.setGraphic(buttonContent);
        button.setContentDisplay(ContentDisplay.LEFT);
        button.setPrefWidth(300);
        button.setPrefHeight(60);
        button.setStyle("-fx-background-color: white; -fx-border-color: #ddd; " +
                "-fx-border-width: 1; -fx-border-radius: 5;");
        button.setOnAction(e -> handler.run());

        button.setOnMouseEntered(e ->
                button.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #3498db; " +
                        "-fx-border-width: 1; -fx-border-radius: 5; -fx-cursor: hand;"));
        button.setOnMouseExited(e ->
                button.setStyle("-fx-background-color: white; -fx-border-color: #ddd; " +
                        "-fx-border-width: 1; -fx-border-radius: 5;"));

        return button;
    }
}