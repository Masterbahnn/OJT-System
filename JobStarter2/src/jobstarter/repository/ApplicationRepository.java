package jobstarter.repository;

import jobstarter.model.Application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import database.Database;

/**
 * In-memory repository for Application entities.
 */
public class ApplicationRepository {

    private final List<Application> store = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);
    
    
    public boolean loadApplications() {
    	store.clear(); // Clear existing data before loading from the database
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "SELECT * FROM applications";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			
			ResultSet rs = pstmt.executeQuery();
			if(rs != null) {
				while(rs.next()){
					Application app = new Application();
					app.setId(rs.getInt("id"));
					app.setUserId(rs.getInt("user_id"));
					app.setJobId(rs.getInt("job_id"));
					app.setStatus(rs.getString("status"));
					Timestamp appliedAt = rs.getTimestamp("applied_at");
					app.setAppliedAt(appliedAt != null ? appliedAt.toLocalDateTime() : null);
					app.setCoverLetter(rs.getString("cover_letter"));
					app.setInterviewDate(rs.getString("interview_date"));
					app.setInterviewNotes(rs.getString("interview_notes"));
					app.setRejectionReason(rs.getString("rejection_reason"));
					Timestamp updatedAt = rs.getTimestamp("updated_at");
					app.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);
					
					
					store.add(app);
				}
			}
			
			String sql2 = "SELECT COUNT(*) AS count FROM applications";
			PreparedStatement pstmt2 = con.prepareStatement(sql2);
			ResultSet rs2 = pstmt2.executeQuery();
			if(rs2.next()) {
				int count = rs2.getInt("count");
				idCounter.set(count + 1); // Set the counter to the next available ID
				System.out.println("✅ Loaded " + count + " applications. Next ID: " + idCounter.get());
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return false; // Insertion failed
		}
		
		return true; // Registration successful
    }
    
    

    public List<Application> findAll() {
        return new ArrayList<>(store);
    }

    public Application findById(int id) {
        for (Application app : store) {
            if (app.getId() == id) {
                return app;
            }
        }
        return null;
    }

    public List<Application> findByUserId(int userId) {
        List<Application> result = new ArrayList<>();

        for (Application app : store) {
            if (app.getUserId() == userId) {
                result.add(app);
            }
        }

        return result;
    }
    
    public Application save(Application app) {
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "INSERT INTO applications (user_id, job_id, status, applied_at, cover_letter, interview_date, interview_notes, rejection_reason, updated_at, id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setInt(1, app.getUserId());
			pstmt.setInt(2, app.getJobId());
			pstmt.setString(3, app.getStatus());
			pstmt.setTimestamp(4, app.getAppliedAt() != null ? Timestamp.valueOf(app
					.getAppliedAt()) : null);
			pstmt.setString(5, app.getCoverLetter());
			pstmt.setString(6, app.getInterviewDate());
			pstmt.setString(7, app.getInterviewNotes());
			pstmt.setString(8, app.getRejectionReason());
			pstmt.setTimestamp(9, app.getUpdatedAt() != null ? Timestamp.valueOf(app
					.getUpdatedAt()) : null);
			pstmt.setInt(10, idCounter.get());
			app.setId(idCounter.get());
			
			
			if(pstmt.executeUpdate() == 0) {
				System.out.println("⚠️ No application found with ID: " + idCounter.get() + ". Add Failed");
			} else {
				System.out.println("✅ Application with ID " + idCounter.get() + " added from database.");
				
				app.setId(idCounter.getAndIncrement());
	            store.add(app);
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return null; // Insertion failed
		}
    	
    	 return app;
    }

    public void update(Application app) {
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "UPDATE applications SET user_id = ?, job_id = ?, status = ?, applied_at = ?, cover_letter = ?, interview_date = ?, interview_notes = ?, rejection_reason = ?, updated_at = ? WHERE id = ?";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setInt(1, app.getUserId());
			pstmt.setInt(2, app.getJobId());
			pstmt.setString(3, app.getStatus());
			pstmt.setTimestamp(4, app.getAppliedAt() != null ? Timestamp.valueOf(app
					.getAppliedAt()) : null);
			pstmt.setString(5, app.getCoverLetter());
			pstmt.setString(6, app.getInterviewDate());
			pstmt.setString(7, app.getInterviewNotes());
			pstmt.setString(8, app.getRejectionReason());
			pstmt.setTimestamp(9, app.getUpdatedAt() != null ? Timestamp.valueOf(app
					.getUpdatedAt()) : null);
			pstmt.setInt(10, app.getId());
			
			
			if(pstmt.executeUpdate() == 0) {
				System.out.println("⚠️ No application found with ID: " + app.getId()  + ". Update Failed");
			} else {
				System.out.println("✅ Application with ID " + app.getId() + " deleted from database.");
			}
			
			save(app);
			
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
			String sql1 = "DELETE FROM applications WHERE id = ?";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setInt(1, id);
			
			if(pstmt.executeUpdate() == 0) {
				System.out.println("⚠️ No application found with ID: " + id  + ". Delete Failed");
			} else {
				System.out.println("✅ Application with ID " + id + " deleted from database.");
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