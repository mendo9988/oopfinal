package demo;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;

//import java.util.Arrays;
class Name {
	String firstname;
	String middlename;
	String lastname;
	
	public Name(String firstname, String middlename, String lastname) {
		this.firstname = firstname;
		this.middlename = middlename;
		this.lastname = lastname;
	}
//	getters
	public String firstname() {
		return firstname;
	}
	public String middlename() {
		return middlename;
	}
	public String lastname() {
		return lastname;
	}
	public String getFullName() {
		return (firstname + " " + middlename + " " + lastname);
	}
	public String getInitials() {
        return ("" + firstname.charAt(0) + lastname.charAt(0)).toUpperCase();
    }
}

class ReadFromDAta {
	
}

public class Competitor {
	
	int competitorId;
	Name competitorname;
	String competitorlevel;
	String country;
	int age;
	int[] scores; //part two, add int array variable for scores
	
//	static static Competitor() {
//		
//	}
//	constructor
	public Competitor(int competitorId, Name competitorname, String competitorlevel, String country, int age, int[] scores) {
		this.competitorId = competitorId;
		this.competitorname = competitorname;
		this.competitorlevel = competitorlevel;
		this.country = country;
		this.age = age;
		this.scores = scores;
	}
//	getters
	public int getCompetitorId() {
		return competitorId;
		
	}
	public Name getCompetitorname() {
		return competitorname;
	}
	public String getCompetitorlevel() {
		return competitorlevel;
	}
	public String getCountry() {
		return country;
	}
	public int getAge() {
		return age;
	}
	public int[] getScores() {
		return scores;
	}
	
//	setters
	public void setCompetitorId(int competitorId) {
		this.competitorId = competitorId;
	}
	public void setCompetitorName(Name competitorname) {
		this.competitorname = competitorname;
	}
	public void setCompetitorlevel(String competitorlevel) {
		this.competitorlevel = competitorlevel;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public void setAge(int age) {
		this.age = age;
	}
	public void setScores(int index, int score) {
		if (index >= 0 && index < scores.length) {
			scores[index] = score;
		}
	}
//	method to get overallScore
	public double getOverallScore() {
//		return 5;
		int min = scores[0];
	    int max = scores[0];
	    int sum = 0;
	    
	    for (int score : scores) {
	        sum += score;
	        if (score < min) min = score;
	        if (score > max) max = score;
	    }
	    
	    return (sum - min - max) / (double)(scores.length - 2);
	}
	
	
//	method to get full details about competitors

	public String getFullDetails() {
	    String scoreList = "";
	    for (int score : scores) {
	        scoreList += score + ", ";
	    }
	    scoreList = scoreList.substring(0, scoreList.length() - 2); // remove last comma
	    
	    return "Competitor number " + competitorId + 
	           ", name " + competitorname.getFullName() + 
	           ", country " + country + ".\n" +
	           competitorname.firstname() + " is a " + competitorlevel +
	           " and received these scores: " + scoreList + ".\n" +
	           "This gives an overall score of " + 
	           String.format("%.1f", getOverallScore()) + ".";
	}
	
//	method to get shortDetails
	public String getShortDetails() {
	    return "CN " + competitorId + " (" +
	           competitorname.getInitials() +
	           ") has overall score " + getOverallScore();
	}
	
//	provide a method setScoreArray( to retrn the array of ineger scores
//	public int[] getScoreArray() {
//		
//		return scores;
//	}
	
	static  Competitor readFromDatabase(int id) throws SQLException {
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/CompetitionDB", "root", "");

		String sql = "SELECT * FROM Competitors where competitorID=?";
//		create statement
		PreparedStatement stmt = conn.prepareStatement(sql);
	    stmt.setInt(1, id);
		
//		execute
		ResultSet rs = stmt.executeQuery();
		System.out.println("Selected");
		Competitor competitor = null;
		if (rs.next()) {
            Name name = new Name(
                rs.getString("firstName"),
                rs.getString("middleName"),
                rs.getString("lastName")
            );
            
            int[] scores = {
                rs.getInt("score1"),
                rs.getInt("score2"),
                rs.getInt("score3"),
                rs.getInt("score4"),
                rs.getInt("score5")
            };
            
            return new Competitor(
                rs.getInt("competitorID"),
                name,
                rs.getString("level"),
                rs.getString("country"),
                rs.getInt("age"),
                scores
            );
        }
		rs.close();
	    stmt.close();
		conn.close();
		return competitor;
	}
	
	public void writeToDatabase() throws SQLException {

	    Connection conn = DriverManager.getConnection(
	            "jdbc:mysql://localhost:3306/CompetitionDB",
	            "root",
	            ""
	    );

	    String sql =
	        "INSERT INTO Competitors " +
	        "(competitorID, firstName, middleName, lastName, level, country, " +
	        " score1, score2, score3, score4, score5) " +
	        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
	        "ON DUPLICATE KEY UPDATE " +
	        "firstName=?, middleName=?, lastName=?, " +
	        "level=?, country=?, " +
	        "score1=?, score2=?, score3=?, score4=?, score5=?";

	    PreparedStatement stmt = conn.prepareStatement(sql);

	    // use THIS object's data
	    int[] scores = this.getScores();
	    Name name = this.getCompetitorname();

	    // INSERT
	    stmt.setInt(1, this.getCompetitorId());
	    stmt.setString(2, name.firstname);
	    stmt.setString(3, name.middlename);
	    stmt.setString(4, name.lastname);
	    stmt.setString(5, this.getCompetitorlevel());
	    stmt.setString(6, this.getCountry());
	    stmt.setInt(7, scores[0]);
	    stmt.setInt(8, scores[1]);
	    stmt.setInt(9, scores[2]);
	    stmt.setInt(10, scores[3]);
	    stmt.setInt(11, scores[4]);

	    // UPDATE
	    stmt.setString(12, name.firstname);
	    stmt.setString(13, name.middlename);
	    stmt.setString(14, name.lastname);
	    stmt.setString(15, this.getCompetitorlevel());
	    stmt.setString(16, this.getCountry());
	    stmt.setInt(17, scores[0]);
	    stmt.setInt(18, scores[1]);
	    stmt.setInt(19, scores[2]);
	    stmt.setInt(20, scores[3]);
	    stmt.setInt(21, scores[4]);

	    stmt.executeUpdate();

	    stmt.close();
	    conn.close();

	    System.out.println("Data inserted or updated.");
	}

	public static void main(String[] args) throws Exception {
		System.out.println("Hello");
		// TODO Auto-generated method stub
		System.out.println("Reading competitor 200 from database:");
        Competitor c1 = Competitor.readFromDatabase(200);
        if (c1 != null) {
            System.out.println(c1.getFullDetails());
            System.out.println(c1.getShortDetails());
        }
        
        // Test writing to database
        System.out.println("\nCreating new competitor and saving:");
        Name name = new Name("Emma", "Jane", "Smith");
        int[] scores = {5, 4, 5, 4, 5};
        Competitor c2 = new Competitor(204, name, "Advanced", "UK", 25, scores);
        c2.writeToDatabase();

        
        // Verify it was saved
        Competitor c3 = Competitor.readFromDatabase(204);
        if (c3 != null) {
            System.out.println("Successfully read back:");
            System.out.println(c3.getFullDetails());
        }
	}

}
