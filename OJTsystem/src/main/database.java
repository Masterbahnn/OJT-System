package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;


public class database {
	// Change these two values to match your setup
    private static String serverName = "MXTTHEW:62604";  // or your server IP / hostname
    private static String databaseName = "QJTsystemDB";  // the DB you want to connect to

    private static String connectionUrl = 
        "jdbc:sqlserver://" + serverName + ";" +
        "databaseName=" + databaseName + ";" +
        "integratedSecurity=true;" +        // ← this enables Windows Auth
        "encrypt=true;" +
        "trustServerCertificate=true;";     // ← avoids SSL errors locally
	
	static String connectToDatabase() {
		String resultMessage = "";
        try (Connection con = DriverManager.getConnection(connectionUrl)) {
            System.out.println("✅ Connected successfully!");

            // Optional: run a test query
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM accounts");
            if (rs.next()) {
                resultMessage = "Server time: " + rs.getString(1);
            }

        } catch (Exception e) {
        	e.printStackTrace();
        	System.out.println("❌ Connection failed: " + e.getMessage());
        }
        
        return resultMessage;
	}
	
	static String createaccount(String Email, String password) {
		String resultMessage = "";
		try (Connection con = DriverManager.getConnection(connectionUrl)) {
			System.out.println("✅ Connected successfully!");

			// Insert new account
			String sql = "INSERT INTO accounts (UserID, Email, password) VALUES "
					+ "(((SELECT COUNT(*) FROM accounts) + 1), ?, ?)";
			var pstmt = con.prepareStatement(sql);
			pstmt.setString(1, Email);
			pstmt.setString(2, password);
			int rowsAffected = pstmt.executeUpdate();
			
			if (rowsAffected > 0) {
				resultMessage = "✅ Account created successfully!";
			} else {
				resultMessage = "❌ Failed to create account.";
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Connection failed: " + e.getMessage());
		}
		
		return resultMessage;
		
	}
	
	static boolean login(String Email, String password) {
		boolean resultMessage = false;
		try (Connection con = DriverManager.getConnection(connectionUrl)) {
			System.out.println("✅ Connected successfully!");

			//  new account
			String sql = "SELECT * FROM accounts WHERE Email = ? ";
			var pstmt = con.prepareStatement(sql);
			pstmt.setString(1, Email);
			ResultSet rs = pstmt.executeQuery();
			
			if (rs.next()) {
				String storedPassword = rs.getString("password");
				resultMessage = storedPassword.equals(password);
			} else {
				resultMessage = false; // No account with that email
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Connection failed: " + e.getMessage());
		}
		
		return resultMessage;
	}
	
}
