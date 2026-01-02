package com.example.calculator;

public enum TypeOfEquation {
    PLUS("+"),
    MINUS("-"),
    MULTIPLY("*"),
    DIVIDE("/");

    private final String name;

    TypeOfEquation(String s) {
        name = s;
    }

    public String toString() {
        return this.name;
    }
}
