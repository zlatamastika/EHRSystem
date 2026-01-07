package com.models;

/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
 * Enum для специализации врачей с коэффициентом сложности для расчета стоимости.
 */
public enum Specialization {
    CARDIOLOGIST("Кардиолог", 1.2),
    NEUROLOGIST("Невролог", 1.1),
    PEDIATRICIAN("Педиатр", 1.0),
    SURGEON("Хирург", 1.5),
    THERAPIST("Терапевт", 1.0);
    private final String description;
    private final double complexityFactor;
    Specialization(String description, double complexityFactor) {
        this.description = description;
        this.complexityFactor = complexityFactor;
    }
    public String getDescription() { return description; }
    public double getComplexityFactor() { return complexityFactor; }
    @Override public String toString() { return description; }
}