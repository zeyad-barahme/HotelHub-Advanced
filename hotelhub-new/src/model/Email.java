package model;

import exception.InvalidEmailException;

public final class Email {

    private final String value;

    public Email(String value) {

        if (value == null ||
            !value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new InvalidEmailException(
                "Invalid email address: " + value
            );
        }

        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}
