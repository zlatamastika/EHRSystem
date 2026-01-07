package com.repositories;


import com.models.Patient;
import com.models.Doctor;
import com.models.MedicalRecord;
import com.models.Department;
import com.models.Gender;
import com.models.Severity;
import com.models.Specialization;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.*;         // для ObservableList

/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ, SINGLETON PATTERN
 * Класс DataRepository управляет всеми данными приложения.
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за хранение и управление данными.
 */
public class DataRepository {
    private final ObservableList<Patient> patients = FXCollections.observableArrayList();
    private final ObservableList<Doctor> doctors = FXCollections.observableArrayList();
    private final ObservableList<Department> departments = FXCollections.observableArrayList();
    private final ObservableList<MedicalRecord> medicalRecords = FXCollections.observableArrayList();

    private static DataRepository instance;

    /**
     * ПРИНЦИП SOLID: SINGLETON PATTERN
     * Приватный конструктор для обеспечения единственного экземпляра.
     */
    private DataRepository() {
        initializeTestData();
    }

    /**
     * ПРИНЦИП SOLID: SINGLETON PATTERN
     * Метод для получения единственного экземпляра репозитория.
     */
    public static synchronized DataRepository getInstance() {
        if (instance == null) {
            instance = new DataRepository();
        }
        return instance;
    }

    /**
     * Инициализация тестовыми данными для демонстрации работы приложения.
     */
    private void initializeTestData() {
        departments.addAll(
                new Department(1, "Кардиология", "Корпус А, 3 этаж", 50),
                new Department(2, "Неврология", "Корпус Б, 2 этаж", 40),
                new Department(3, "Педиатрия", "Корпус В, 1 этаж", 60)
        );

        doctors.addAll(
                new Doctor(101, "Иван", "Иванов", "ivanov@hospital.com",
                        Specialization.CARDIOLOGIST, 1, 10),
                new Doctor(102, "Мария", "Петрова", "petrova@hospital.com",
                        Specialization.NEUROLOGIST, 2, 8),
                new Doctor(103, "Алексей", "Сидоров", "sidorov@hospital.com",
                        Specialization.PEDIATRICIAN, 3, 12)
        );

        patients.addAll(
                new Patient(1001, "Анна", "Кузнецова", LocalDate.of(1985, 5, 15),
                        Gender.FEMALE, "A+", "+7-999-123-45-67", "anna@email.com"),
                new Patient(1002, "Петр", "Васильев", LocalDate.of(1978, 8, 22),
                        Gender.MALE, "O+", "+7-999-987-65-43", "petr@email.com"),
                new Patient(1003, "Светлана", "Морозова", LocalDate.of(1990, 3, 10),
                        Gender.FEMALE, "B-", "+7-999-555-44-33", "svetlana@email.com")
        );

        medicalRecords.addAll(
                new MedicalRecord(2001, 1001, 101, "Гипертония",
                        Arrays.asList("Головная боль", "Тошнота"),
                        LocalDateTime.of(2024, 1, 15, 10, 30), Severity.MEDIUM),
                new MedicalRecord(2002, 1002, 102, "Мигрень",
                        Arrays.asList("Сильная головная боль"),
                        LocalDateTime.of(2024, 1, 20, 9, 0), Severity.MEDIUM)
        );
    }

    public ObservableList<Patient> getPatients() { return patients; }
    public ObservableList<Doctor> getDoctors() { return doctors; }
    public ObservableList<Department> getDepartments() { return departments; }
    public ObservableList<MedicalRecord> getMedicalRecords() { return medicalRecords; }

    public void addPatient(Patient patient) {
        patients.add(patient);
    }

    public void updatePatient(Patient patient) {
        int index = findPatientIndex(patient.getId());
        if (index != -1) {
            patients.set(index, patient);
        }
    }

    public void deletePatient(long id) {
        /**
         * ИСПОЛЬЗОВАНИЕ Stream API:
         * Удаление пациента по ID с использованием removeIf
         */
        patients.removeIf(p -> p.getId() == id);
    }

    private int findPatientIndex(long id) {
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }
}