package com.services;

// ПРАВИЛЬНЫЕ ИМПОРТЫ:
import com.models.Patient;           // ← ДОБАВЬТЕ models.
import com.models.Doctor;           // ← ДОБАВЬТЕ models.
import com.models.MedicalRecord;    // ← ДОБАВЬТЕ models.
import com.models.Department;       // ← ДОБАВЬТЕ models.
import com.models.Gender;           // ← ДОБАВЬТЕ models.
import com.models.Severity;         // ← ДОБАВЬТЕ models.
import com.models.Specialization;   // ← ДОБАВЬТЕ models.

import com.repositories.DataRepository;  // ← ДОБАВЬТЕ repositories.

// Остальные импорты
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Класс для импорта/экспорта данных из/в CSV файлы
 */
public class DataImporter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Импорт пациентов из CSV
    public static List<Patient> importPatientsFromCSV(String filePath) throws IOException {
        List<Patient> patients = new ArrayList<>();
        List<String> lines = Files.readAllLines(Paths.get(filePath));

        if (lines.isEmpty()) return patients;

        // Пропускаем заголовок
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) continue;

            String[] fields = line.split(",", -1);

            try {
                long id = Long.parseLong(fields[0].trim());
                String firstName = fields[1].trim();
                String lastName = fields[2].trim();
                LocalDate birthDate = LocalDate.parse(fields[3].trim(), DATE_FORMATTER);
                Gender gender = Gender.valueOf(fields[4].trim().toUpperCase());
                String bloodType = fields[5].trim();
                String phone = fields[6].trim();
                String email = fields[7].trim();

                Patient patient = new Patient(id, firstName, lastName, birthDate,
                        gender, bloodType, phone, email);

                // Добавляем аллергии если есть
                if (fields.length > 8 && !fields[8].trim().isEmpty()) {
                    String[] allergies = fields[8].split(";");
                    for (String allergy : allergies) {
                        if (!allergy.trim().isEmpty()) {
                            patient.getAllergies().add(allergy.trim());
                        }
                    }
                }

                // Добавляем хронические заболевания если есть
                if (fields.length > 9 && !fields[9].trim().isEmpty()) {
                    String[] conditions = fields[9].split(";");
                    for (String condition : conditions) {
                        if (!condition.trim().isEmpty()) {
                            patient.getChronicConditions().add(condition.trim());
                        }
                    }
                }

                patients.add(patient);

            } catch (Exception e) {
                System.err.println("Ошибка при импорте пациента из строки: " + line);
                System.err.println("Ошибка: " + e.getMessage());
            }
        }

        System.out.println("Импортировано пациентов: " + patients.size());
        return patients;
    }

    // Импорт врачей из CSV
    public static List<Doctor> importDoctorsFromCSV(String filePath) throws IOException {
        List<Doctor> doctors = new ArrayList<>();
        List<String> lines = Files.readAllLines(Paths.get(filePath));

        if (lines.isEmpty()) return doctors;

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) continue;

            String[] fields = line.split(",", -1);

            try {
                long id = Long.parseLong(fields[0].trim());
                String firstName = fields[1].trim();
                String lastName = fields[2].trim();
                String email = fields[3].trim();
                Specialization specialization = Specialization.valueOf(fields[4].trim().toUpperCase());
                long departmentId = Long.parseLong(fields[5].trim());
                int yearsOfExperience = Integer.parseInt(fields[6].trim());

                Doctor doctor = new Doctor(id, firstName, lastName, email,
                        specialization, departmentId, yearsOfExperience);
                doctors.add(doctor);

            } catch (Exception e) {
                System.err.println("Ошибка при импорте врача из строки: " + line);
                System.err.println("Ошибка: " + e.getMessage());
            }
        }

        System.out.println("Импортировано врачей: " + doctors.size());
        return doctors;
    }

    // Импорт медицинских записей из CSV
    public static List<MedicalRecord> importMedicalRecordsFromCSV(String filePath) throws IOException {
        List<MedicalRecord> records = new ArrayList<>();
        List<String> lines = Files.readAllLines(Paths.get(filePath));

        if (lines.isEmpty()) return records;

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) continue;

            String[] fields = line.split(",", -1);

            try {
                long id = Long.parseLong(fields[0].trim());
                long patientId = Long.parseLong(fields[1].trim());
                long doctorId = Long.parseLong(fields[2].trim());
                String diagnosis = fields[3].trim();

                // Разделяем симптомы
                List<String> symptoms = new ArrayList<>();
                if (!fields[4].trim().isEmpty()) {
                    String[] symptomsArray = fields[4].split(";");
                    for (String symptom : symptomsArray) {
                        if (!symptom.trim().isEmpty()) {
                            symptoms.add(symptom.trim());
                        }
                    }
                }

                LocalDateTime recordDate = LocalDateTime.parse(fields[5].trim(), DATE_TIME_FORMATTER);
                Severity severity = Severity.valueOf(fields[6].trim().toUpperCase());

                MedicalRecord record = new MedicalRecord(id, patientId, doctorId, diagnosis,
                        symptoms, recordDate, severity);
                records.add(record);

            } catch (Exception e) {
                System.err.println("Ошибка при импорте записи из строки: " + line);
                System.err.println("Ошибка: " + e.getMessage());
            }
        }

        System.out.println("Импортировано медицинских записей: " + records.size());
        return records;
    }

    // Комплексный импорт всех данных
    public static void importAllData(DataRepository repository, String basePath) {
        try {
            // Очищаем текущие данные
            repository.getPatients().clear();
            repository.getDoctors().clear();
            repository.getMedicalRecords().clear();

            // Импортируем из файлов
            String patientsFile = basePath + "patients.csv";
            String doctorsFile = basePath + "doctors.csv";
            String recordsFile = basePath + "medical_records.csv";

            if (Files.exists(Paths.get(patientsFile))) {
                repository.getPatients().addAll(importPatientsFromCSV(patientsFile));
            } else {
                System.err.println("Файл не найден: " + patientsFile);
            }

            if (Files.exists(Paths.get(doctorsFile))) {
                repository.getDoctors().addAll(importDoctorsFromCSV(doctorsFile));
            } else {
                System.err.println("Файл не найден: " + doctorsFile);
            }

            if (Files.exists(Paths.get(recordsFile))) {
                repository.getMedicalRecords().addAll(importMedicalRecordsFromCSV(recordsFile));
            } else {
                System.err.println("Файл не найден: " + recordsFile);
            }

            System.out.println("Импорт завершен успешно!");

        } catch (IOException e) {
            System.err.println("Ошибка при импорте данных: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Экспорт текущих данных в CSV файлы
    public static void exportAllDataToCSV(DataRepository repository, String basePath) throws IOException {
        exportPatientsToCSV(repository, basePath + "patients_export.csv");
        exportDoctorsToCSV(repository, basePath + "doctors_export.csv");
        exportMedicalRecordsToCSV(repository, basePath + "medical_records_export.csv");
    }

    private static void exportPatientsToCSV(DataRepository repository, String filePath) throws IOException {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,FirstName,LastName,BirthDate,Gender,BloodType,Phone,Email,Allergies,ChronicConditions\n");

        for (Patient patient : repository.getPatients()) {
            csv.append(patient.getId()).append(",");
            csv.append(patient.getFirstName()).append(",");
            csv.append(patient.getLastName()).append(",");
            csv.append(patient.getDateOfBirth().format(DATE_FORMATTER)).append(",");
            csv.append(patient.getGender()).append(",");
            csv.append(patient.getBloodType()).append(",");
            csv.append(patient.getPhone()).append(",");
            csv.append(patient.getEmail()).append(",");
            csv.append(String.join(";", patient.getAllergies())).append(",");
            csv.append(String.join(";", patient.getChronicConditions())).append("\n");
        }

        Files.write(Paths.get(filePath), csv.toString().getBytes());
        System.out.println("Экспортировано пациентов: " + repository.getPatients().size());
    }

    private static void exportDoctorsToCSV(DataRepository repository, String filePath) throws IOException {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,FirstName,LastName,Email,Specialization,DepartmentId,YearsOfExperience\n");

        for (Doctor doctor : repository.getDoctors()) {
            csv.append(doctor.getId()).append(",");
            csv.append(doctor.getFirstName()).append(",");
            csv.append(doctor.getLastName()).append(",");
            csv.append(doctor.getEmail()).append(",");
            csv.append(doctor.getSpecialization()).append(",");
            csv.append(doctor.getDepartmentId()).append(",");
            csv.append(doctor.getYearsOfExperience()).append("\n");
        }

        Files.write(Paths.get(filePath), csv.toString().getBytes());
        System.out.println("Экспортировано врачей: " + repository.getDoctors().size());
    }

    private static void exportMedicalRecordsToCSV(DataRepository repository, String filePath) throws IOException {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,PatientId,DoctorId,Diagnosis,Symptoms,RecordDate,Severity\n");

        for (MedicalRecord record : repository.getMedicalRecords()) {
            csv.append(record.getId()).append(",");
            csv.append(record.getPatientId()).append(",");
            csv.append(record.getDoctorId()).append(",");
            csv.append(record.getDiagnosis()).append(",");
            csv.append(String.join(";", record.getSymptoms())).append(",");
            csv.append(record.getRecordDate().format(DATE_TIME_FORMATTER)).append(",");
            csv.append(record.getSeverity()).append("\n");
        }

        Files.write(Paths.get(filePath), csv.toString().getBytes());
        System.out.println("Экспортировано записей: " + repository.getMedicalRecords().size());
    }

    // Создание примеров CSV файлов
    public static void createSampleCSVFiles(String basePath) throws IOException {
        // Пример patients.csv
        String patientsCSV = "ID,FirstName,LastName,BirthDate,Gender,BloodType,Phone,Email,Allergies,ChronicConditions\n" +
                "1001,Анна,Кузнецова,15.05.1985,FEMALE,A+,+7-999-123-45-67,anna@email.com,Пенициллин;Арахис,Гипертония\n" +
                "1002,Петр,Васильев,22.08.1978,MALE,O+,+7-999-987-65-43,petr@email.com,Йод,Диабет\n" +
                "1003,Светлана,Морозова,10.03.1990,FEMALE,B-,+7-999-555-44-33,svetlana@email.com,,Астма\n" +
                "1004,Михаил,Соколов,05.11.1965,MALE,AB+,+7-999-111-22-33,mikhail@email.com,,\n" +
                "1005,Екатерина,Попова,30.07.1995,FEMALE,A-,+7-999-222-33-44,ekaterina@email.com,Пыльца,\n";

        Files.write(Paths.get(basePath + "patients_sample.csv"), patientsCSV.getBytes());

        // Пример doctors.csv
        String doctorsCSV = "ID,FirstName,LastName,Email,Specialization,DepartmentId,YearsOfExperience\n" +
                "101,Иван,Иванов,ivanov@hospital.com,CARDIOLOGIST,1,15\n" +
                "102,Мария,Петрова,petrova@hospital.com,NEUROLOGIST,2,12\n" +
                "103,Алексей,Сидоров,sidorov@hospital.com,PEDIATRICIAN,3,20\n" +
                "104,Елена,Смирнова,smirnova@hospital.com,SURGEON,4,18\n" +
                "105,Дмитрий,Козлов,kozlov@hospital.com,THERAPIST,5,10\n";

        Files.write(Paths.get(basePath + "doctors_sample.csv"), doctorsCSV.getBytes());

        // Пример medical_records.csv
        String recordsCSV = "ID,PatientId,DoctorId,Diagnosis,Symptoms,RecordDate,Severity\n" +
                "2001,1001,101,Гипертония 2 степени,Головная боль;Тошнота;Головокружение,15.01.2025 10:30,MEDIUM\n" +
                "2002,1002,102,Мигрень с аурой,Сильная головная боль;Тошнота;Светобоязнь,20.01.2025 09:00,HIGH\n" +
                "2003,1003,103,Острый бронхит,Кашель;Температура 38.5;Слабость,25.01.2025 14:15,MEDIUM\n" +
                "2004,1004,104,Аппендицит,Боль в правом боку;Температура 37.8;Тошнота,01.02.2025 08:45,HIGH\n" +
                "2005,1005,105,ОРВИ,Насморк;Боль в горле;Температура 37.2,05.02.2025 11:30,LOW\n";

        Files.write(Paths.get(basePath + "medical_records_sample.csv"), recordsCSV.getBytes());

        System.out.println("Созданы примеры CSV файлов в папке: " + basePath);
    }
}