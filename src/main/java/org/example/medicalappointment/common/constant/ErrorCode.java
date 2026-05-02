package org.example.medicalappointment.common.constant;

public class ErrorCode {
    public static final String SUCCESS = "SUCCESS";
    public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    // Auth
    public static final String EMAIL_ALREADY_EXISTS = "EMAIL_ALREADY_EXISTS";
    public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String ACCOUNT_LOCKED = "ACCOUNT_LOCKED";
    public static final String INVALID_TOKEN = "INVALID_TOKEN";
    public static final String TOKEN_EXPIRED = "TOKEN_EXPIRED";
    public static final String TOKEN_REVOKED = "TOKEN_REVOKED";

    // User
    public static final String USER_NOT_FOUND = "USER_NOT_FOUND";
    public static final String RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";
    public static final String CANNOT_LOCK_ADMIN = "CANNOT_LOCK_ADMIN";
    public static final String ALREADY_LOCKED = "ALREADY_LOCKED";
    public static final String ALREADY_ACTIVE = "ALREADY_ACTIVE";

    // Appointment
    public static final String SLOT_ALREADY_BOOKED = "SLOT_ALREADY_BOOKED";
    public static final String INVALID_DATE = "INVALID_DATE";
    public static final String INVALID_STATE = "INVALID_STATE";
    public static final String DOCTOR_UNAVAILABLE = "DOCTOR_UNAVAILABLE";

    // Access
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String ACCESS_DENIED = "ACCESS_DENIED";
    public static final String DATA_CONFLICT = "DATA_CONFLICT";

    private ErrorCode() {}
}
