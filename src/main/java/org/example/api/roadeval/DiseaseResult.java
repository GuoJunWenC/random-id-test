package org.example.api.roadeval;

import lombok.Data;

@Data
public class DiseaseResult {
    public final String name;
    public final String grade;
    public final String description;

    public DiseaseResult(String name, String grade, String description) {
        this.name = name;
        this.grade = grade;
        this.description = description;
    }

    @Override
    public String toString() {
        return name + ": " + grade + " - " + description;
    }
}
