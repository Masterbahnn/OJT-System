package jobstarter.repository;

import jobstarter.model.Job;
import jobstarter.model.User;
import jobstarter.model.UserRole;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import database.Database;

/**
 * In-memory repository for User entities.
 */
public class UserRepository {

    private final List<User> store = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);
    
    public boolean loadUsers() {	
		store.clear(); // Clear existing data before loading from the database
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "SELECT * FROM users";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			
			ResultSet rs = pstmt.executeQuery();
			if(rs != null) {
				while(rs.next()){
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
					Timestamp createdAt = rs.getTimestamp("created_at");
					user.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
					
					store.add(user);
				}
			}
			
			String sql2 = "SELECT COUNT(*) AS count FROM users";
			PreparedStatement pstmt2 = con.prepareStatement(sql2);
			ResultSet rs2 = pstmt2.executeQuery();
			if(rs2.next()) {
				int count = rs2.getInt("count");
				idCounter.set(count + 1); // Set the counter to the next available ID
				System.out.println("✅ Loaded " + count + " users. Next ID: " + idCounter.get());
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return false; // Insertion failed
		}
		
		return true; // Registration successful
    }

    public List<User> findAll() {
        return new ArrayList<>(store);
    }

    public Optional<User> findById(int id) {
        return store.stream()
                .filter(u -> u.getId() == id)
                .findFirst();
    }

    public Optional<User> findByEmail(String email) {
        return store.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public User save(User user) {
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "INSERT INTO users (name, email, role, profession, skills, bio, location, reputation_score, phone, experience, created_at, id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setString(1, user.getName());
			pstmt.setString(2, user.getEmail());
			pstmt.setString(3, user.getRole().name());
			pstmt.setString(4, user.getProfession());
			pstmt.setString(5, user.getSkills());
			pstmt.setString(6, user.getBio());
			pstmt.setString(7, user.getLocation());
			pstmt.setDouble(8, user.getReputationScore());
			pstmt.setString(9, user.getPhone());
			pstmt.setString(10, user.getExperience());
			pstmt.setTimestamp(11, user.getCreatedAt() != null ? Timestamp.valueOf(user
					.getCreatedAt()) : null);
			pstmt.setInt(12, idCounter.get());
			user.setId(idCounter.get());
			
			
			if(pstmt.executeUpdate() == 0) {
				System.out.println("⚠️ No user found with ID: " + idCounter.get()  + ". Addition Failed");
			} else {
				System.out.println("✅ User with ID " + idCounter.get() + " added from database.");
				
				user.setId(idCounter.getAndIncrement());
	            store.add(user);
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return null; // Insertion failed
		}
        if (user.getId() == 0) {
            user.setId(idCounter.getAndIncrement());
            store.add(user);
        } else {
            store.removeIf(u -> u.getId() == user.getId());
            store.add(user);
        }
        return user;
    }

    public void update(User user) {
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "UPDATE users SET name = ?, email = ?, role = ?, profession = ?, skills = ?, bio = ?, location = ?, reputation_score = ?, phone = ?, experience = ?, created_at = ? WHERE id = ?";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setString(1, user.getName());
			pstmt.setString(2, user.getEmail());
			pstmt.setString(3, user.getRole().name());
			pstmt.setString(4, user.getProfession());
			pstmt.setString(5, user.getSkills());
			pstmt.setString(6, user.getBio());
			pstmt.setString(7, user.getLocation());
			pstmt.setDouble(8, user.getReputationScore());
			pstmt.setString(9, user.getPhone());
			pstmt.setString(10, user.getExperience());
			pstmt.setTimestamp(11, user.getCreatedAt() != null ? Timestamp.valueOf(user
					.getCreatedAt()) : null);
			pstmt.setInt(12, user.getId());
			
			
			if(pstmt.executeUpdate() == 0) {
				System.out.println("⚠️ No user found with ID: " + idCounter.get() + ". Update Failed");
			} else {
				System.out.println("✅ User with ID " + idCounter.get() + " update from database.");
				
				user.setId(idCounter.getAndIncrement());
	            store.add(user);
			}
			
			store.removeIf(u -> u.getId() == user.getId());
	        store.add(user);
			
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return; // Insertion failed
		}
    }

    public boolean delete(int id) {
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "DELETE FROM users WHERE id = ?";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setInt(1, id);
			
			if(pstmt.executeUpdate() == 0) {
				System.out.println("⚠️ No Job found with ID: " + id + ". Delete Failed");
				return false; // Deletion failed
			} else {
				System.out.println("✅ Job with ID " + id + " deleted from database.");
			}
			
			return store.removeIf(a -> a.getId() == id);
			
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return false; // Insertion failed
		}
    	
    }

    public int count() {
        return store.size();
    }
}