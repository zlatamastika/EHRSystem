package com.models;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.time.Period;

/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ, НАСЛЕДОВАНИЕ (от Object)
 * Класс Patient представляет пациента в системе.
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за данные пациента.
 */
public class Patient {
    private final LongProperty id = new SimpleLongProperty();
    private final StringProperty firstName = new SimpleStringProperty();
    private final StringProperty lastName = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateOfBirth = new SimpleObjectProperty<>();
    private final ObjectProperty<Gender> gender = new SimpleObjectProperty<>();
    private final StringProperty bloodType = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty(); // StringProperty для телефона
    private final StringProperty email = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> registrationDate = new SimpleObjectProperty<>();
    private final ObservableList<String> allergies = FXCollections.observableArrayList();
    private final ObservableList<String> chronicConditions = FXCollections.observableArrayList();

    public Patient(long id, String firstName, String lastName, LocalDate dateOfBirth,
                   Gender gender, String bloodType, String phone, String email) {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setDateOfBirth(dateOfBirth);
        setGender(gender);
        setBloodType(bloodType);
        setPhone(phone);
        setEmail(email);
        setRegistrationDate(LocalDate.now());
    }

    public long getId() { return id.get(); }
    public void setId(long value) { id.set(value); }
    public LongProperty idProperty() { return id; }


    public String getFirstName() { return firstName.get(); }
    public void setFirstName(String value) { firstName.set(value); }
    public StringProperty firstNameProperty() { return firstName; }

    public String getLastName() { return lastName.get(); }
    public void setLastName(String value) { lastName.set(value); }
    public StringProperty lastNameProperty() { return lastName; }

    public String getFullName() { return getFirstName() + " " + getLastName(); }
    public StringProperty fullNameProperty() {
        return new SimpleStringProperty(getFullName());
    }

    /**
     * ИСПОЛЬЗОВАНИЕ Stream API (косвенное через LocalDate API)
     * Расчет возраста пациента с использованием Period.between()
     */
    public int getAge() {
        if (getDateOfBirth() == null) return 0;
        return Period.between(getDateOfBirth(), LocalDate.now()).getYears();
    }
    public IntegerProperty ageProperty() {
        return new SimpleIntegerProperty(getAge());
    }

    public LocalDate getDateOfBirth() { return dateOfBirth.get(); }
    public void setDateOfBirth(LocalDate value) { dateOfBirth.set(value); }
    public Gender getGender() { return gender.get(); }
    public void setGender(Gender value) { gender.set(value); }
    public String getBloodType() { return bloodType.get(); }
    public void setBloodType(String value) { bloodType.set(value); }
    public String getPhone() { return phone.get(); }
    public void setPhone(String value) { phone.set(value); }
    public String getEmail() { return email.get(); }
    public void setEmail(String value) { email.set(value); }
    public LocalDate getRegistrationDate() { return registrationDate.get(); }
    public void setRegistrationDate(LocalDate value) { registrationDate.set(value); }
    public ObservableList<String> getAllergies() { return allergies; }
    public ObservableList<String> getChronicConditions() { return chronicConditions; }
}