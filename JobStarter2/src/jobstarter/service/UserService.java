package jobstarter.service;

import jobstarter.model.User;
import jobstarter.model.UserRole;
import jobstarter.repository.UserRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;
import database.Database;

/**
 * Service layer for User business logic.
 * Demonstrates OOP: separation of concerns, dependency injection via constructor.
 */
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Returns all users in the system. */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /** Finds a user by their ID. */
    public Optional<User> getUserById(int id) {
        return userRepository.findById(id);
    }

    /** Finds a user by their email address. */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Creates a new user after validating required fields.
     * @throws IllegalArgumentException if required fields are missing
     */
    public User createUser(User user) {
        if (user.getName() == null || user.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (user.getProfession() == null || user.getProfession().isBlank()) {
            throw new IllegalArgumentException("Profession is required");
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already registered: " + user.getEmail());
        }
        return userRepository.save(user);
    }

    /** Updates an existing user's profile. */
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    /** Returns all students and graduates in the system. */
    public List<User> getStudentsAndGraduates() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().equals("student") || u.getRole().equals("graduate"))
                .toList();
    }

    /** Returns all employers. */
    public List<User> getEmployers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().equals("employer"))
                .toList();
    }

    /** Updates a user's reputation score. */
    public void updateReputation(int userId, double score) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setReputationScore(score);
            userRepository.save(user);
        });
    }
    
    public boolean findbyEmail(String email) {
		try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			//  new account
			String sql = "SELECT * FROM users WHERE email = ? ";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setString(1, email);
			ResultSet rs = pstmt.executeQuery();
			
			return rs.next(); // Returns true if a user with that email exists

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
		}
		
		return false; // Default to false if an error occurs
    }

	public boolean register(User newUser, String password) {
		try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql = "INSERT INTO users "
					+ "(id, name, email, role, profession, skills, bio, location, reputation_score, password, phone, experience, created_at) VALUES "
					+ "(((SELECT COUNT(*) FROM users) + 1), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setString(1, newUser.getName());
			pstmt.setString(2, newUser.getEmail());
			pstmt.setString(3, newUser.getRole().toString());
			pstmt.setString(4, newUser.getProfession());
			pstmt.setString(5, newUser.getSkills());
			pstmt.setString(6, newUser.getBio());
			pstmt.setString(7, newUser.getLocation());
			pstmt.setDouble(8, newUser.getReputationScore());
			pstmt.setString(9, password);
			pstmt.setString(10, newUser.getPhone());
			pstmt.setString(11, newUser.getExperience());
			
			if(pstmt.executeUpdate() == 0) {
				return false; // Insertion failed
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
		}
		
		return true; // Registration successful
	}


	public User login(String email, String password) {
		// TODO Auto-generated method stub
		
		try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			//  new account
			String sql = "SELECT * FROM users WHERE email = ? ";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setString(1, email);
			ResultSet rs = pstmt.executeQuery();
			
			if (rs.next()) {
				String storedPassword = rs.getString("password");
				if (storedPassword.equals(password)) {
					User user = new User();
					user.setId(rs.getInt("id"));
					user.setName(rs.getString("name"));
					user.setEmail(rs.getString("email"));
					UserRole role = UserRole.valueOf(rs.getString("role").toUpperCase());
					user.setRole(role);
					user.setProfession(rs.getString("profession"));
					user.setSkills(rs.getString("skills"));
					user.setBio(rs.getString("bio"));
					user.setLocation(rs.getString("location"));
					user.setReputationScore(rs.getDouble("reputation_score"));
					user.setPhone(rs.getString("phone"));
					user.setExperience(rs.getString("experience"));
					
					return user; // Login successful
				} else {
					return null; // Incorrect password
				}
			} else {
				return null; // No user found with that email
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
		}
		
		return null;
	}
}
