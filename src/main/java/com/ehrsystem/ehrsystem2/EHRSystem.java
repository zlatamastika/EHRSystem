package com.ehrsystem.ehrsystem2;

// ИМПОРТЫ
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import com.controllers.UIComponents;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;      // ДОБАВИТЬ ЭТОТ ИМПОРТ
import javafx.scene.image.ImageView;  // ДОБАВИТЬ ЭТОТ ИМПОРТ
import com.repositories.DataRepository;
import com.controllers.DialogManager;
import com.services.DataImporter;
import com.controllers.TableViewManager;
import com.controllers.ExportManager;
import com.controllers.FormManager;
import com.models.Patient;
import com.controllers.ReportManager;
import com.services.MathematicalAnalysis;


import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.io.*;
import javafx.stage.FileChooser;
import javafx.stage.DirectoryChooser;
import java.io.File;

/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ, НАСЛЕДОВАНИЕ (от Application)
 * Главный класс приложения EHRSystem.
 * ПРИНЦИП SOLID: OPEN/CLOSED - можно расширять функциональность, добавляя новые модули.
 */

public class EHRSystem extends Application {

    private Stage primaryStage;
    private BorderPane rootLayout;
    private DataRepository dataRepository;
    private ScheduledExecutorService scheduler;
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    private Label statusLabel;
    private Label timeLabel;
    private StackPane contentArea;

    // Менеджеры для разных аспектов приложения
    private DialogManager dialogManager;
    private TableViewManager tableViewManager;
    private ReportManager reportManager;
    private FormManager formManager;
    private ExportManager exportManager;

    @Override
    public void start(Stage primaryStage) {
        System.out.println("=== НАЧАЛО ЗАПУСКА ===");

        try {
            this.primaryStage = primaryStage;
            this.primaryStage.setTitle("EHR System - Электронная медицинская карта");

            // Инициализация репозитория
            dataRepository = DataRepository.getInstance();

            // Инициализация менеджеров
            dialogManager = new DialogManager(primaryStage);
            tableViewManager = new TableViewManager(dataRepository, dialogManager);
            reportManager = new ReportManager(dataRepository);
            formManager = new FormManager(primaryStage, dataRepository, dialogManager);
            exportManager = new ExportManager(primaryStage, dataRepository, dialogManager);

            initRootLayout();
            showSplashScreen();

            System.out.println("=== ЗАПУСК УСПЕШЕН ===");

        } catch (Exception e) {
            System.err.println("=== КРИТИЧЕСКАЯ ОШИБКА ===");
            e.printStackTrace();
            dialogManager.showError("Ошибка запуска", e.toString());
        }
        primaryStage.show();
    }

    // Добавьте этот интерфейс в начало класса EHRSystem, после объявления полей
    @FunctionalInterface
    interface AnalysisFunction {
        String perform();
    }

    private void initRootLayout() {
        try {
            rootLayout = new BorderPane();
            rootLayout.setStyle("-fx-background-color: #f5f5f5;");

            rootLayout.setTop(createTopPanel());
            rootLayout.setLeft(createNavigationPanel());

            contentArea = new StackPane();
            rootLayout.setCenter(contentArea);

            rootLayout.setBottom(createStatusPanel());

            Scene scene = new Scene(rootLayout, 1200, 800);
            primaryStage.setScene(scene);
            primaryStage.setMaximized(true);

            startClock();

        } catch (Exception e) {
            dialogManager.showError("Ошибка инициализации", e.getMessage());
        }
    }

    private void showSplashScreen() {
        VBox splashScreen = new VBox(20);
        splashScreen.setAlignment(Pos.CENTER);
        splashScreen.setStyle("-fx-background-color: linear-gradient(to bottom right, #2c3e50, #4a6491);");

        ImageView logo = new ImageView();
        logo.setFitHeight(100);
        logo.setFitWidth(100);
        logo.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        Label title = new Label("EHR Система");
        title.setFont(Font.font("System", FontWeight.BOLD, 36));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        Label subtitle = new Label("Электронная медицинская карта");
        subtitle.setFont(Font.font("System", 16));
        subtitle.setTextFill(Color.LIGHTGRAY);

        ProgressBar progressBar = new ProgressBar();
        progressBar.setPrefWidth(300);
        progressBar.setStyle("-fx-accent: #e74c3c;");

        Label loadingLabel = new Label("Загрузка...");
        loadingLabel.setTextFill(Color.LIGHTGRAY);

        splashScreen.getChildren().addAll(logo, title, subtitle, progressBar, loadingLabel);

        StackPane container = new StackPane(splashScreen);
        container.setStyle("-fx-background-color: transparent;");

        contentArea.getChildren().clear();
        contentArea.getChildren().add(container);

        // Анимация загрузки
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, e -> {
                    progressBar.setProgress(0);
                    loadingLabel.setText("Инициализация системы...");
                }),
                new KeyFrame(Duration.seconds(1), e -> {
                    progressBar.setProgress(0.3);
                    loadingLabel.setText("Загрузка данных...");
                }),
                new KeyFrame(Duration.seconds(2), e -> {
                    progressBar.setProgress(0.6);
                    loadingLabel.setText("Подготовка интерфейса...");
                }),
                new KeyFrame(Duration.seconds(3), e -> {
                    progressBar.setProgress(1.0);
                    loadingLabel.setText("Запуск приложения...");
                    showDashboard();
                })
        );

        timeline.play();
    }

    private void showDashboard() {
        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(30));
        dashboard.setAlignment(Pos.TOP_CENTER);
        dashboard.setStyle("-fx-background-color: linear-gradient(to bottom, #1a202c, #2d3748);");

        // Заголовок
        HBox titleBox = new HBox(15);
        titleBox.setAlignment(Pos.CENTER);

        Label title = new Label("Медицинская информационная система");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Электронная медицинская карта");
        subtitle.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 16));
        subtitle.setTextFill(Color.web("#e2e8f0"));

        VBox titleText = new VBox(5, title, subtitle);
        titleText.setAlignment(Pos.CENTER);

        titleBox.getChildren().add(titleText);

        // Статистика
        GridPane statsGrid = createStatsGrid();
        statsGrid.setAlignment(Pos.CENTER);

        // Быстрые действия
        Label actionsTitle = new Label("Быстрые действия");
        actionsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        actionsTitle.setTextFill(Color.WHITE);
        actionsTitle.setPadding(new Insets(30, 0, 15, 0));

        GridPane actionsGrid = new GridPane();
        actionsGrid.setHgap(20);
        actionsGrid.setVgap(20);
        actionsGrid.setAlignment(Pos.CENTER);
        actionsGrid.setPadding(new Insets(20));

        // Карточки быстрых действий
        String[] actionTitles = {"Новый пациент", "Новый врач", "Медицинская запись", "Анализ данных", "Симуляция"};
        String[] actionColors = {"#3498db", "#e74c3c", "#27ae60", "#f39c12", "#9b59b6"};
        String[] actionIcons = {"👤", "👨‍⚕️", "📝", "📊", "⚙️"};
        Runnable[] actionHandlers = {
                () -> formManager.showPatientForm(null),
                () -> formManager.showDoctorForm(),
                () -> formManager.showRecordForm(),
                () -> showAnalysis(),
                () -> showSimulation()
        };

        for (int i = 0; i < actionTitles.length; i++) {
            VBox actionCard = UIComponents.createQuickActionCard(
                    actionTitles[i], actionIcons[i], actionColors[i], actionHandlers[i]);
            actionsGrid.add(actionCard, i % 3, i / 3);
        }

        dashboard.getChildren().addAll(titleBox, statsGrid, actionsTitle, actionsGrid);

        ScrollPane scrollPane = new ScrollPane(dashboard);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPadding(new Insets(10));

        contentArea.getChildren().clear();
        contentArea.getChildren().add(scrollPane);

        updateStatus("Главная панель загружена");
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");

        VBox patientsCard = UIComponents.createStatCard("Пациенты",
                String.valueOf(dataRepository.getPatients().size()), "#3498db");
        grid.add(patientsCard, 0, 0);

        VBox doctorsCard = UIComponents.createStatCard("Врачи",
                String.valueOf(dataRepository.getDoctors().size()), "#e74c3c");
        grid.add(doctorsCard, 1, 0);

        VBox departmentsCard = UIComponents.createStatCard("Отделения",
                String.valueOf(dataRepository.getDepartments().size()), "#27ae60");
        grid.add(departmentsCard, 2, 0);

        VBox recordsCard = UIComponents.createStatCard("Медицинские записи",
                String.valueOf(dataRepository.getMedicalRecords().size()), "#f39c12");
        grid.add(recordsCard, 3, 0);

        return grid;
    }

    private VBox createTopPanel() {
        VBox topPanel = new VBox();

        MenuBar menuBar = new MenuBar();
        menuBar.setStyle("-fx-background-color: #2c3e50;");

        // Меню Файл
        Menu fileMenu = new Menu("Файл");
        MenuItem exportItem = new MenuItem("Экспорт данных");
        exportItem.setOnAction(e -> exportManager.exportAllData());

        MenuItem importItem = new MenuItem("Импорт данных");
        importItem.setOnAction(e -> showImportDialog());

        MenuItem exportReportsItem = new MenuItem("Экспорт отчётов...");
        exportReportsItem.setOnAction(e -> exportManager.exportAllDataToCSV());

        MenuItem createSamplesItem = new MenuItem("Создать примеры CSV");
        createSamplesItem.setOnAction(e -> {
            // Открываем диалог выбора папки
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Выберите папку для сохранения примеров CSV");

            File selectedDirectory = directoryChooser.showDialog(primaryStage);
            if (selectedDirectory != null) {
                String path = selectedDirectory.getAbsolutePath();
                if (!path.endsWith(File.separator)) {
                    path += File.separator;
                }

                try {
                    DataImporter.createSampleCSVFiles(path);
                    dialogManager.showInfo("Файлы созданы",
                            "Примеры CSV файлов созданы в папке:\n" + path);
                } catch (IOException ex) {
                    dialogManager.showError("Ошибка создания файлов", ex.getMessage());
                }
            }
        });

        MenuItem exitItem = new MenuItem("Выход");
        exitItem.setOnAction(e -> Platform.exit());

        fileMenu.getItems().addAll(exportItem, importItem, exportReportsItem,
                new SeparatorMenuItem(), createSamplesItem,
                new SeparatorMenuItem(), exitItem);

        // Меню Вид
        Menu viewMenu = new Menu("Вид");
        ToggleGroup themeGroup = new ToggleGroup();

        RadioMenuItem lightThemeItem = new RadioMenuItem("Светлая тема");
        lightThemeItem.setToggleGroup(themeGroup);
        lightThemeItem.setSelected(true);
        lightThemeItem.setOnAction(e -> setTheme("light"));

        RadioMenuItem darkThemeItem = new RadioMenuItem("Тёмная тема");
        darkThemeItem.setToggleGroup(themeGroup);
        darkThemeItem.setOnAction(e -> setTheme("dark"));

        viewMenu.getItems().addAll(lightThemeItem, darkThemeItem);

        // Меню Справка
        Menu helpMenu = new Menu("Справка");
        MenuItem aboutItem = new MenuItem("О программе");
        aboutItem.setOnAction(e -> dialogManager.showAboutDialog());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, viewMenu, helpMenu);

        // Панель инструментов
        HBox toolbar = new HBox();
        toolbar.setStyle("-fx-background-color: #34495e; -fx-padding: 5;");
        toolbar.setSpacing(10);

        toolbar.getChildren().addAll(
                UIComponents.createToolButton("Домой", "🏠", () -> showDashboard()),
                UIComponents.createToolButton("Пациенты", "👤", () -> showPatientsTable()),
                UIComponents.createToolButton("Врачи", "👨‍⚕️", () -> showDoctorsTable()),
                UIComponents.createToolButton("Медицинские записи", "📝", () -> showMedicalRecordsTable()),
                UIComponents.createToolButton("Анализ", "📊", () -> showAnalysis())
        );

        topPanel.getChildren().addAll(menuBar, toolbar);
        return topPanel;
    }

    private void showImportDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Импорт данных из CSV");
        dialog.initOwner(primaryStage);

        VBox dialogBox = new VBox(20);
        dialogBox.setPadding(new Insets(20));

        Label title = new Label("Импорт данных из CSV файлов");
        title.setFont(Font.font("System", FontWeight.BOLD, 16));

        Label infoLabel = new Label("Выберите папку с CSV файлами");
        infoLabel.setStyle("-fx-text-fill: #7f8c8d;");

        TextField folderPathField = new TextField();
        folderPathField.setPromptText("Путь к папке с CSV файлами");
        folderPathField.setPrefWidth(400);

        Button browseButton = new Button("Обзор...");
        browseButton.setOnAction(e -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Выберите папку с CSV файлами");
            File selectedDirectory = directoryChooser.showDialog(dialog);
            if (selectedDirectory != null) {
                folderPathField.setText(selectedDirectory.getAbsolutePath());
            }
        });

        HBox pathBox = new HBox(10);
        pathBox.getChildren().addAll(folderPathField, browseButton);

        CheckBox clearDataCheck = new CheckBox("Очистить текущие данные перед импортом");
        clearDataCheck.setSelected(true);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button importButton = new Button("Импортировать");
        importButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        importButton.setOnAction(e -> {
            String path = folderPathField.getText();
            if (path.isEmpty()) {
                dialogManager.showError("Ошибка", "Укажите путь к папке с CSV файлами");
                return;
            }

            if (!path.endsWith(File.separator)) {
                path += File.separator;
            }

            if (clearDataCheck.isSelected()) {
                dataRepository.getPatients().clear();
                dataRepository.getDoctors().clear();
                dataRepository.getMedicalRecords().clear();
            }

            try {
                DataImporter.importAllData(dataRepository, path);
                dialogManager.showInfo("Импорт завершен", "Данные успешно импортированы");
                dialog.close();
                Platform.runLater(() -> showDashboard());
            } catch (Exception ex) {
                dialogManager.showError("Ошибка импорта", ex.getMessage());
            }
        });

        Button cancelButton = new Button("Отмена");
        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(cancelButton, importButton);

        dialogBox.getChildren().addAll(title, infoLabel, pathBox, clearDataCheck,
                new Separator(), buttonBox);

        Scene scene = new Scene(dialogBox);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private VBox createNavigationPanel() {
        VBox navPanel = new VBox(5);
        navPanel.setPrefWidth(200);
        navPanel.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 10;");

        Label navTitle = new Label("НАВИГАЦИЯ");
        navTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        navTitle.setTextFill(Color.web("#2c3e50"));
        navTitle.setPadding(new Insets(0, 0, 10, 0));

        String[] navItems = {
                "Главная",
                "Пациенты",
                "Врачи",
                "Медицинские записи",
                "Анализ данных",
                "Отчёты",
                "Симуляция"
        };

        for (String item : navItems) {
            Button navButton = UIComponents.createNavButton(item);
            navButton.setOnAction(e -> handleNavigation(item));
            navPanel.getChildren().add(navButton);
        }

        navPanel.getChildren().add(0, navTitle);
        return navPanel;
    }

    private HBox createStatusPanel() {
        HBox statusPanel = new HBox(10);
        statusPanel.setStyle("-fx-background-color: #2c3e50; -fx-padding: 5;");

        statusLabel = new Label("Готово");
        statusLabel.setTextFill(Color.WHITE);

        timeLabel = new Label("00:00:00");
        timeLabel.setTextFill(Color.LIGHTGRAY);

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("Пользователь: Администратор");
        userLabel.setTextFill(Color.LIGHTGRAY);

        statusPanel.getChildren().addAll(statusLabel, new Separator(), timeLabel, spacer, userLabel);
        return statusPanel;
    }

    private void handleNavigation(String item) {
        switch (item) {
            case "Главная":
                showDashboard();
                break;
            case "Пациенты":
                showPatientsTable();
                break;
            case "Врачи":
                showDoctorsTable();
                break;
            case "Медицинские записи":
                showMedicalRecordsTable();
                break;
            case "Анализ данных":
                showAnalysis();
                break;
            case "Симуляция":
                showSimulation();
                break;
            case "Отчёты":
                showReports();
                break;
            default:
                showDashboard();
        }
    }

    private void showPatientsTable() {
        tableViewManager.showPatientsTable(contentArea, formManager);
        updateStatus("Таблица пациентов загружена");
    }

    private void showDoctorsTable() {
        tableViewManager.showDoctorsTable(contentArea, formManager);
        updateStatus("Таблица врачей загружена");
    }

    private void showMedicalRecordsTable() {
        tableViewManager.showMedicalRecordsTable(contentArea, formManager);
        updateStatus("Таблица медицинских записей загружена");
    }

    private void showAnalysis() {
        VBox analysisView = new VBox(20);
        analysisView.setPadding(new Insets(20));

        Label title = new Label("Математический анализ данных");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#2c3e50"));

        VBox efficiencyBox = createAnalysisCard(
                "Анализ эффективности отделений",
                "Метод взвешенных показателей",
                () -> {
                    Map<String, Double> efficiency = MathematicalAnalysis
                            .analyzeDepartmentEfficiency(dataRepository.getDepartments());

                    StringBuilder result = new StringBuilder("Результаты анализа:\n\n");
                    efficiency.forEach((dept, score) ->
                            result.append(String.format("%s: %.1f%%\n", dept, score)));

                    result.append("\nРекомендации:\n");
                    efficiency.entrySet().stream()
                            .filter(e -> e.getValue() < 70)
                            .forEach(e -> result.append(String.format(
                                    "- Оптимизировать работу отделения %s\n", e.getKey())));

                    return result.toString();  // Теперь это корректно возвращает String
                }
        );

        VBox clusteringBox = createAnalysisCard(
                "Кластеризация пациентов",
                "Метод K-means (k=3)",
                () -> {
                    try {
                        Map<Integer, List<Patient>> clusters = MathematicalAnalysis
                                .clusterPatients(dataRepository.getPatients(), 3);

                        StringBuilder result = new StringBuilder("Результаты кластеризации:\n\n");
                        clusters.forEach((clusterId, patients) -> {
                            result.append(String.format("Кластер %d (%d пациентов):\n",
                                    clusterId, patients.size()));

                            double avgAge = patients.stream()
                                    .mapToInt(Patient::getAge)
                                    .average()
                                    .orElse(0);

                            long chronicCount = patients.stream()
                                    .filter(p -> !p.getChronicConditions().isEmpty())
                                    .count();

                            result.append(String.format("  Средний возраст: %.1f лет\n", avgAge));
                            result.append(String.format("  Пациенты с хроническими заболеваниями: %d\n\n", chronicCount));
                        });

                        result.append("Рекомендации:\n");
                        result.append("- Кластер 0: плановое наблюдение\n");
                        result.append("- Кластер 1: регулярные осмотры\n");
                        result.append("- Кластер 2: интенсивное наблюдение\n");

                        return result.toString();
                    } catch (Exception e) {
                        return "Ошибка: " + e.getMessage();
                    }
                }
        );

        VBox regressionBox = createAnalysisCard(
                "Прогнозирование нагрузки врачей",
                "Линейная регрессия",
                () -> {
                    try {
                        MathematicalAnalysis.RegressionResult result = MathematicalAnalysis
                                .analyzeDoctorWorkload(dataRepository.getDoctors());

                        return String.format(
                                "Результаты регрессионного анализа:\n\n" +
                                        "Уравнение: y = %.2f + %.2fx\n" +
                                        "Коэффициент детерминации R²: %.3f\n\n" +
                                        "Прогноз для врачей с опытом:\n" +
                                        "- 5 лет: нагрузка %.1f%%\n" +
                                        "- 10 лет: нагрузка %.1f%%\n" +
                                        "- 15 лет: нагрузка %.1f%%\n\n" +
                                        "Рекомендации:\n" +
                                        "- Равномерно распределять нагрузку\n" +
                                        "- Учитывать опыт при планировании графика",
                                result.getIntercept(), result.getSlope(), result.getRSquared(),
                                result.predict(5) * 100, result.predict(10) * 100, result.predict(15) * 100
                        );
                    } catch (Exception e) {
                        return "Ошибка: " + e.getMessage();
                    }
                }
        );

        analysisView.getChildren().addAll(title, efficiencyBox, clusteringBox, regressionBox);

        ScrollPane scrollPane = new ScrollPane(analysisView);
        scrollPane.setFitToWidth(true);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(scrollPane);
        updateStatus("Модуль анализа данных загружен");
    }

    private void showSimulation() {
        VBox simulationView = new VBox(20);
        simulationView.setPadding(new Insets(20));

        Label title = new Label("Имитационное моделирование работы больницы");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#2c3e50"));

        VBox paramsBox = new VBox(10);
        paramsBox.setPadding(new Insets(15));
        paramsBox.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label paramsTitle = new Label("Параметры симуляции");
        paramsTitle.setFont(Font.font("System", FontWeight.BOLD, 16));

        HBox patientsParam = new HBox(10);
        patientsParam.setAlignment(Pos.CENTER_LEFT);
        Label patientsLabel = new Label("Количество пациентов за день:");
        Spinner<Integer> patientsSpinner = new Spinner<>(10, 500, 100, 10);
        patientsSpinner.setPrefWidth(100);
        patientsParam.getChildren().addAll(patientsLabel, patientsSpinner);

        HBox doctorsParam = new HBox(10);
        doctorsParam.setAlignment(Pos.CENTER_LEFT);
        Label doctorsLabel = new Label("Количество врачей:");
        Spinner<Integer> doctorsSpinner = new Spinner<>(1, 50, 10, 1);
        doctorsSpinner.setPrefWidth(100);
        doctorsParam.getChildren().addAll(doctorsLabel, doctorsSpinner);

        VBox resultsBox = new VBox(10);
        resultsBox.setPadding(new Insets(15));
        resultsBox.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label resultsTitle = new Label("Результаты симуляции");
        resultsTitle.setFont(Font.font("System", FontWeight.BOLD, 16));

        Label waitingTimeLabel = new Label("Среднее время ожидания: -- мин");
        Label utilizationLabel = new Label("Загрузка врачей: --%");
        Label satisfactionLabel = new Label("Удовлетворённость пациентов: --%");

        Button runButton = new Button("Запустить симуляцию");
        runButton.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 10 20;");
        runButton.setOnAction(e -> {
            runButton.setDisable(true);
            waitingTimeLabel.setText("Среднее время ожидания: вычисляется...");
            utilizationLabel.setText("Загрузка врачей: вычисляется...");
            satisfactionLabel.setText("Удовлетворённость пациентов: вычисляется...");

            new Thread(() -> {
                try {
                    MathematicalAnalysis.SimulationResult result = MathematicalAnalysis
                            .simulateHospitalDay(patientsSpinner.getValue(), doctorsSpinner.getValue());

                    Platform.runLater(() -> {
                        waitingTimeLabel.setText(String.format(
                                "Среднее время ожидания: %.1f мин", result.getAverageWaitingTime()));
                        utilizationLabel.setText(String.format(
                                "Загрузка врачей: %.1f%%", result.getDoctorUtilization()));
                        satisfactionLabel.setText(String.format(
                                "Удовлетворённость пациентов: %.1f%%", result.getPatientSatisfaction()));
                        runButton.setDisable(false);

                        showSimulationRecommendations(result);
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        dialogManager.showError("Ошибка симуляции", ex.getMessage());
                        runButton.setDisable(false);
                    });
                }
            }).start();
        });

        paramsBox.getChildren().addAll(paramsTitle, patientsParam, doctorsParam);
        resultsBox.getChildren().addAll(resultsTitle, waitingTimeLabel, utilizationLabel, satisfactionLabel);

        simulationView.getChildren().addAll(title, paramsBox, runButton, resultsBox);

        ScrollPane scrollPane = new ScrollPane(simulationView);
        scrollPane.setFitToWidth(true);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(scrollPane);
        updateStatus("Модуль имитационного моделирования загружен");
    }

    private void showReports() {
        VBox reportsView = new VBox(20);
        reportsView.setPadding(new Insets(20));

        Label title = new Label("Отчёты и управление данными");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));

        Button patientReportBtn = UIComponents.createReportButton("Отчёт по пациентам",
                "Генерация статистического отчёта по пациентам", () -> generatePatientReport());

        Button doctorReportBtn = UIComponents.createReportButton("Отчёт по врачам",
                "Анализ эффективности работы врачей", () -> generateDoctorReport());

        Button recordsReportBtn = UIComponents.createReportButton("Отчёт по медицинским записям",
                "Статистика по медицинским записям", () -> generateMedicalRecordsReport());

        Button exportAllBtn = UIComponents.createReportButton("Экспорт всех данных",
                "Экспорт всех данных в CSV формат", () -> exportManager.exportAllDataToCSV());

        Button importCSVBtn = UIComponents.createReportButton("Импорт из CSV",
                "Загрузить данные из CSV файлов", this::showImportDialog);

        Button sampleButton = UIComponents.createReportButton("Создать примеры CSV",
                "Создать примеры CSV файлов для импорта", () -> {
                    DirectoryChooser directoryChooser = new DirectoryChooser();
                    directoryChooser.setTitle("Выберите папку для сохранения примеров CSV");

                    File selectedDirectory = directoryChooser.showDialog(primaryStage);
                    if (selectedDirectory != null) {
                        String path = selectedDirectory.getAbsolutePath();
                        if (!path.endsWith(File.separator)) {
                            path += File.separator;
                        }

                        try {
                            DataImporter.createSampleCSVFiles(path);
                            dialogManager.showInfo("Файлы созданы",
                                    "Примеры CSV файлов созданы в папке:\n" + path);
                        } catch (IOException ex) {
                            dialogManager.showError("Ошибка создания файлов", ex.getMessage());
                        }
                    }
                });

        reportsView.getChildren().addAll(title, patientReportBtn, doctorReportBtn,
                recordsReportBtn, new Separator(), exportAllBtn, importCSVBtn, sampleButton);

        ScrollPane scrollPane = new ScrollPane(reportsView);
        scrollPane.setFitToWidth(true);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(scrollPane);
        updateStatus("Модуль управления данными загружен");
    }

    private VBox createAnalysisCard(String title, String method, AnalysisFunction analysisFunc) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                "-fx-border-color: #3498db; -fx-border-width: 1; " +
                "-fx-border-radius: 10;");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        Label methodLabel = new Label("Метод: " + method);
        methodLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        methodLabel.setTextFill(Color.web("#7f8c8d"));

        TextArea resultArea = new TextArea();
        resultArea.setPrefHeight(200);
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setStyle("-fx-control-inner-background: #f8f9fa;");

        Button analyzeButton = new Button("Выполнить анализ");
        analyzeButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        analyzeButton.setOnAction(e -> {
            resultArea.setText("Выполняется анализ...");

            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    // Теперь правильно вызываем метод через analysisFunc
                    String result = analysisFunc.perform();
                    Platform.runLater(() -> resultArea.setText(result));
                } catch (Exception ex) {
                    Platform.runLater(() ->
                            resultArea.setText("Ошибка при выполнении анализа: " + ex.getMessage()));
                }
            }).start();
        });

        card.getChildren().addAll(titleLabel, methodLabel, resultArea, analyzeButton);
        return card;
    }

    private void generatePatientReport() {
        String report = reportManager.generatePatientReport();
        dialogManager.showReportDialog("Отчёт по пациентам", report);
    }

    private void generateDoctorReport() {
        String report = reportManager.generateDoctorReport();
        dialogManager.showReportDialog("Отчёт по врачам", report);
    }

    private void generateMedicalRecordsReport() {
        String report = reportManager.generateMedicalRecordsReport();
        dialogManager.showReportDialog("Отчёт по медицинским записям", report);
    }

    private void showSimulationRecommendations(MathematicalAnalysis.SimulationResult result) {
        StringBuilder recommendations = new StringBuilder("Рекомендации по результатам симуляции:\n\n");

        if (result.getAverageWaitingTime() > 30) {
            recommendations.append("❌ Среднее время ожидания превышает норму (30 мин)\n");
            recommendations.append("   → Увеличить количество врачей\n");
            recommendations.append("   → Оптимизировать расписание приёмов\n\n");
        } else {
            recommendations.append("✅ Время ожидания в пределах нормы\n\n");
        }

        if (result.getDoctorUtilization() > 85) {
            recommendations.append("❌ Высокая загрузка врачей (>85%)\n");
            recommendations.append("   → Нанять дополнительных врачей\n");
            recommendations.append("   → Перераспределить нагрузку\n\n");
        } else if (result.getDoctorUtilization() < 60) {
            recommendations.append("⚠️  Низкая загрузка врачей (<60%)\n");
            recommendations.append("   → Оптимизировать график работы\n");
            recommendations.append("   → Рассмотреть сокращение штата\n\n");
        } else {
            recommendations.append("✅ Загрузка врачей оптимальна\n\n");
        }

        if (result.getPatientSatisfaction() < 70) {
            recommendations.append("❌ Низкая удовлетворённость пациентов (<70%)\n");
            recommendations.append("   → Улучшить сервис\n");
            recommendations.append("   → Сократить время ожидания\n");
            recommendations.append("   → Повысить качество обслуживания\n");
        } else {
            recommendations.append("✅ Удовлетворённость пациентов на хорошем уровне\n");
        }

        dialogManager.showInfo("Рекомендации по симуляции", recommendations.toString());
    }

    private void setTheme(String theme) {
        switch(theme) {
            case "light":
                rootLayout.setStyle("-fx-background-color: #f5f5f5;");
                updateStatus("Установлена светлая тема");
                break;
            case "dark":
                rootLayout.setStyle("-fx-background-color: #2c3e50;");
                updateStatus("Установлена тёмная тема");
                break;
            case "blue":
                rootLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #3498db, #2980b9);");
                updateStatus("Установлена синяя тема");
                break;
        }
    }

    private void startClock() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            Platform.runLater(() -> {
                timeLabel.setText(LocalDateTime.now().format(timeFormatter));
            });
        }, 0, 1, TimeUnit.SECONDS);
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    public static void main(String[] args) {
        Application.launch(EHRSystem.class, args);
    }

    @Override
    public void stop() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
}