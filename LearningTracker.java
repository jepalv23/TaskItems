import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * A simple tracker for things you are learning (or want to learn).
 *
 * Run it with:   java LearningTracker.java
 * Topics are saved to learning.txt in the folder you run it from.
 */
public class LearningTracker {

    static final Path FILE = Path.of("learning.txt");
    static final String[] STATUSES = {"Want to learn", "Learning", "Learned"};

    // Each topic is {title, statusNumber}, e.g. {"Proxmox", "1"}
    static List<String[]> topics = new ArrayList<>();
    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        load();
        System.out.println("=== Learning Tracker ===");

        while (true) {
            System.out.println("\n1) Add topic   2) List topics   3) Change status   4) Remove topic   5) Quit");
            System.out.print("Choose: ");
            String choice = in.nextLine().trim();

            switch (choice) {
                case "1" -> addTopic();
                case "2" -> listTopics();
                case "3" -> changeStatus();
                case "4" -> removeTopic();
                case "5" -> {
                    System.out.println("Keep learning!");
                    return;
                }
                default -> System.out.println("Please enter 1-5.");
            }
        }
    }

    static void addTopic() {
        System.out.print("What do you want to learn? ");
        String title = in.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Nothing added.");
            return;
        }
        topics.add(new String[] {title, "0"});
        save();
        System.out.println("Added: " + title);
    }

    static void listTopics() {
        if (topics.isEmpty()) {
            System.out.println("No topics yet. Add one!");
            return;
        }
        for (int i = 0; i < topics.size(); i++) {
            String[] t = topics.get(i);
            System.out.println((i + 1) + ". " + t[0] + "  [" + STATUSES[Integer.parseInt(t[1])] + "]");
        }
    }

    static void changeStatus() {
        listTopics();
        int index = askForNumber("Which topic number? ", topics.size());
        if (index == -1) return;

        System.out.println("1) Want to learn   2) Learning   3) Learned");
        int status = askForNumber("New status? ", 3);
        if (status == -1) return;

        topics.get(index)[1] = String.valueOf(status);
        save();
        System.out.println("Updated.");
    }

    static void removeTopic() {
        listTopics();
        int index = askForNumber("Which topic number to remove? ", topics.size());
        if (index == -1) return;

        System.out.println("Removed: " + topics.remove(index)[0]);
        save();
    }

    // Asks for a number from 1 to max. Returns it as a 0-based index, or -1 if invalid.
    static int askForNumber(String prompt, int max) {
        if (max == 0) return -1;
        System.out.print(prompt);
        try {
            int n = Integer.parseInt(in.nextLine().trim());
            if (n >= 1 && n <= max) return n - 1;
        } catch (NumberFormatException e) {
            // fall through
        }
        System.out.println("That's not a valid choice.");
        return -1;
    }

    static void load() {
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE)) {
                String[] parts = line.split("\\|", 2); // "status|title"
                if (parts.length == 2) topics.add(new String[] {parts[1], parts[0]});
            }
        } catch (IOException e) {
            System.out.println("Could not read " + FILE + ": " + e.getMessage());
        }
    }

    static void save() {
        List<String> lines = new ArrayList<>();
        for (String[] t : topics) lines.add(t[1] + "|" + t[0]);
        try {
            Files.write(FILE, lines);
        } catch (IOException e) {
            System.out.println("Could not save " + FILE + ": " + e.getMessage());
        }
    }
}
