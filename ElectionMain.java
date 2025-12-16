
package Election;

import java.util.Scanner;

public class ElectionMain {

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {

            ElectionService.initializeVoteCSV(sc);

            while (true) {
                System.out.println("----- Election Menu -----");
                System.out.println("1. Add Vote (with voter details)");
                System.out.println("2. Show Total Votes");
                System.out.println("3. Show Winner");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");

                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        ElectionService.addVoteWithVoter(sc);
                        break;
                    case 2:
                        ElectionService.showTotals();
                        break;
                    case 3:
                        ElectionService.showWinner();
                        break;
                    case 4:
                        System.out.println("Exiting... Data saved permanently.");
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
