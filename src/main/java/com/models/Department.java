package com.models;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;        // для контролов
import javafx.scene.layout.*;         // для layout
import javafx.geometry.*;            // для позиционирования
import javafx.collections.*;         // для ObservableList

/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
 * Класс Department инкапсулирует данные об отделении больницы.
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за хранение данных об отделении.
 */
public class Department {
    private final LongProperty id = new SimpleLongProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty location = new SimpleStringProperty();
    private final IntegerProperty bedCount = new SimpleIntegerProperty();
    private final ObservableList<Long> doctorIds = FXCollections.observableArrayList();

    public Department(long id, String name, String location, int bedCount) {
        setId(id);
        setName(name);
        setLocation(location);
        setBedCount(bedCount);
    }

    // Геттеры и сеттеры с JavaFX свойствами для биндинга с UI
    public long getId() { return id.get(); }
    public void setId(long value) { id.set(value); }
    public LongProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    public ObservableList<Long> getDoctorIds() { return doctorIds; }

    @Override
    public String toString() {
        return getName() + " (" + getLocation() + ")";
    }

    public String getLocation() { return location.get(); }
    public void setLocation(String value) { location.set(value); }
    public int getBedCount() { return bedCount.get(); }
    public void setBedCount(int value) { bedCount.set(value); }
}