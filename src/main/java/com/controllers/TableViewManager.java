package com.controllers;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import com.models.Patient;
import com.models.Doctor;
import com.models.Severity;
import com.models.MedicalRecord;
import com.models.Specialization;
import com.repositories.DataRepository;
import com.models.Gender;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

/**
 * Класс для создания и управления таблицами
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за таблицы
 */
public class TableViewManager {

    private final DataRepository dataRepository;
    private final DialogManager dialogManager;

    public TableViewManager(DataRepository dataRepository, DialogManager dialogManager) {
        this.dataRepository = dataRepository;
        this.dialogManager = dialogManager;
    }

    /**
     * Показать таблицу пациентов
     */
    public void showPatientsTable(StackPane contentArea, FormManager formManager) {
        VBox patientsView = new VBox(10);
        patientsView.setPadding(new Insets(20));

        HBox header = createTableHeader("Управление пациентами",
                "+ Добавить пациента", () -> formManager.showPatientForm(null));

        TableView<Patient> tableView = createPatientsTable();

        HBox actionButtons = createPatientActionButtons(tableView, formManager);
        patientsView.getChildren().addAll(header, tableView, actionButtons);

        ScrollPane scrollPane = new ScrollPane(patientsView);
        scrollPane.setFitToWidth(true);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(scrollPane);
    }

    /**
     * Создать таблицу пациентов
     */
    private TableView<Patient> createPatientsTable() {
        TableView<Patient> tableView = new TableView<>();
        tableView.setItems(dataRepository.getPatients());

        // ID колонка
        TableColumn<Patient, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getId()));
        idCol.setPrefWidth(80);
        idCol.setCellFactory(column -> new TableCell<Patient, Long>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%04d", item));
                    setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");
                }
            }
        });

        // ФИО колонка
        TableColumn<Patient, String> nameCol = new TableColumn<>("ФИО");
        nameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFullName()));
        nameCol.setPrefWidth(200);

        // Возраст колонка
        TableColumn<Patient, Integer> ageCol = new TableColumn<>("Возраст");
        ageCol.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getAge()));
        ageCol.setPrefWidth(80);
        ageCol.setCellFactory(column -> new TableCell<Patient, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString() + " лет");
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        // Пол колонка
        TableColumn<Patient, String> genderCol = new TableColumn<>("Пол");
        genderCol.setCellValueFactory(cellData -> {
            Gender gender = cellData.getValue().getGender();
            return new SimpleStringProperty(gender != null ? gender.getDescription() : "Не указан");
        });
        genderCol.setPrefWidth(100);

        // Группа крови колонка
        TableColumn<Patient, String> bloodCol = new TableColumn<>("Группа крови");
        bloodCol.setCellValueFactory(cellData -> {
            String bloodType = cellData.getValue().getBloodType();
            return new SimpleStringProperty(bloodType != null ? bloodType : "Не указана");
        });
        bloodCol.setPrefWidth(120);

        // Телефон колонка
        TableColumn<Patient, String> phoneCol = new TableColumn<>("Телефон");
        phoneCol.setCellValueFactory(cellData -> {
            String phone = cellData.getValue().getPhone();
            return new SimpleStringProperty(phone != null ? phone : "Не указан");
        });
        phoneCol.setPrefWidth(150);
        phoneCol.setCellFactory(column -> new TableCell<Patient, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.equals("Не указан")) {
                    setText(item);
                } else {
                    String formattedPhone = item.replaceAll("(\\+\\d)(\\d{3})(\\d{3})(\\d{2})(\\d{2})", "$1 ($2) $3-$4-$5");
                    setText(formattedPhone);
                }
            }
        });

        tableView.getColumns().addAll(idCol, nameCol, ageCol, genderCol, bloodCol, phoneCol);
        return tableView;
    }

    /**
     * Показать таблицу врачей
     */
    public void showDoctorsTable(StackPane contentArea, FormManager formManager) {
        VBox doctorsView = new VBox(10);
        doctorsView.setPadding(new Insets(20));

        HBox header = createTableHeader("Список врачей",
                "+ Добавить врача", () -> formManager.showDoctorForm());

        TableView<Doctor> tableView = createDoctorsTable();

        HBox actionButtons = createDoctorActionButtons(tableView, formManager);
        doctorsView.getChildren().addAll(header, tableView, actionButtons);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(doctorsView);
    }

    /**
     * Создать таблицу врачей
     */
    private TableView<Doctor> createDoctorsTable() {
        TableView<Doctor> tableView = new TableView<>();
        tableView.setItems(dataRepository.getDoctors());

        // ID колонка
        TableColumn<Doctor, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getId()));
        idCol.setPrefWidth(80);

        // ФИО колонка
        TableColumn<Doctor, String> nameCol = new TableColumn<>("ФИО");
        nameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFullName()));
        nameCol.setPrefWidth(200);

        // Специализация колонка
        TableColumn<Doctor, String> specCol = new TableColumn<>("Специализация");
        specCol.setCellValueFactory(cellData -> {
            Specialization spec = cellData.getValue().getSpecialization();
            return new SimpleStringProperty(spec != null ? spec.getDescription() : "Не указано");
        });
        specCol.setPrefWidth(150);

        // Опыт колонка
        TableColumn<Doctor, Integer> expCol = new TableColumn<>("Опыт (лет)");
        expCol.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getYearsOfExperience()));
        expCol.setPrefWidth(100);

        // Стоимость колонка
        TableColumn<Doctor, Double> feeCol = new TableColumn<>("Стоимость приёма");
        feeCol.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getConsultationFee()));
        feeCol.setPrefWidth(150);
        feeCol.setCellFactory(column -> new TableCell<Doctor, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.0f руб.", item));
                    setStyle("-fx-alignment: CENTER-RIGHT;");
                }
            }
        });

        tableView.getColumns().addAll(idCol, nameCol, specCol, expCol, feeCol);
        return tableView;
    }

    /**
     * Показать таблицу медицинских записей
     */
    public void showMedicalRecordsTable(StackPane contentArea, FormManager formManager) {
        VBox recordsView = new VBox(10);
        recordsView.setPadding(new Insets(20));

        HBox header = createTableHeader("Медицинские записи",
                "+ Новая запись", () -> formManager.showRecordForm());

        TableView<MedicalRecord> tableView = createMedicalRecordsTable();

        HBox actionButtons = createRecordActionButtons(tableView);
        recordsView.getChildren().addAll(header, tableView, actionButtons);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(recordsView);
    }

    /**
     * Создать таблицу медицинских записей
     */
    private TableView<MedicalRecord> createMedicalRecordsTable() {
        TableView<MedicalRecord> tableView = new TableView<>();
        tableView.setItems(dataRepository.getMedicalRecords());

        // ID колонка
        TableColumn<MedicalRecord, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getId()));
        idCol.setPrefWidth(80);

        // Пациент колонка
        TableColumn<MedicalRecord, String> patientCol = new TableColumn<>("Пациент");
        patientCol.setCellValueFactory(cellData -> {
            long patientId = cellData.getValue().getPatientId();
            String patientName = dataRepository.getPatients().stream()
                    .filter(p -> p.getId() == patientId)
                    .findFirst()
                    .map(Patient::getFullName)
                    .orElse("Неизвестно");
            return new SimpleStringProperty(patientName);
        });
        patientCol.setPrefWidth(180);

        // Врач колонка
        TableColumn<MedicalRecord, String> doctorCol = new TableColumn<>("Врач");
        doctorCol.setCellValueFactory(cellData -> {
            long doctorId = cellData.getValue().getDoctorId();
            String doctorName = dataRepository.getDoctors().stream()
                    .filter(d -> d.getId() == doctorId)
                    .findFirst()
                    .map(Doctor::getFullName)
                    .orElse("Неизвестно");
            return new SimpleStringProperty(doctorName);
        });
        doctorCol.setPrefWidth(180);

        // Диагноз колонка
        TableColumn<MedicalRecord, String> diagnosisCol = new TableColumn<>("Диагноз");
        diagnosisCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDiagnosis()));
        diagnosisCol.setPrefWidth(200);

        // Тяжесть колонка
        TableColumn<MedicalRecord, String> severityCol = new TableColumn<>("Тяжесть");
        severityCol.setCellValueFactory(cellData -> {
            Severity severity = cellData.getValue().getSeverity();
            return new SimpleStringProperty(severity != null ? severity.getDescription() : "Не указана");
        });
        severityCol.setPrefWidth(100);

        tableView.getColumns().addAll(idCol, patientCol, doctorCol, diagnosisCol, severityCol);
        return tableView;
    }

    /**
     * Создать заголовок таблицы
     */
    private HBox createTableHeader(String title, String buttonText, Runnable buttonAction) {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField searchField = new TextField();
        searchField.setPromptText("Поиск...");
        searchField.setPrefWidth(250);

        Button addButton = new Button(buttonText);
        addButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        addButton.setOnAction(e -> buttonAction.run());

        header.getChildren().addAll(titleLabel, spacer, searchField, addButton);
        return header;
    }

    /**
     * Создать кнопки действий для таблицы пациентов
     */
    private HBox createPatientActionButtons(TableView<Patient> tableView, FormManager formManager) {
        HBox actionButtons = new HBox(10);

        Button editButton = new Button("Редактировать");
        editButton.setOnAction(e -> {
            Patient selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                formManager.showPatientForm(selected);
            } else {
                dialogManager.showError("Ошибка", "Выберите пациента для редактирования");
            }
        });

        Button deleteButton = new Button("Удалить");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> {
            Patient selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (dialogManager.showConfirmation("Удаление пациента",
                        "Вы уверены, что хотите удалить пациента " + selected.getFullName() + "?")) {
                    dataRepository.deletePatient(selected.getId());
                    dialogManager.showInfo("Пациент удалён", "Пациент успешно удалён из системы");
                }
            } else {
                dialogManager.showError("Ошибка", "Выберите пациента для удаления");
            }
        });

        actionButtons.getChildren().addAll(editButton, deleteButton);
        return actionButtons;
    }

    /**
     * Создать кнопки действий для таблицы врачей
     */
    private HBox createDoctorActionButtons(TableView<Doctor> tableView, FormManager formManager) {
        HBox actionBox = new HBox(10);

        Button editButton = new Button("Редактировать");
        editButton.setOnAction(e -> {
            Doctor selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                formManager.showEditDoctorForm(selected);
            } else {
                dialogManager.showError("Ошибка", "Выберите врача для редактирования");
            }
        });

        Button deleteButton = new Button("Удалить");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> {
            Doctor selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (dialogManager.showConfirmation("Удаление врача",
                        "Вы уверены, что хотите удалить врача " + selected.getFullName() + "?")) {
                    dataRepository.getDoctors().remove(selected);
                    dialogManager.showInfo("Успех", "Врач удалён");
                }
            } else {
                dialogManager.showError("Ошибка", "Выберите врача для удаления");
            }
        });

        actionBox.getChildren().addAll(editButton, deleteButton);
        return actionBox;
    }

    /**
     * Создать кнопки действий для таблицы записей
     */
    private HBox createRecordActionButtons(TableView<MedicalRecord> tableView) {
        HBox actionBox = new HBox(10);

        Button detailsButton = new Button("Подробнее");
        detailsButton.setOnAction(e -> {
            MedicalRecord selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showRecordDetails(selected);
            } else {
                dialogManager.showError("Ошибка", "Выберите запись для просмотра");
            }
        });

        Button deleteButton = new Button("Удалить");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> {
            MedicalRecord selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (dialogManager.showConfirmation("Удаление записи",
                        "Вы уверены, что хотите удалить медицинскую запись?")) {
                    dataRepository.getMedicalRecords().remove(selected);
                    dialogManager.showInfo("Успех", "Медицинская запись удалена");
                }
            } else {
                dialogManager.showError("Ошибка", "Выберите запись для удаления");
            }
        });

        actionBox.getChildren().addAll(detailsButton, deleteButton);
        return actionBox;
    }

    /**
     * Показать детали медицинской записи
     */
    private void showRecordDetails(MedicalRecord record) {
        // Поиск пациента и врача
        String patientName = dataRepository.getPatients().stream()
                .filter(p -> p.getId() == record.getPatientId())
                .findFirst()
                .map(Patient::getFullName)
                .orElse("Неизвестно");

        String doctorName = dataRepository.getDoctors().stream()
                .filter(d -> d.getId() == record.getDoctorId())
                .findFirst()
                .map(Doctor::getFullName)
                .orElse("Неизвестно");

        String detailsText = String.format(
                "Пациент: %s\n" +
                        "Врач: %s\n" +
                        "Дата и время: %s\n" +
                        "Диагноз: %s\n" +
                        "Тяжесть состояния: %s\n\n" +
                        "Симптомы:\n%s\n\n" +
                        "Оценка тяжести: %.2f",
                patientName,
                doctorName,
                record.getRecordDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                record.getDiagnosis(),
                record.getSeverity().getDescription(),
                String.join("\n", record.getSymptoms()),
                record.calculateSeverityScore()
        );

        dialogManager.showInfo("Детали медицинской записи #" + record.getId(), detailsText);
    }
}