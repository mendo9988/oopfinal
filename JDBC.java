package demo;
import java.sql.*;

public class JDBC {

	public static void main(String[] args) throws Exception{
//		1. load driver
		Class.forName("com.mysql.cj.jdbc.Driver");
//		2. Connection Establish
		Connection conn = DriverManager.getConnection(
				"jdbc:mysql://localhost:3306/CompetitionDB", "root", "");
		
//		3, Tasks / sql
//		String sql = "CREATE DATABASE IF NOT EXISTS CompetitonDB ";
		String sql = "Create table if not exists Competitors ("
				+ "competitorID INT PRIMARY KEY,"
				+ "    firstName VARCHAR(50) not null,"
				+ "    middleName VARCHAR(50),"
				+ "    lastName VARCHAR(50) not null,"
				+ "    level VARCHAR(20),"
				+ "    country VARCHAR(50),"
				+ "    score1 INT,"
				+ "    score2 INT,"
				+ "    score3 INT,"
				+ "    score4 INT,"
				+ "    score5 INT)";
		
		
//		4. Create statement
		Statement stmt = conn.createStatement();
		
//		5. Execute 
		stmt.executeUpdate(sql);
		System.out.println("Table Created!");
		
//		6. Close
		conn.close();
		
	}

}
//import java.sql.DriverManager;

