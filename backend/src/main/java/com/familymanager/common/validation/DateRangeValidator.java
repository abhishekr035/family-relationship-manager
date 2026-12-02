
package com.familymanager.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;
import java.time.LocalDate;

public class DateRangeValidator
        implements ConstraintValidator<ValidDateRange, Object> {

    @Override
    public boolean isValid(
            Object value,
            ConstraintValidatorContext context
    ) {
        if (value == null) {
            return true;
        }

        try {
            Field startDateField = value.getClass()
                    .getDeclaredField("startDate");

            Field endDateField = value.getClass()
                    .getDeclaredField("endDate");

            startDateField.setAccessible(true);
            endDateField.setAccessible(true);

            LocalDate startDate =
                    (LocalDate) startDateField.get(value);

            LocalDate endDate =
                    (LocalDate) endDateField.get(value);

            return startDate == null
                    || endDate == null
                    || !endDate.isBefore(startDate);

        } catch (NoSuchFieldException
                 | IllegalAccessException
                 | ClassCastException exception) {

            return false;
        }
    }
}
