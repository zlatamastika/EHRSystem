package com.models;

/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
 * Enum инкапсулирует возможные значения пола с их описаниями.
 */
public enum Gender {
    MALE("Мужской"), FEMALE("Женский"), OTHER("Другое");
    private final String description;
    Gender(String description) { this.description = description; }
    public String getDescription() { return description; }
    @Override public String toString() { return description; }
}