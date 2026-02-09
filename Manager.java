package demo;
import java.util.Scanner;
public class Manager {
	private CompetitorList competitorList;
	private Scanner sc;
	
	public Manager() {
		competitorList = new CompetitorList();
		sc = new Scanner(System.in);
	}
	
	public void run() throws Exception {
		System.out.println("Loading competitors from database...");
		competitorList.loadFromDatabase();
		
		
		boolean running = true;
		while (running) {
			System.out.println("\n=== Competitor Manager===");
			System.out.println("1. View full report");
			System.out.println("2. Search competitor by ID");
			System.out.println("3. Exit");
			System.out.println("Enter choice: ");
			
			try {
				int choice = sc.nextInt();
				sc.nextLine();
				
				switch (choice) {
				case 1:
					competitorList.getFullReport();
					break;
					
				case 2:
					System.out.print("Enter competitor ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();

                    Competitor c = competitorList.getCompetitorById(id);
                    if (c != null) {
                        System.out.println(c.getFullDetails());
                    } else {
                        System.out.println("Competitor not found.");
                    }
                    
					break;
				case 3:
					running = false;
					System.out.println("Goodbye!");
					break;
				default:
					System.out.println("Invalid choice . Enter a number");
				}		
			} catch (Exception e) {
				System.out.println("Error" + e);
				sc.nextLine(); // clear bad input
				
			}
		}
	}
	public static void main(String[] args) throws Exception {
		Manager manager = new Manager();
        manager.run();

	}

}
