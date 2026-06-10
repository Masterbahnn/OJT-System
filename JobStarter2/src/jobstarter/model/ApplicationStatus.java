package jobstarter.model;

/**
 * Enum representing all possible states of a job application.
 * Demonstrates OOP: enum as a specialized class with behavior.
 */
public enum ApplicationStatus {
    PENDING("Pending Review"),
    INTERVIEW_SCHEDULED("Interview Scheduled"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    WITHDRAWN("Withdrawn"),
    INTERVIEW;

    private final String displayLabel;

    ApplicationStatus(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    ApplicationStatus() {
		this.displayLabel = "";
		// TODO Auto-generated constructor stub
	}

	public String getDisplayLabel() {
        return displayLabel;
    }

    /** Parses a raw string value from storage into an enum constant. */
    public static ApplicationStatus fromString(String value) {
        return switch (value.toLowerCase()) {
            case "pending" -> PENDING;
            case "interview_scheduled" -> INTERVIEW_SCHEDULED;
            case "accepted" -> ACCEPTED;
            case "rejected" -> REJECTED;
            case "withdrawn" -> WITHDRAWN;
            default -> throw new IllegalArgumentException("Unknown status: " + value);
        };
    }

    /** Returns the raw string value used for storage. */
    public String toRaw() {
        return name().toLowerCase();
    }
}
