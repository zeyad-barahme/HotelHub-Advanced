package model;

import java.util.Objects;

public final class Guest {

    private final String name;
    private final Email email;
    private final String phone;
    private final Membership membership;

    public Guest(String name, Email email,
                 String phone, Membership membership) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Guest name is required"
            );
        }

        this.name = name;
        this.email = Objects.requireNonNull(email);
        this.phone = phone == null || phone.isBlank()
            ? null : phone.trim();
        this.membership = Objects.requireNonNull(membership);
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Membership getMembership() {
        return membership;
    }

    public boolean hasPhone() {
        return phone != null;
    }
}
