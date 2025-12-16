package Election;

import java.io.*;
import java.util.*;

public class ElectionService {

    static final String VOTE_FILE = "Elecionsvote.csv";
    static final String VOTER_FILE = "Electionvoters.csv";
    static final String RESULT_FILE = "Electionresult.txt";

    public static void initializeVoteCSV(Scanner sc) throws Exception {

        File file = new File(VOTE_FILE);
        if (file.exists() && file.length() > 0) {
            System.out.println("Election data already exists.");
            return;
        }

        System.out.println("Initializing Election Data");

        System.out.print("Enter number of parties: ");
        int partyCount = sc.nextInt();
        sc.nextLine();

        String[] parties = new String[partyCount];
        Set<String> partySet = new HashSet<>();

        for (int i = 0; i < partyCount; ) {
            System.out.print("Enter party name: ");
            String party = sc.nextLine();

            if (partySet.contains(party.toLowerCase())) {
                System.out.println("Duplicate party! Enter again.");
            } else {
                partySet.add(party.toLowerCase());
                parties[i++] = party;
            }
        }

        System.out.print("Enter number of booths: ");
        int boothCount = sc.nextInt();

        Set<String> boothSet = new HashSet<>();
        FileWriter fw = new FileWriter(file);

        fw.write("Booth");
        for (String p : parties) fw.write("," + p);
        fw.write("\n");

        for (int i = 0; i < boothCount; ) {
            System.out.print("Enter booth number: ");
            String booth = sc.next();

            if (boothSet.contains(booth)) {
                System.out.println("Duplicate booth! Enter again.");
            } else {
                boothSet.add(booth);
                fw.write(booth);
                for (int j = 0; j < partyCount; j++) fw.write(",0");
                fw.write("\n");
                i++;
            }
        }
        fw.close();
        System.out.println("Election initialized successfully.");
    }

    public static void initializeVoterCSV() throws Exception {
        File file = new File(VOTER_FILE);
        if (file.exists() && file.length() > 0) return;

        PrintWriter pw = new PrintWriter(new FileWriter(file));
        pw.println("VoterID,Name,Age,Booth");
        pw.close();
    }

    public static void addVoteWithVoter(Scanner sc) throws Exception {

        initializeVoterCSV();

        System.out.print("Enter Voter ID: ");
        String voterId = sc.next();

        if (isDuplicateVoter(voterId)) {
            System.out.println("Duplicate voter detected! Vote rejected.");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.next();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();

        if (age < 18) {
            System.out.println("Underage voter! Vote rejected.");
            return;
        }

        List<String[]> data = readCSV(VOTE_FILE);
        if (data.isEmpty()) {
            System.out.println("Election data not initialized.");
            return;
        }

        String[] header = data.get(0);

        showAvailableBooths(data);
        System.out.print("Enter Booth Number: ");
        String booth = sc.next();

        showAvailableParties(header);
        System.out.print("Enter Party Name: ");
        String party = sc.next();

        boolean voteAdded = addVoteToCSV(booth, party);

        if (voteAdded) {
            saveVoter(voterId, name, age, booth);
            System.out.println("Vote added successfully!");
        }
    }

    private static void showAvailableBooths(List<String[]> data) {
        System.out.print("Available Booths: ");
        for (int i = 1; i < data.size(); i++) {
            System.out.print(data.get(i)[0]);
            if (i < data.size() - 1) System.out.print(", ");
        }
        System.out.println();
    }

    private static void showAvailableParties(String[] header) {
        System.out.print("Available Parties: ");
        for (int i = 1; i < header.length; i++) {
            System.out.print(header[i]);
            if (i < header.length - 1) System.out.print(", ");
        }
        System.out.println();
    }

    private static boolean addVoteToCSV(String booth, String party) throws Exception {

        List<String[]> data = readCSV(VOTE_FILE);
        String[] header = data.get(0);

        int partyIndex = -1;
        for (int i = 1; i < header.length; i++) {
            if (header[i].equalsIgnoreCase(party)) {
                partyIndex = i;
                break;
            }
        }

        if (partyIndex == -1) {
            System.out.println("Invalid party!");
            return false;
        }

        for (int i = 1; i < data.size(); i++) {
            if (data.get(i)[0].equals(booth)) {
                int votes = Integer.parseInt(data.get(i)[partyIndex]);
                data.get(i)[partyIndex] = String.valueOf(votes + 1);
                writeCSV(VOTE_FILE, data);
                return true;
            }
        }

        System.out.println("Invalid booth!");
        return false;
    }

    private static boolean isDuplicateVoter(String voterId) throws Exception {

        BufferedReader br = new BufferedReader(new FileReader(VOTER_FILE));
        String line;
        while ((line = br.readLine()) != null) {
            String[] row = line.split(",");
            if (row[0].equalsIgnoreCase(voterId)) {
                br.close();
                return true;
            }
        }
        br.close();
        return false;
    }

    private static void saveVoter(String voterId, String name, int age, String booth) throws Exception {

        PrintWriter pw = new PrintWriter(new FileWriter(VOTER_FILE, true));
        pw.println(voterId + "," + name + "," + age + "," + booth);
        pw.close();
    }

    public static void showTotals() throws Exception {

        List<String[]> data = readCSV(VOTE_FILE);
        String[] header = data.get(0);
        int[] totals = new int[header.length];

        for (int i = 1; i < data.size(); i++)
            for (int j = 1; j < header.length; j++)
                totals[j] += Integer.parseInt(data.get(i)[j]);

        PrintWriter pw = new PrintWriter(new FileWriter(RESULT_FILE, false));

        System.out.println("\n--- Total Votes ---");
        for (int j = 1; j < header.length; j++) {
            String line = header[j] + ": " + totals[j];
            System.out.println(line);
            pw.println(line);
        }
        pw.close();
    }

    public static void showWinner() throws Exception {

        List<String[]> data = readCSV(VOTE_FILE);
        String[] header = data.get(0);
        int[] totals = new int[header.length];

        for (int i = 1; i < data.size(); i++)
            for (int j = 1; j < header.length; j++)
                totals[j] += Integer.parseInt(data.get(i)[j]);

        int max = -1;
        String winner = "";

        for (int j = 1; j < header.length; j++) {
            if (totals[j] > max) {
                max = totals[j];
                winner = header[j];
            }
        }

        String result = "Winner: " + winner + " with " + max + " votes";
        System.out.println(result);

        PrintWriter pw = new PrintWriter(new FileWriter(RESULT_FILE, true));
        pw.println(result);
        pw.close();
    }

   
    private static List<String[]> readCSV(String fileName) throws Exception {

        List<String[]> data = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(fileName));
        String line;

        while ((line = br.readLine()) != null) {
            if (!line.trim().isEmpty())
                data.add(line.split(","));
        }
        br.close();
        return data;
    }

    private static void writeCSV(String fileName, List<String[]> data) throws Exception {

        PrintWriter pw = new PrintWriter(new FileWriter(fileName));
        for (String[] row : data)
            pw.println(String.join(",", row));
        pw.close();
    }
}
