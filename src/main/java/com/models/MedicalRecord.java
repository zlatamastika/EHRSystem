package com.models;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDateTime;
import java.util.List;
import javafx.scene.control.*;        // для контролов
import javafx.scene.layout.*;         // для layout
import javafx.geometry.*;            // для позиционирования
import javafx.collections.*;         // для ObservableList
/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
 * Класс MedicalRecord представляет медицинскую запись.
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за данные медицинской записи.
 */
public class MedicalRecord {
    private final LongProperty id = new SimpleLongProperty();
    private final LongProperty patientId = new SimpleLongProperty();
    private final LongProperty doctorId = new SimpleLongProperty();
    private final StringProperty diagnosis = new SimpleStringProperty();
    private final ObservableList<String> symptoms = FXCollections.observableArrayList();
    private final ObjectProperty<LocalDateTime> recordDate = new SimpleObjectProperty<>();
    private final ObjectProperty<Severity> severity = new SimpleObjectProperty<>();

    public MedicalRecord(long id, long patientId, long doctorId, String diagnosis,
                         List<String> symptoms, LocalDateTime recordDate, Severity severity) {
        setId(id);
        setPatientId(patientId);
        setDoctorId(doctorId);
        setDiagnosis(diagnosis);
        getSymptoms().setAll(symptoms);
        setRecordDate(recordDate);
        setSeverity(severity);
    }

    public long getId() { return id.get(); }
    public void setId(long value) { id.set(value); }
    public long getPatientId() { return patientId.get(); }
    public void setPatientId(long value) { patientId.set(value); }
    public long getDoctorId() { return doctorId.get(); }
    public void setDoctorId(long value) { doctorId.set(value); }
    public String getDiagnosis() { return diagnosis.get(); }
    public void setDiagnosis(String value) { diagnosis.set(value); }
    public ObservableList<String> getSymptoms() { return symptoms; }
    public LocalDateTime getRecordDate() { return recordDate.get(); }
    public void setRecordDate(LocalDateTime value) { recordDate.set(value); }
    public Severity getSeverity() { return severity.get(); }
    public void setSeverity(Severity value) { severity.set(value); }
    public StringProperty diagnosisProperty() {
        return diagnosis;
    }

    /**
     * Метод для расчета оценки тяжести на основе веса тяжести и количества симптомов.
     */
    public double calculateSeverityScore() {
        return getSeverity().getWeight() * (1 + getSymptoms().size() * 0.1);
    }
}