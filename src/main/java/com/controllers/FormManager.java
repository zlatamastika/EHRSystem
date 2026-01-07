package com.controllers;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import com.repositories.DataRepository;
import javafx.stage.Stage;
import com.models.Gender;
import java.time.LocalDateTime;
import com.models.Patient;
import com.models.Doctor;
import com.models.MedicalRecord;
import com.models.Severity;
import com.models.Specialization;
import java.util.Arrays;
import com.models.Department;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Класс для управления формами ввода
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за формы
 */
public class FormManager {

    private final Stage primaryStage;
    private final DataRepository dataRepository;
    private final DialogManager dialogManager;

    public FormManager(Stage primaryStage, DataRepository dataRepository, DialogManager dialogManager) {
        this.primaryStage = primaryStage;
        this.dataRepository = dataRepository;
        this.dialogManager = dialogManager;
    }

    /**
     * Показать форму пациента
     */
    public void showPatientForm(Patient patientToEdit) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(patientToEdit == null ? "Добавление пациента" : "Редактирование пациента");

        VBox form = new VBox(15);
        form.setPadding(new Insets(20));
        form.setPrefWidth(400);

        Label title = new Label(patientToEdit == null ? "Новый пациент" : "Редактирование пациента");
        title.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 18));

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Имя");
        if (patientToEdit != null) firstNameField.setText(patientToEdit.getFirstName());

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Фамилия");
        if (patientToEdit != null) lastNameField.setText(patientToEdit.getLastName());

        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("Дата рождения");
        if (patientToEdit != null) dobPicker.setValue(patientToEdit.getDateOfBirth());

        ComboBox<Gender> genderCombo = new ComboBox<>();
        genderCombo.getItems().addAll(Gender.values());
        genderCombo.setPromptText("Пол");
        if (patientToEdit != null) genderCombo.setValue(patientToEdit.getGender());

        TextField bloodTypeField = new TextField();
        bloodTypeField.setPromptText("Группа крови (A+, B-, AB+, O-)");
        if (patientToEdit != null) bloodTypeField.setText(patientToEdit.getBloodType());

        TextField phoneField = new TextField();
        phoneField.setPromptText("Телефон");
        if (patientToEdit != null) phoneField.setText(patientToEdit.getPhone());

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        if (patientToEdit != null) emailField.setText(patientToEdit.getEmail());

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveButton = new Button("Сохранить");
        saveButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        saveButton.setOnAction(e -> {
            try {
                Patient patient = patientToEdit != null ? patientToEdit :
                        new Patient(System.currentTimeMillis() % 10000, "", "",
                                java.time.LocalDate.now(), Gender.MALE, "", "", "");

                patient.setFirstName(firstNameField.getText());
                patient.setLastName(lastNameField.getText());
                patient.setDateOfBirth(dobPicker.getValue());
                patient.setGender(genderCombo.getValue());
                patient.setBloodType(bloodTypeField.getText());
                patient.setPhone(phoneField.getText());
                patient.setEmail(emailField.getText());

                if (patientToEdit == null) {
                    dataRepository.addPatient(patient);
                    dialogManager.showInfo("Пациент добавлен", "Пациент успешно добавлен в систему");
                } else {
                    dataRepository.updatePatient(patient);
                    dialogManager.showInfo("Пациент обновлён", "Данные пациента успешно обновлены");
                }

                dialog.close();

            } catch (Exception ex) {
                dialogManager.showError("Ошибка сохранения", ex.getMessage());
            }
        });

        Button cancelButton = new Button("Отмена");
        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(cancelButton, saveButton);
        form.getChildren().addAll(title, firstNameField, lastNameField,
                dobPicker, genderCombo, bloodTypeField,
                phoneField, emailField, buttonBox);

        Scene scene = new Scene(form);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    /**
     * Показать форму врача
     */
    public void showDoctorForm() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Добавление нового врача");
        dialog.initOwner(primaryStage);

        VBox form = new VBox(15);
        form.setPadding(new Insets(20));
        form.setPrefWidth(450);

        Label title = new Label("Новый врач");
        title.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 18));

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Имя");

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Фамилия");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        ComboBox<Specialization> specializationCombo = new ComboBox<>();
        specializationCombo.getItems().addAll(Specialization.values());
        specializationCombo.setPromptText("Специализация");

        ComboBox<Department> departmentCombo = new ComboBox<>();
        departmentCombo.setItems(dataRepository.getDepartments());
        departmentCombo.setPromptText("Отделение");
        departmentCombo.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Department department, boolean empty) {
                super.updateItem(department, empty);
                if (empty || department == null) {
                    setText(null);
                } else {
                    setText(department.getName());
                }
            }
        });

        Spinner<Integer> experienceSpinner = new Spinner<>(0, 50, 5);
        experienceSpinner.setPrefWidth(100);
        experienceSpinner.setEditable(true);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveButton = new Button("Сохранить");
        saveButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        saveButton.setOnAction(e -> {
            if (firstNameField.getText().trim().isEmpty()) {
                dialogManager.showError("Ошибка", "Введите имя врача");
                return;
            }

            if (lastNameField.getText().trim().isEmpty()) {
                dialogManager.showError("Ошибка", "Введите фамилию врача");
                return;
            }

            if (specializationCombo.getValue() == null) {
                dialogManager.showError("Ошибка", "Выберите специализацию");
                return;
            }

            if (departmentCombo.getValue() == null) {
                dialogManager.showError("Ошибка", "Выберите отделение");
                return;
            }

            try {
                long newId = System.currentTimeMillis() % 100000;
                Doctor newDoctor = new Doctor(
                        newId,
                        firstNameField.getText(),
                        lastNameField.getText(),
                        emailField.getText().isEmpty() ? firstNameField.getText().toLowerCase() + "@hospital.com" : emailField.getText(),
                        specializationCombo.getValue(),
                        departmentCombo.getValue().getId(),
                        experienceSpinner.getValue()
                );

                dataRepository.getDoctors().add(newDoctor);
                departmentCombo.getValue().getDoctorIds().add(newId);

                dialogManager.showInfo("Успех", "Врач " + newDoctor.getFullName() + " успешно добавлен!");
                dialog.close();

            } catch (Exception ex) {
                dialogManager.showError("Ошибка сохранения", ex.getMessage());
            }
        });

        Button cancelButton = new Button("Отмена");
        cancelButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(cancelButton, saveButton);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 0, 10, 0));

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Фамилия:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Специализация:"), 0, 3);
        grid.add(specializationCombo, 1, 3);
        grid.add(new Label("Отделение:"), 0, 4);
        grid.add(departmentCombo, 1, 4);
        grid.add(new Label("Опыт (лет):"), 0, 5);
        grid.add(experienceSpinner, 1, 5);

        form.getChildren().addAll(title, grid, new Separator(), buttonBox);

        Scene scene = new Scene(form);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    /**
     * Показать форму редактирования врача
     */
    public void showEditDoctorForm(Doctor doctor) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Редактирование врача");
        dialog.initOwner(primaryStage);

        VBox form = new VBox(15);
        form.setPadding(new Insets(20));
        form.setPrefWidth(450);

        Label title = new Label("Редактирование врача: " + doctor.getFullName());
        title.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 18));

        TextField firstNameField = new TextField(doctor.getFirstName());
        TextField lastNameField = new TextField(doctor.getLastName());
        TextField emailField = new TextField(doctor.getEmail());

        ComboBox<Specialization> specializationCombo = new ComboBox<>();
        specializationCombo.getItems().addAll(Specialization.values());
        specializationCombo.setValue(doctor.getSpecialization());

        Spinner<Integer> experienceSpinner = new Spinner<>(0, 50, doctor.getYearsOfExperience());
        experienceSpinner.setPrefWidth(100);
        experienceSpinner.setEditable(true);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveButton = new Button("Сохранить изменения");
        saveButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        Button cancelButton = new Button("Отмена");
        cancelButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        saveButton.setOnAction(e -> {
            try {
                doctor.setFirstName(firstNameField.getText());
                doctor.setLastName(lastNameField.getText());
                doctor.setEmail(emailField.getText());
                doctor.setSpecialization(specializationCombo.getValue());
                doctor.setYearsOfExperience(experienceSpinner.getValue());

                dialogManager.showInfo("Успех", "Данные врача обновлены!");
                dialog.close();

            } catch (Exception ex) {
                dialogManager.showError("Ошибка сохранения", ex.getMessage());
            }
        });

        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(cancelButton, saveButton);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 0, 10, 0));

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Фамилия:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Специализация:"), 0, 3);
        grid.add(specializationCombo, 1, 3);
        grid.add(new Label("Опыт (лет):"), 0, 4);
        grid.add(experienceSpinner, 1, 4);

        form.getChildren().addAll(title, grid, new Separator(), buttonBox);

        Scene scene = new Scene(form);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    /**
     * Показать форму медицинской записи
     */
    public void showRecordForm() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Новая медицинская запись");
        dialog.initOwner(primaryStage);

        VBox form = new VBox(15);
        form.setPadding(new Insets(20));
        form.setPrefWidth(550);

        Label title = new Label("Новая медицинская запись");
        title.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 18));

        ComboBox<Patient> patientCombo = new ComboBox<>();
        patientCombo.setItems(dataRepository.getPatients());
        patientCombo.setPromptText("Выберите пациента");
        patientCombo.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Patient patient, boolean empty) {
                super.updateItem(patient, empty);
                if (empty || patient == null) {
                    setText(null);
                } else {
                    setText(patient.getFullName() + " (" + patient.getAge() + " лет)");
                }
            }
        });

        ComboBox<Doctor> doctorCombo = new ComboBox<>();
        doctorCombo.setItems(dataRepository.getDoctors());
        doctorCombo.setPromptText("Выберите врача");
        doctorCombo.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Doctor doctor, boolean empty) {
                super.updateItem(doctor, empty);
                if (empty || doctor == null) {
                    setText(null);
                } else {
                    setText(doctor.getFullName() + " - " + doctor.getSpecialization().getDescription());
                }
            }
        });

        TextField diagnosisField = new TextField();
        diagnosisField.setPromptText("Диагноз");

        TextArea symptomsArea = new TextArea();
        symptomsArea.setPromptText("Симптомы (каждый с новой строки)");
        symptomsArea.setPrefRowCount(3);

        ComboBox<Severity> severityCombo = new ComboBox<>();
        severityCombo.getItems().addAll(Severity.values());
        severityCombo.setPromptText("Тяжесть состояния");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveButton = new Button("Сохранить запись");
        saveButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        Button cancelButton = new Button("Отмена");
        cancelButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        saveButton.setOnAction(e -> {
            if (patientCombo.getValue() == null) {
                dialogManager.showError("Ошибка", "Выберите пациента");
                return;
            }

            if (doctorCombo.getValue() == null) {
                dialogManager.showError("Ошибка", "Выберите врача");
                return;
            }

            if (diagnosisField.getText().trim().isEmpty()) {
                dialogManager.showError("Ошибка", "Введите диагноз");
                return;
            }

            if (severityCombo.getValue() == null) {
                dialogManager.showError("Ошибка", "Выберите тяжесть состояния");
                return;
            }

            try {
                List<String> symptomsList = Arrays.stream(symptomsArea.getText().split("\n"))
                        .filter(s -> !s.trim().isEmpty())
                        .collect(Collectors.toList());

                long newId = System.currentTimeMillis() % 100000;
                MedicalRecord newRecord = new MedicalRecord(
                        newId,
                        patientCombo.getValue().getId(),
                        doctorCombo.getValue().getId(),
                        diagnosisField.getText(),
                        symptomsList,
                        LocalDateTime.now(),
                        severityCombo.getValue()
                );

                dataRepository.getMedicalRecords().add(newRecord);

                dialogManager.showInfo("Успех", "Медицинская запись успешно создана!\n" +
                        "Пациент: " + patientCombo.getValue().getFullName() + "\n" +
                        "Врач: " + doctorCombo.getValue().getFullName() + "\n" +
                        "Диагноз: " + diagnosisField.getText());

                dialog.close();

            } catch (Exception ex) {
                dialogManager.showError("Ошибка сохранения", ex.getMessage());
            }
        });

        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(cancelButton, saveButton);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 0, 10, 0));

        grid.add(new Label("Пациент:*"), 0, 0);
        grid.add(patientCombo, 1, 0);
        grid.add(new Label("Врач:*"), 0, 1);
        grid.add(doctorCombo, 1, 1);
        grid.add(new Label("Диагноз:*"), 0, 2);
        grid.add(diagnosisField, 1, 2);
        grid.add(new Label("Симптомы:"), 0, 3);
        grid.add(symptomsArea, 1, 3);
        grid.add(new Label("Тяжесть:*"), 0, 4);
        grid.add(severityCombo, 1, 4);

        Label requiredLabel = new Label("* - обязательные поля");
        requiredLabel.setStyle("-fx-font-size: 11px; -fx-font-style: italic; -fx-text-fill: #7f8c8d;");

        form.getChildren().addAll(title, grid, requiredLabel, new Separator(), buttonBox);

        Scene scene = new Scene(form);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
}