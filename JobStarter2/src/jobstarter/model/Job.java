package jobstarter.model;

import java.time.LocalDateTime;

/**
 * Represents a job posting created by an Employer.
 * Demonstrates OOP encapsulation and field management.
 */
public class Job {
    private int id;
    private String title;
    private String companyName;
    private int employerId;
    private String profession;
    private String description;
    private String location;
    private String type; // "ojt" | "internship" | "part-time" | "full-time"
    private String requiredSkills; // comma-separated
    private String contractDuration;
    private String salaryRange;
    private int slots;
    private String status; // "open" | "closed" | "draft"
    private LocalDateTime createdAt;

    public Job() {
        this.status = "open";
        this.type = "ojt";
        this.slots = 1;
        this.createdAt = LocalDateTime.now();
    }

    public Job(int id, String title, String companyName, int employerId, String profession,
               String description, String location, String type, String requiredSkills) {
        this();
        this.id = id;
        this.title = title;
        this.companyName = companyName;
        this.employerId = employerId;
        this.profession = profession;
        this.description = description;
        this.location = location;
        this.type = type;
        this.requiredSkills = requiredSkills;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCompanyName() { return companyName; }
    public int getEmployerId() { return employerId; }
    public String getProfession() { return profession; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getType() { return type; }
    public String getRequiredSkills() { return requiredSkills; }
    public String getContractDuration() { return contractDuration; }
    public String getSalaryRange() { return salaryRange; }
    public int getSlots() { return slots; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public void setEmployerId(int employerId) { this.employerId = employerId; }
    public void setProfession(String profession) { this.profession = profession; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setType(String type) { this.type = type; }
    public void setRequiredSkills(String skills) { this.requiredSkills = skills; }
    public void setContractDuration(String duration) { this.contractDuration = duration; }
    public void setSalaryRange(String range) { this.salaryRange = range; }
    public void setSlots(int slots) { this.slots = slots; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /** Returns a brief summary label for UI display. */
    public String getSummaryLabel() {
        return String.format("[%s] %s @ %s (%s) — %s", type.toUpperCase(), title, companyName, location, status);
    }

    /** Checks if this job matches the given profession and skill set. */
    public boolean matchesProfile(String userProfession, String userSkills) {
        boolean profMatch = profession.equalsIgnoreCase(userProfession) ||
                profession.toLowerCase().contains(userProfession.toLowerCase());
        String[] jobSkillArr = requiredSkills.split(",");
        String[] userSkillArr = userSkills.split(",");
        for (String jobSkill : jobSkillArr) {
            for (String userSkill : userSkillArr) {
                if (jobSkill.trim().equalsIgnoreCase(userSkill.trim())) return true;
            }
        }
        return profMatch;
    }

    @Override
    public String toString() {
        return String.format("Job{id=%d, title='%s', company='%s', status='%s'}", id, title, companyName, status);
    }

	public int calculateMatchScore(User currentUser) {
		// TODO Auto-generated method stub
		return 0;
	}

	public Object getIndustry() {
		// TODO Auto-generated method stub
		return null;
	}

	public Job orElse(Object object) {
		// TODO Auto-generated method stub
		return null;
	}

	public void setIndustry(String text) {
		// TODO Auto-generated method stub
		
	}
}
