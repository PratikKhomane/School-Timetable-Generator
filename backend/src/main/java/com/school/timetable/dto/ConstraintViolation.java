package com.school.timetable.dto;

public class ConstraintViolation {

    private String constraint;
    private String message;

    public ConstraintViolation(String constraint, String message) {
        this.constraint = constraint;
        this.message = message;
    }

    public String getConstraint() {
        return constraint;
    }

    public String getMessage() {
        return message;
    }
}