package jobstarter.model;

/**
 * Enum representing user roles in JobStarter.
 * Demonstrates OOP: using enums to enforce valid role states.
 */
public enum UserRole {
    STUDENT("Student"),
    GRADUATE("Graduate"),
    EMPLOYER("Employer");

    private final String displayLabel;

    UserRole(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    public static UserRole fromString(String value) {
        return switch (value.toLowerCase()) {
            case "student" -> STUDENT;
            case "graduate" -> GRADUATE;
            case "employer" -> EMPLOYER;
            default -> throw new IllegalArgumentException("Unknown role: " + value);
        };
    }

    public String toRaw() {
        return name().toLowerCase();
    }
}
