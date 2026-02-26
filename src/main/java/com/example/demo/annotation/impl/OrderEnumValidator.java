package com.example.demo.annotation.impl;

import com.example.demo.annotation.OrderEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class OrderEnumValidator implements ConstraintValidator<OrderEnum, String> {
    private Class<? extends Enum<?>> enumClass;

    @Override
    public void initialize(OrderEnum annotation) {
        this.enumClass = annotation.targetClassType();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        if (value == null) {
            return true;
        }

        try {
            Enum.valueOf((Class) enumClass, value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
