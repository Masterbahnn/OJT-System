package jobstarter.repository;

import jobstarter.model.Application;
import jobstarter.model.Job;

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
 * In-memory repository for Job entities.
 */
public class JobRepository {

    private final List<Job> store = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);
    
    public boolean loadJobs() {
    	store.clear(); // Clear existing data before loading from the database
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "SELECT * FROM jobs";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			
			ResultSet rs = pstmt.executeQuery();
			if(rs != null) {
				while(rs.next()){
					Job job = new Job();
					job.setId(rs.getInt("id"));
					job.setTitle(rs.getString("title"));
					job.setCompanyName(rs.getString("company_name"));
					job.setEmployerId(rs.getInt("employer_id"));
					job.setProfession(rs.getString("profession"));
					job.setDescription(rs.getString("description"));
					job.setLocation(rs.getString("location"));
					job.setType(rs.getString("type"));
					job.setRequiredSkills(rs.getString("required_skills"));
					job.setContractDuration(rs.getString("contract_duration"));
					job.setSalaryRange(rs.getString("salary_range"));
					job.setSlots(rs.getInt("slots"));
					job.setStatus(rs.getString("status"));
					job.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
					
					store.add(job);
				}
			}
			
			String sql2 = "SELECT COUNT(*) AS count FROM jobs";
			PreparedStatement pstmt2 = con.prepareStatement(sql2);
			ResultSet rs2 = pstmt2.executeQuery();
			if(rs2.next()) {
				int count = rs2.getInt("count");
				idCounter.set(count + 1); // Set the counter to the next available ID
				System.out.println("✅ Loaded " + count + " jobs. Next ID: " + idCounter.get());
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return false; // Insertion failed
		}
		
		return true; // Registration successful
    }

    public List<Job> findAll() {
        return store;
    }

    public Job findById(int id) {
        for (Job job : store) {
            if (job.getId() == id) {
                return job;
            }
        }
        return null;
    }

    public Job save(Job job) {
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "INSERT INTO jobs (title, company_name, employer_id, profession, description, location, type, required_skills, contract_duration, salary_range, slots, status, id, created_at) VALUES (?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setString(1, job.getTitle());
			pstmt.setString(2, job.getCompanyName());
			pstmt.setInt(3, job.getEmployerId());
			pstmt.setString(4, job.getProfession());
			pstmt.setString(5, job.getDescription());
			pstmt.setString(6, job.getLocation());
			pstmt.setString(7, job.getType());
			pstmt.setString(8, job.getRequiredSkills());
			pstmt.setString(9, job.getContractDuration());
			pstmt.setString(10, job.getSalaryRange());
			pstmt.setInt(11, job.getSlots());
			pstmt.setString(12, job.getStatus());
			pstmt.setInt(13, idCounter.get());
			pstmt.setTimestamp(14, job.getCreatedAt() != null ? Timestamp.valueOf(job
					.getCreatedAt()) : null);
			
			job.setId(idCounter.get());
			
		
			if(pstmt.executeUpdate() == 0) {
				System.out.println("⚠️ No job found with ID: " + idCounter.get() + "Add Failed");
				return null; // Insertion failed
			} else {
				System.out.println("✅ Job with ID " + idCounter.get() + " added from database.");
				
				job.setId(idCounter.getAndIncrement());
	            store.add(job);
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return null; // Insertion failed
		}
    	
    	job.setId(idCounter.getAndIncrement());
        store.add(job);
    	
        return job;
    }

    public boolean delete(int id) {
    	try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "DELETE FROM jobs WHERE id = ?";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setInt(1, id);
			
			if(pstmt.executeUpdate() == 0) {
				System.out.println("⚠️ No Job found with ID: " + id + "Delete Failed");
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

	public boolean update(Job job) {
		// TODO Auto-generated method stub
		try {
			Connection con = DriverManager.getConnection(Database.connectionUrl);
			// Insert new account
			String sql1 = "UPDATE jobs SET title=?, company_name=?, employer_id=?, profession=?, description=?, location=?, type=?, required_skills=?, contract_duration=?, salary_range=?, slots=?, status=? WHERE id=?";
			PreparedStatement pstmt = con.prepareStatement(sql1);
			pstmt.setString(1, job.getTitle());
			pstmt.setString(2, job.getCompanyName());
			pstmt.setInt(3, job.getEmployerId());
			pstmt.setString(4, job.getProfession());
			pstmt.setString(5, job.getDescription());
			pstmt.setString(6, job.getLocation());
			pstmt.setString(7, job.getType());
			pstmt.setString(8, job.getRequiredSkills());
			pstmt.setString(9, job.getContractDuration());
			pstmt.setString(10, job.getSalaryRange());
			pstmt.setInt(11, job.getSlots());
			pstmt.setString(12, job.getStatus());
			pstmt.setInt(13, job.getId());
			
			int affectedRows = pstmt.executeUpdate();
			if (affectedRows == 0) {
				System.out.println("❌ No job found with ID: " + job.getId() + "Update Failed");
				return false; // Update failed
			}
			
			store.removeIf(j -> j.getId() == job.getId());
			store.add(job);

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Operation failed: " + e.getMessage());
			return false; // Insertion failed
		}
		
		return true; // Registration successful
    }
		
	
}