package org.example.medicalappointment.user.enums;

public enum UserStatus {
    ACTIVE,    // Account is enabled and can access secured features.
    LOCKED,    // Account is blocked by an administrator.
    INACTIVE   // Account exists but has not completed activation flow.
}
