package com.models;
/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
 * Enum для представления тяжести состояния с весом для расчетов.
 */
public enum Severity {
    LOW("Низкая", 1), MEDIUM("Средняя", 2), HIGH("Высокая", 3);
    private final String description;
    private final int weight;
    Severity(String description, int weight) {
        this.description = description;
        this.weight = weight;
    }
    public String getDescription() { return description; }
    public int getWeight() { return weight; }
    @Override public String toString() { return description; }
}