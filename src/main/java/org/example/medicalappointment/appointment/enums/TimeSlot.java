package org.example.medicalappointment.appointment.enums;

/**
 * Fixed one-hour consultation time slots within clinic operating hours (08:00-17:00).
 * The lunch break (12:00-13:00) is excluded.
 */
public enum TimeSlot {
    SLOT_08_09("08:00-09:00"),
    SLOT_09_10("09:00-10:00"),
    SLOT_10_11("10:00-11:00"),
    SLOT_11_12("11:00-12:00"),
    SLOT_13_14("13:00-14:00"),
    SLOT_14_15("14:00-15:00"),
    SLOT_15_16("15:00-16:00"),
    SLOT_16_17("16:00-17:00");

    private final String display;

    TimeSlot(String display) {
        this.display = display;
    }

    public String getDisplay() {
        return display;
    }
}
