package com.abcbank.ekyc.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CitizenIdValidator implements ConstraintValidator<CitizenId, String> {

    private static final String CITIZEN_ID_PATTERN = "^[0-9]{12}$";

    @Override
    public void initialize(CitizenId constraintAnnotation) {
    }

    @Override
    public boolean isValid(String citizenId, ConstraintValidatorContext context) {
        if (citizenId == null || citizenId.trim().isEmpty()) {
            return false;
        }
        return citizenId.matches(CITIZEN_ID_PATTERN);
    }
}
