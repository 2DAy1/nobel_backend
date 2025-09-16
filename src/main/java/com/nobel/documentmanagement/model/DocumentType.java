package com.nobel.documentmanagement.model;

public enum DocumentType {
    VACATION_REQUEST("Заява на відпустку"),
    EMPLOYMENT_REQUEST("Заява на приймання до роботи"),
    RESIGNATION_REQUEST("Заява на звільнення"),
    SICK_LEAVE_REQUEST("Заява на лікарняний"),
    BUSINESS_TRIP_REQUEST("Заява на відрядження"),
    SALARY_REVIEW_REQUEST("Заява на перегляд зарплати"),
    EQUIPMENT_REQUEST("Заява на отримання обладнання"),
    TRAINING_REQUEST("Заява на навчання"),
    OTHER("Інший тип документа");

    private final String description;

    DocumentType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
