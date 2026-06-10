package jobstarter.model;

import java.time.LocalDateTime;

public class Application {

    private int id;
    private int userId;
    private int jobId;
    private String status;
    private String coverLetter;
    private String interviewDate;
    private String interviewNotes;
    private String rejectionReason;
    private LocalDateTime appliedAt;   // FIX: removed static
    private LocalDateTime updatedAt;

    // Display fields
    private String userName;
    private String jobTitle;
    private String companyName;

    // === NEW no-arg constructor ===
    public Application() {
        this.status = "pending";
        this.appliedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Parameterized constructor (keep for flexibility)
    public Application(int id, int userId, int jobId, String coverLetter) {
        this(); // call no-arg constructor for defaults
        this.id = id;
        this.userId = userId;
        this.jobId = jobId;
        this.coverLetter = coverLetter;
        
    }

    // =========================
    // GETTERS
    // =========================
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getJobId() { return jobId; }
    public String getStatus() { return status; }
    public String getCoverLetter() { return coverLetter; }
    public String getInterviewDate() { return interviewDate; }
    public String getInterviewNotes() { return interviewNotes; }
    public String getRejectionReason() { return rejectionReason; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getUserName() { return userName; }
    public String getJobTitle() { return jobTitle; }
    public String getCompanyName() { return companyName; }

    // =========================
    // SETTERS
    // =========================
    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setJobId(int jobId) { this.jobId = jobId; }
    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    public void setStatus(ApplicationStatus status) {
        this.status = status.name().toLowerCase();
        this.updatedAt = LocalDateTime.now();
    }
    public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }
    public void setInterviewDate(String interviewDate) { this.interviewDate = interviewDate; }
    public void setInterviewNotes(String interviewNotes) { this.interviewNotes = interviewNotes; }
    public void setRejectionReason(String reason) { this.rejectionReason = reason; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    // =========================
    // UTILITIES
    // =========================
    public boolean isActive() {
        return status.equals("pending") || status.equals("interview_scheduled");
    }

    public String getStatusLabel() {
        return switch (status) {
            case "pending" -> "Pending Review";
            case "interview_scheduled" -> "Interview Scheduled";
            case "accepted" -> "Accepted";
            case "rejected" -> "Rejected";
            case "withdrawn" -> "Withdrawn";
            default -> status;
        };
    }

    @Override
    public String toString() {
        return String.format("Application{id=%d, userId=%d, jobId=%d, status='%s'}",
                id, userId, jobId, status);
    }

	public Application orElse(Object object) {
		// TODO Auto-generated method stub
		return null;
	}
}
