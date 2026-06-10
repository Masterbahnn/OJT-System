package jobstarter.model;

import java.time.LocalDateTime;

public class User {
    private int id;
    private String name;
    private String email;
    private UserRole role;
    private String profession;
    private String skills;
    private String bio;
    private String location;
    private double reputationScore;
    private LocalDateTime createdAt;

    // NEW fields
    private String phone;
    private String experience;

    public User() {
        this.createdAt = LocalDateTime.now();
        this.reputationScore = 0.0;
    }

    // existing constructor updated to include password
    public User(int id, String name, String email, UserRole role,
                String profession, String skills, String password) {
        this();
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.profession = profession;
        this.skills = skills;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public UserRole getRole() { return role; }
    public String getProfession() { return profession; }
    public String getSkills() { return skills; }
    public String getBio() { return bio; }
    public String getLocation() { return location; }
    public double getReputationScore() { return reputationScore; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getPhone() { return phone; }          // NEW
    public String getExperience() { return experience; } // NEW

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(UserRole role) { this.role = role; }
    public void setProfession(String profession) { this.profession = profession; }
    public void setSkills(String skills) { this.skills = skills; }
    public void setBio(String bio) { this.bio = bio; }
    public void setLocation(String location) { this.location = location; }
    public void setReputationScore(double score) { this.reputationScore = score; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setPhone(String phone) { this.phone = phone; }             // NEW
    public void setExperience(String experience) { this.experience = experience; } // NEW
}
