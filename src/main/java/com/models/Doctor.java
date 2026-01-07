package com.models;

import javafx.beans.property.*;
import javafx.scene.control.*;        // для контролов
import javafx.scene.layout.*;         // для layout
import javafx.geometry.*;            // для позиционирования
import javafx.collections.*;         // для ObservableList
/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
 * Класс Doctor представляет врача в системе.
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за данные врача.
 */
public class Doctor {
    private final LongProperty id = new SimpleLongProperty();
    private final StringProperty firstName = new SimpleStringProperty();
    private final StringProperty lastName = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final ObjectProperty<Specialization> specialization = new SimpleObjectProperty<>();
    private final LongProperty departmentId = new SimpleLongProperty();
    private final IntegerProperty yearsOfExperience = new SimpleIntegerProperty();
    private final DoubleProperty consultationFee = new SimpleDoubleProperty();


    public StringProperty firstNameProperty() { return firstName; }
    public StringProperty lastNameProperty() { return lastName; }
    public StringProperty emailProperty() { return email; }
    public ObjectProperty<Specialization> specializationProperty() { return specialization; }
    public LongProperty departmentIdProperty() { return departmentId; }
    public IntegerProperty yearsOfExperienceProperty() { return yearsOfExperience; }
    public DoubleProperty consultationFeeProperty() { return consultationFee; }

    // Исправить метод calculateConsultationFee:
    private void calculateConsultationFee() {
        double baseFee = 1000;
        double experienceBonus = getYearsOfExperience() * 200;
        double specializationMultiplier = getSpecialization().getComplexityFactor();
        setConsultationFee(baseFee + experienceBonus * specializationMultiplier);
    }

    public Doctor(long id, String firstName, String lastName, String email,
                  Specialization specialization, long departmentId, int yearsOfExperience) {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setSpecialization(specialization);
        setDepartmentId(departmentId);
        setYearsOfExperience(yearsOfExperience);
        calculateConsultationFee();
    }


    public String getFullName() { return "Доктор " + getFirstName() + " " + getLastName(); }
    public StringProperty fullNameProperty() {
        return new SimpleStringProperty(getFullName());
    }

    public long getId() { return id.get(); }
    public void setId(long value) { id.set(value); }
    public LongProperty idProperty() { return id; }
    public String getFirstName() { return firstName.get(); }
    public void setFirstName(String value) { firstName.set(value); }
    public String getLastName() { return lastName.get(); }
    public void setLastName(String value) { lastName.set(value); }
    public Specialization getSpecialization() { return specialization.get(); }
    public void setSpecialization(Specialization value) { specialization.set(value); }
    public long getDepartmentId() { return departmentId.get(); }
    public void setDepartmentId(long value) { departmentId.set(value); }
    public int getYearsOfExperience() { return yearsOfExperience.get(); }
    public void setYearsOfExperience(int value) { yearsOfExperience.set(value); }
    public double getConsultationFee() { return consultationFee.get(); }
    public void setConsultationFee(double value) { consultationFee.set(value); }
    public String getEmail() { return email.get(); }
    public void setEmail(String value) { email.set(value); }

}