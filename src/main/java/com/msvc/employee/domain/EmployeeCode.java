package com.msvc.employee.domain;


public record EmployeeCode(String value) {

    private static final int BASE = 1000;

    public EmployeeCode {
        if (value.length() != 4 || !value.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("El código debe tener 4 dígitos");
        }
        if (Integer.parseInt(value) <= BASE) {
            throw new IllegalArgumentException("El código debe empezar en 1001");
        }
    }

    public static EmployeeCode fromId(Long id) {
        return new EmployeeCode(String.format("%04d", BASE + id));
    }
}