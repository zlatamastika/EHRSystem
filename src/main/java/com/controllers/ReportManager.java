package com.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import com.models.Gender;
import com.models.Patient;
import com.models.Specialization;
import com.models.Doctor;
import com.models.Severity;
import com.models.MedicalRecord;
import com.repositories.DataRepository;
import java.util.stream.Collectors;

/**
 * Класс для генерации отчетов
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за отчеты
 */
public class ReportManager {

    private final DataRepository dataRepository;

    public ReportManager(DataRepository dataRepository) {
        this.dataRepository = dataRepository;
    }

    /**
     * Создать отчет по пациентам
     */
    public String generatePatientReport() {
        StringBuilder report = new StringBuilder();
        report.append("ОТЧЁТ ПО ПАЦИЕНТАМ\n");
        report.append("Дата генерации: ").append(LocalDate.now()).append("\n\n");

        report.append("Общая статистика:\n");
        report.append("Всего пациентов: ").append(dataRepository.getPatients().size()).append("\n");

        long maleCount = dataRepository.getPatients().stream()
                .filter(p -> p.getGender() == Gender.MALE).count();
        long femaleCount = dataRepository.getPatients().stream()
                .filter(p -> p.getGender() == Gender.FEMALE).count();

        report.append("Мужчины: ").append(maleCount).append("\n");
        report.append("Женщины: ").append(femaleCount).append("\n");

        double avgAge = dataRepository.getPatients().stream()
                .mapToInt(Patient::getAge)
                .average()
                .orElse(0);
        report.append(String.format("Средний возраст: %.1f лет\n\n", avgAge));

        report.append("Распределение по группам крови:\n");
        Map<String, Long> bloodTypeDistribution = dataRepository.getPatients().stream()
                .collect(Collectors.groupingBy(Patient::getBloodType, Collectors.counting()));

        bloodTypeDistribution.forEach((bloodType, count) ->
                report.append(bloodType).append(": ").append(count).append(" пациентов\n"));

        report.append("\nСписок пациентов:\n");
        report.append("--------------------------------------------------\n");
        for (Patient patient : dataRepository.getPatients()) {
            report.append(String.format("%s (%d лет, %s, %s)\n",
                    patient.getFullName(),
                    patient.getAge(),
                    patient.getGender().getDescription(),
                    patient.getBloodType()));
        }

        return report.toString();
    }

    /**
     * Создать отчет по врачам
     */
    public String generateDoctorReport() {
        StringBuilder report = new StringBuilder();
        report.append("ОТЧЁТ ПО ВРАЧАМ\n");
        report.append("Дата генерации: ").append(LocalDate.now()).append("\n\n");

        report.append("Всего врачей: ").append(dataRepository.getDoctors().size()).append("\n\n");

        report.append("Распределение по специализациям:\n");
        Map<Specialization, Long> specDistribution = dataRepository.getDoctors().stream()
                .collect(Collectors.groupingBy(Doctor::getSpecialization, Collectors.counting()));

        specDistribution.forEach((spec, count) ->
                report.append(spec.getDescription()).append(": ").append(count).append(" врачей\n"));

        report.append("\nСредний опыт работы: ");
        double avgExperience = dataRepository.getDoctors().stream()
                .mapToInt(Doctor::getYearsOfExperience)
                .average()
                .orElse(0);
        report.append(String.format("%.1f лет\n", avgExperience));

        report.append("\nОбщая стоимость приёмов в день (оценка): ");
        double totalFee = dataRepository.getDoctors().stream()
                .mapToDouble(Doctor::getConsultationFee)
                .sum() * 5;
        report.append(String.format("%,.0f руб.\n", totalFee));

        report.append("\nСписок врачей:\n");
        report.append("--------------------------------------------------\n");
        for (Doctor doctor : dataRepository.getDoctors()) {
            report.append(String.format("%s - %s (опыт: %d лет, стоимость: %,.0f руб.)\n",
                    doctor.getFullName(),
                    doctor.getSpecialization().getDescription(),
                    doctor.getYearsOfExperience(),
                    doctor.getConsultationFee()));
        }

        return report.toString();
    }

    /**
     * Создать отчет по медицинским записям
     */
    public String generateMedicalRecordsReport() {
        StringBuilder report = new StringBuilder();
        report.append("ОТЧЁТ ПО МЕДИЦИНСКИМ ЗАПИСЯМ\n");
        report.append("Дата генерации: ").append(LocalDate.now()).append("\n\n");

        report.append("Всего записей: ").append(dataRepository.getMedicalRecords().size()).append("\n\n");

        report.append("Распределение по тяжести:\n");
        Map<Severity, Long> severityDistribution = dataRepository.getMedicalRecords().stream()
                .collect(Collectors.groupingBy(MedicalRecord::getSeverity, Collectors.counting()));

        severityDistribution.forEach((severity, count) ->
                report.append(severity.getDescription()).append(": ").append(count).append(" записей\n"));

        report.append("\nПоследние 10 записей:\n");
        report.append("--------------------------------------------------\n");

        dataRepository.getMedicalRecords().stream()
                .sorted((r1, r2) -> r2.getRecordDate().compareTo(r1.getRecordDate()))
                .limit(10)
                .forEach(record -> {
                    String patientName = dataRepository.getPatients().stream()
                            .filter(p -> p.getId() == record.getPatientId())
                            .findFirst()
                            .map(Patient::getFullName)
                            .orElse("Неизвестно");

                    report.append(String.format("%s - %s (тяжесть: %s)\n",
                            record.getRecordDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                            patientName,
                            record.getSeverity().getDescription()));
                });

        return report.toString();
    }
}