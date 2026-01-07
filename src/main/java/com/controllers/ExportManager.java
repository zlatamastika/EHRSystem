package com.controllers;

import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.*;
import com.models.Patient;
import com.models.Doctor;
import com.models.MedicalRecord;
import com.services.DataImporter;
import com.repositories.DataRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Класс для управления экспортом данных
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за экспорт
 */
public class ExportManager {

    private final Stage primaryStage;
    private final DataRepository dataRepository;
    private final DialogManager dialogManager;

    public ExportManager(Stage primaryStage, DataRepository dataRepository, DialogManager dialogManager) {
        this.primaryStage = primaryStage;
        this.dataRepository = dataRepository;
        this.dialogManager = dialogManager;
    }

    /**
     * Экспорт всех данных в CSV
     */
    public void exportAllDataToCSV() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Выберите папку для сохранения CSV файлов");

        File selectedDirectory = directoryChooser.showDialog(primaryStage);
        if (selectedDirectory != null) {
            String path = selectedDirectory.getAbsolutePath();
            if (!path.endsWith(File.separator)) {
                path += File.separator;
            }

            try {
                DataImporter.exportAllDataToCSV(dataRepository, path);
                dialogManager.showInfo("Экспорт завершен",
                        "Данные успешно экспортированы в CSV файлы:\n" +
                                path + "patients_export.csv\n" +
                                path + "doctors_export.csv\n" +
                                path + "medical_records_export.csv");
            } catch (IOException e) {
                dialogManager.showError("Ошибка экспорта", e.getMessage());
            }
        }
    }

    /**
     * Экспорт данных в файл
     */
    private void exportToFile(String content, String fileName, String fileType) {
        FileChooser fileChooser = new FileChooser();

        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
                fileType + " files (*." + fileType.toLowerCase() + ")", "*." + fileType.toLowerCase());
        fileChooser.getExtensionFilters().add(extFilter);

        fileChooser.setInitialFileName(fileName + "_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "." + fileType.toLowerCase());

        File file = fileChooser.showSaveDialog(primaryStage);

        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(content);
                dialogManager.showInfo("Экспорт успешен", "Данные экспортированы в файл:\n" + file.getAbsolutePath());
            } catch (IOException e) {
                dialogManager.showError("Ошибка экспорта", "Не удалось сохранить файл:\n" + e.getMessage());
            }
        }
    }

    /**
     * Экспорт данных о пациентах
     */
    public void exportPatientsToFile() {
        StringBuilder content = new StringBuilder();
        content.append("ОТЧЁТ ПО ПАЦИЕНТАМ\n");
        content.append("Дата генерации: ").append(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))).append("\n\n");

        content.append("№,ID,ФИО,Возраст,Пол,Группа крови,Телефон,Email,Дата регистрации\n");

        int index = 1;
        for (Patient patient : dataRepository.getPatients()) {
            content.append(String.format("%d,%d,%s,%d,%s,%s,%s,%s,%s\n",
                    index++,
                    patient.getId(),
                    patient.getFullName(),
                    patient.getAge(),
                    patient.getGender().getDescription(),
                    patient.getBloodType(),
                    patient.getPhone(),
                    patient.getEmail(),
                    patient.getRegistrationDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            ));
        }

        exportToFile(content.toString(), "patients_report", "csv");
    }

    /**
     * Экспорт данных о врачах
     */
    public void exportDoctorsToFile() {
        StringBuilder content = new StringBuilder();
        content.append("ОТЧЁТ ПО ВРАЧАМ\n");
        content.append("Дата генерации: ").append(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))).append("\n\n");

        content.append("№,ID,ФИО,Специализация,Email,Опыт (лет),Стоимость приёма\n");

        int index = 1;
        for (Doctor doctor : dataRepository.getDoctors()) {
            content.append(String.format("%d,%d,%s,%s,%s,%d,%.0f\n",
                    index++,
                    doctor.getId(),
                    doctor.getFullName(),
                    doctor.getSpecialization().getDescription(),
                    doctor.getEmail(),
                    doctor.getYearsOfExperience(),
                    doctor.getConsultationFee()
            ));
        }

        exportToFile(content.toString(), "doctors_report", "csv");
    }

    /**
     * Экспорт медицинских записей
     */
    public void exportMedicalRecordsToFile() {
        StringBuilder content = new StringBuilder();
        content.append("ОТЧЁТ ПО МЕДИЦИНСКИМ ЗАПИСЯМ\n");
        content.append("Дата генерации: ").append(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))).append("\n\n");

        content.append("№,ID,ID пациента,Пациент,ID врача,Врач,Диагноз,Тяжесть,Дата записи,Кол-во симптомов\n");

        int index = 1;
        for (MedicalRecord record : dataRepository.getMedicalRecords()) {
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

            content.append(String.format("%d,%d,%d,%s,%d,%s,%s,%s,%s,%d\n",
                    index++,
                    record.getId(),
                    record.getPatientId(),
                    patientName,
                    record.getDoctorId(),
                    doctorName,
                    record.getDiagnosis(),
                    record.getSeverity().getDescription(),
                    record.getRecordDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                    record.getSymptoms().size()
            ));
        }

        exportToFile(content.toString(), "medical_records_report", "csv");
    }

    /**
     * Экспорт всех данных
     */
    public void exportAllData() {
        // Реализация диалога выбора данных для экспорта
        // (можно добавить позже по необходимости)
        exportPatientsToFile();
        exportDoctorsToFile();
        exportMedicalRecordsToFile();
    }
}