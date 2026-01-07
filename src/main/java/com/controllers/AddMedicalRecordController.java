package com.controllers;

import com.models.Doctor;           // ← Doctor находится в пакете models
import com.models.Patient;          // ← Patient находится в пакете models
import com.models.MedicalRecord;    // ← MedicalRecord находится в пакете models
import com.models.Severity;
import com.repositories.DataRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime; // Добавьте этот импорт
import java.util.Arrays; // Добавьте этот импорт
import javafx.scene.control.*;        // для контролов
import javafx.scene.layout.*;         // для layout
import javafx.geometry.*;            // для позиционирования
import javafx.collections.*;         // для ObservableList

public class AddMedicalRecordController {

    @FXML private TextField patientField;
    @FXML private DatePicker birthDatePicker;
    @FXML private ComboBox<Doctor> doctorComboBox;
    @FXML private DatePicker visitDatePicker;
    @FXML private TextField diagnosisField;
    @FXML private TextArea treatmentField;
    @FXML private TextArea notesField;
    @FXML private ComboBox<Severity> severityComboBox; // Добавьте это поле

    private Stage dialogStage;
    private boolean okClicked = false;
    private DataRepository dataRepository;
    private ObservableList<Doctor> doctorList = FXCollections.observableArrayList();
    private ObservableList<Severity> severityList = FXCollections.observableArrayList();

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setDataRepository(DataRepository dataRepository) {
        this.dataRepository = dataRepository;
        loadDoctors();
        loadSeverities();
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    private void loadDoctors() {
        doctorList.clear();
        doctorList.addAll(dataRepository.getDoctors());
        doctorComboBox.setItems(doctorList);

        doctorComboBox.setCellFactory(param -> new ListCell<Doctor>() {
            @Override
            protected void updateItem(Doctor doctor, boolean empty) {
                super.updateItem(doctor, empty);
                if (empty || doctor == null) {
                    setText(null);
                } else {
                    setText(doctor.getFullName() + " (" + doctor.getSpecialization() + ")");
                }
            }
        });

        doctorComboBox.setButtonCell(new ListCell<Doctor>() {
            @Override
            protected void updateItem(Doctor doctor, boolean empty) {
                super.updateItem(doctor, empty);
                if (empty || doctor == null) {
                    setText(null);
                } else {
                    setText(doctor.getFullName() + " (" + doctor.getSpecialization() + ")");
                }
            }
        });
    }

    private void loadSeverities() {
        severityList.clear();
        severityList.addAll(Severity.values());
        severityComboBox.setItems(severityList);

        severityComboBox.setCellFactory(param -> new ListCell<Severity>() {
            @Override
            protected void updateItem(Severity severity, boolean empty) {
                super.updateItem(severity, empty);
                if (empty || severity == null) {
                    setText(null);
                } else {
                    setText(severity.getDescription());
                }
            }
        });

        severityComboBox.setButtonCell(new ListCell<Severity>() {
            @Override
            protected void updateItem(Severity severity, boolean empty) {
                super.updateItem(severity, empty);
                if (empty || severity == null) {
                    setText(null);
                } else {
                    setText(severity.getDescription());
                }
            }
        });
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            // Создаем запись с использованием правильного конструктора
            long id = System.currentTimeMillis() % 100000; // Генерация ID
            long patientId = findPatientIdByName(patientField.getText());

            // Если пациент не найден, можно создать нового или использовать временный ID
            if (patientId == -1) {
                patientId = System.currentTimeMillis() % 10000;
            }

            long doctorId = doctorComboBox.getValue().getId();
            String diagnosis = diagnosisField.getText();

            // Получаем симптомы из поля treatment (или создаем отдельное поле для симптомов)
            String symptomsText = treatmentField.getText();
            java.util.List<String> symptoms = Arrays.asList(symptomsText.split("\n"));

            // Преобразуем LocalDate в LocalDateTime
            LocalDate visitDate = visitDatePicker.getValue();
            LocalDateTime recordDateTime = visitDate.atTime(12, 0); // По умолчанию 12:00

            Severity severity = severityComboBox.getValue();

            // Создаем медицинскую запись
            MedicalRecord record = new MedicalRecord(
                    id,
                    patientId,
                    doctorId,
                    diagnosis,
                    symptoms,
                    recordDateTime,
                    severity
            );

            dataRepository.getMedicalRecords().add(record);
            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private long findPatientIdByName(String patientName) {
        // Ищем пациента по имени в базе данных
        for (Patient patient : dataRepository.getPatients()) {
            if (patient.getFullName().equals(patientName)) {
                return patient.getId();
            }
        }
        return -1; // Пациент не найден
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (patientField.getText() == null || patientField.getText().isEmpty()) {
            errorMessage += "ФИО пациента не заполнено!\n";
        }
        if (doctorComboBox.getValue() == null) {
            errorMessage += "Врач не выбран!\n";
        }
        if (visitDatePicker.getValue() == null) {
            errorMessage += "Дата приема не указана!\n";
        }
        if (diagnosisField.getText() == null || diagnosisField.getText().isEmpty()) {
            errorMessage += "Диагноз не указан!\n";
        }
        if (severityComboBox.getValue() == null) {
            errorMessage += "Тяжесть состояния не выбрана!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            showAlert("Пожалуйста, заполните обязательные поля", errorMessage);
            return false;
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}