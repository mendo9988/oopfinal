package demo;
import java.sql.Connection;
import java.sql.*;
import java.util.ArrayList;

public class CompetitorList {

    private ArrayList<Competitor> competitors;

    public CompetitorList() {
        competitors = new ArrayList<>();
    }
    // ✅ Load ALL competitors in ONE query
    public void loadFromDatabase() {
        String sql = "SELECT * FROM Competitors";

        try (Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/CompetitionDB", "root", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            competitors.clear();

            while (rs.next()) {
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

                int age = 0;
                try {
                    age = rs.getInt("age");
                } catch (SQLException ignored) {}

                Competitor comp = new Competitor(
                        rs.getInt("competitorID"),
                        name,
                        rs.getString("level"),
                        rs.getString("country"),
                        age,
                        scores
                );

                competitors.add(comp);
            }

            System.out.println("Loaded " + competitors.size() + " competitors.");

        } catch (SQLException e) {
            System.out.println("Error loading competitors: " + e.getMessage());
        }
    }

    // ✅ Correct naming
    public Competitor getCompetitorById(int id) {
        for (Competitor comp : competitors) {
            if (comp.getCompetitorId() == id) {
                return comp;
            }
        }
        return null;
    }

    public int getTotalCompetitors() {
        return competitors.size();
    }

    public Competitor getTopCompetitor() {
        if (competitors.isEmpty()) return null;

        Competitor top = competitors.get(0);
        for (Competitor comp : competitors) {
            if (comp.getOverallScore() > top.getOverallScore()) {
                top = comp;
            }
        }
        return top;
    }

    public String getScoreFrequency() {
        int[] frequency = new int[6];

        for (Competitor comp : competitors) {
            for (int score : comp.getScores()) {
                if (score >= 1 && score <= 5) {
                    frequency[score]++;
                }
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("Score:      1   2   3   4   5\n");
        report.append("Frequency:  ");
        for (int i = 1; i <= 5; i++) {
            report.append(String.format("%-4d", frequency[i]));
        }
        report.append("\n");

        return report.toString();
    }
    public String getCompetitorTable() {
        StringBuilder table = new StringBuilder();
        
        table.append(String.format("%-15s %-20s %-15s %-20s %-10s%n",
            "Competitor ID", "Name", "Level", "Scores", "Overall"));
        table.append("--------------------------------------------------------------------------------\n");
        
        for (Competitor comp : competitors) {
            String scoreList = "";
            for (int score : comp.getScores()) {
                scoreList += score + " ";
            }
            
            table.append(String.format("%-15d %-20s %-15s %-20s %-10.1f%n",
                comp.getCompetitorId(),
                comp.getCompetitorname().getFullName(),
                comp.getCompetitorlevel(),
                scoreList.trim(),
                comp.getOverallScore()));
        }
        
        return table.toString();
    }
    
    public String getFullReport() {
        StringBuilder report = new StringBuilder();

        report.append("=== Competition Report ===\n\n");

        report.append("Competitor Table:\n");
        
        report.append(getCompetitorTable()).append("\n");

        report.append("\n");

        Competitor top = getTopCompetitor();
        if (top != null) {
        	report.append("Statistical Summary:\n");
        	report.append("• Total number of competitors: " + getTotalCompetitors() + "\n");;
            report.append("• Competitor with the highest score: ");
            report.append(top.getCompetitorname().getFullName())
                  .append(" with an overall score of ")
                  .append(String.format("%.1f", top.getOverallScore()))
                  .append("\n");
        }

        report.append("• Frequency of Individual Scores:\n");
        report.append(getScoreFrequency());

        return report.toString();
    }
    public static void main(String[] args) throws Exception {
    	CompetitorList c = new CompetitorList();
    	c.loadFromDatabase();
        System.out.println(c.getFullReport());
	}
}