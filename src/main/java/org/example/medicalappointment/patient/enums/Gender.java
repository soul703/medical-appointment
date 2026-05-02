package org.example.medicalappointment.patient.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.HashMap;
import java.util.Map;

public enum Gender {
    MALE("MALE", "Male"),
    FEMALE("FEMALE", "Female"),
    OTHER("OTHER", "Other");

    private final String code;
    private final String displayName;

    private static final Map<String, Gender> LOOKUP = new HashMap<>();

    static {
        for (Gender status : values()) {
            LOOKUP.put(status.code.toLowerCase(), status);
        }
    }

    Gender(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Gender from(String value) {
        if (value == null) return null;

        Gender status = LOOKUP.get(value.toLowerCase());
        if (status == null) {
            throw new IllegalArgumentException("Invalid status: " + value);
        }
        return status;
    }
}

