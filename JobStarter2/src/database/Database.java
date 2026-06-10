package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class Database {
	 	private static String serverName = "MXTTHEW:58854";  // or your server IP / hostname
	    private static String databaseName = "OJTDB";  // the DB you want to connect to

	    public static String connectionUrl = 
	        "jdbc:sqlserver://" + serverName + ";" +
	        "databaseName=" + databaseName + ";" +
	        "integratedSecurity=true;" +        // ← this enables Windows Auth
	        "encrypt=true;" +
	        "trustServerCertificate=true;";     // ← avoids SSL errors locally
		
		public static void main(String[] args) {
			String resultMessage = "";
	        try (Connection con = DriverManager.getConnection(connectionUrl)) {
	            System.out.println("✅ Connected successfully!");

	            // Optional: run a test query
	            Statement stmt = con.createStatement();
	            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
	            if (rs.next()) {
	                resultMessage = "Server time: " + rs.getString(1);
	            }

	        } catch (Exception e) {
	        	e.printStackTrace();
	        	System.out.println("❌ Connection failed: " + e.getMessage());
	        }
	        
	        System.out.println(resultMessage);
		}
		
		
		
		
}
