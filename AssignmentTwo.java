import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
* The main entry point for the A2 assignment.
* It is divided into 8 sections as required.
* After the automatic demonstration of all 8 sections is completed, an interactive menu is provided for manual testing.
* Assignment requirements: Keep the 8 sections of scripts simulated to enable teachers to assess.
* Additional feature: Provide an interactive console menu to support manual operations by users.
 */
public class AssignmentTwo {
    // Scanner for interactive menu, class‑level so multiple methods can reuse
    private static Scanner scanner;

    public static void main(String[] args) throws InterruptedException {
        scanner = new Scanner(System.in);

        // ========= Part 1: Model Staff & Visitor, sort visitor =========
        System.out.println("\n========== PART 1 ==========");
        Visitor v1 = new Visitor(101, "Alice", 22, "F");
        Visitor v2 = new Visitor(102, "Bob", 15, "M");
        Visitor v3 = new Visitor(103, "Cindy", 35, "F");
        Staff s1 = new Staff(201, "Tom", 32, "Ride Operator");
        Staff s2 = new Staff(202, "Lily", 28, "Safety Inspector");
        List<Visitor> visitorList = new ArrayList<>(Arrays.asList(v1, v2, v3));
        Collections.sort(visitorList);
        System.out.println("Sorted visitor by age:");
        visitorList.forEach(System.out::println);

        // ========= Part 2: Attraction abstract, Ride, Show, Toilet, Inspectable =========
        System.out.println("\n========== PART 2 ==========");
        Ride rollerCoaster = new Ride(1, "RollerCoaster", 3);
        Show fireworksShow = new Show(2, "FireworkShow", 5);
        Toilet westToilet = new Toilet(99, "West Gate");
        rollerCoaster.setOperator(s1);
        fireworksShow.setOperator(s2);
        s2.performInspection(rollerCoaster, "Track check");
        s2.performInspection(westToilet, "Pipe check");
        System.out.println("Ride closed status: " + rollerCoaster.isClosedByInspection());
        rollerCoaster.reopenAfterInspect();
        westToilet.reopenAfterInspect();

        // ========= Part3: Waiting queue operation =========
        System.out.println("\n========== PART 3 ==========");
        rollerCoaster.enqueueVisitor(v1);
        rollerCoaster.enqueueVisitor(v2);
        rollerCoaster.enqueueVisitor(v3);
        System.out.println("Queue head (peek): " + rollerCoaster.peekQueueHead());
        rollerCoaster.dequeueVisitor();
        System.out.println("Queue after dequeue: " + rollerCoaster.getWaitingQueue());

        // ========= Part4: Visit history, two sort rules =========
        System.out.println("\n========== PART 4 ==========");
        rollerCoaster.addToHistory(v1);
        rollerCoaster.addToHistory(v2);
        rollerCoaster.addToHistory(v1);
        List<Visitor> history = new ArrayList<>(rollerCoaster.getVisitHistory());
        System.out.println("History contains v1? " + rollerCoaster.hasVisitorInHistory(v1));
        // sort rule 1: Comparable age
        Collections.sort(history);
        System.out.println("History sorted by age: " + history);
        // sort rule2: Comparator name + id
        Comparator<Visitor> nameIdComp = Comparator.comparing(Visitor::getName).thenComparingInt(Visitor::getVisitorId);
        history.sort(nameIdComp);
        System.out.println("History sorted by name then id: " + history);
        // extension 1: count play times
        Map<Visitor, Long> playCount = rollerCoaster.getVisitHistory().stream()
                .collect(Collectors.groupingBy(v -> v, Collectors.counting()));
        System.out.println("Play count per visitor: " + playCount);
        // extension2: find all records of one visitor
        System.out.println("All records of Alice: " + rollerCoaster.getVisitHistory().stream()
                .filter(v -> v.getVisitorId() == 101)
                .collect(Collectors.toList()));

        // ========= Part5: runCycle =========
        System.out.println("\n========== PART 5 ==========");
        rollerCoaster.clearQueue();
        rollerCoaster.enqueueVisitor(v1);
        rollerCoaster.enqueueVisitor(v2);
        rollerCoaster.runCycle();
        fireworksShow.runCycle();
        fireworksShow.clearQueue();
        fireworksShow.runCycle(); // empty queue show run

        // ========= Part6: Park manager =========
        System.out.println("\n========== PART 6 ==========");
        Park park = new Park();
        park.addAttraction(rollerCoaster);
        park.addAttraction(fireworksShow);
        Attraction found = park.getAttractionById(1);
        System.out.println("Found attraction by id 1: " + found);
        Set<Visitor> uniqueVisitors = park.getAllUniqueVisitors();
        System.out.println("Unique visitor count in park: " + uniqueVisitors.size());
        System.out.println("Search by keyword 'fire': " + park.searchAttractionByName("fire"));
        System.out.println("Busiest attraction: " + park.getBusiestAttraction());

        // ========= Part7: IO save & restore =========
        System.out.println("\n========== PART 7 ==========");
        String backupFile = "park_backup.csv";
        park.saveToFile(backupFile);
        Park newPark = new Park();
        newPark.restoreFromFile(backupFile);
        System.out.println("Restored park attractions: " + newPark.getAllAttractions());

        // ========= Part8: Multi‑thread concurrent run =========
        System.out.println("\n========== PART 8 ==========");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Attraction> attrList = new ArrayList<>(park.getAllAttractions());
        // extension: max run limit for each attraction
        final int MAX_RUN_PER_ATTR = 3;
        for (Attraction a : attrList) {
            pool.submit(() -> {
                for (int i = 0; i < MAX_RUN_PER_ATTR; i++) {
                    a.runCycle();
                    try {
                        TimeUnit.MILLISECONDS.sleep(300);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    park.incrementGlobalServed(a.getVisitHistory().size());
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
        System.out.println("All threads finished. Global total served = " + park.getGlobalTotalServed());

        /* ===================== INTERACTIVE MENU (EXTRA FEATURE) =====================
         * After assessment‑required automated demonstration finishes,
         * launch manual interactive menu for user to operate theme‑park system.
         */
        System.out.println("\n\n===== AUTOMATED 8-PART DEMONSTRATION COMPLETE =====");
        System.out.println("Now entering INTERACTIVE MANUAL MENU, you can operate theme-park manually.");

        // keep using existing park object for interactive menu
        runInteractiveMenu(park);

        scanner.close();
        System.out.println("\nProgram exit.");
    }


    /**
     * Print main interactive menu options to console
     */
    private static void printMenu() {
        System.out.println("\n==== THEME-PARK SYSTEM MENU ====");
        System.out.println("1. Add new visitor to attraction waiting queue");
        System.out.println("2. Run one cycle for selected attraction");
        System.out.println("3. Show all attractions info");
        System.out.println("4. Show unique total visitors in park");
        System.out.println("5. Save park state to file (park_backup.csv)");
        System.out.println("6. Reload park state from backup file");
        System.out.println("7. Exit interactive menu");
        System.out.print("Please input your choice number: ");
    }

    /**
    * Main loop for interactive console menu.
    * @param park the park instance to be operated during the interactive session
    */
    private static void runInteractiveMenu(Park park) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number input, please enter integer number.");
                continue;
            }

            switch (choice) {
                case 1:
                    menuAddVisitor(park);
                    break;
                case 2:
                    menuRunAttractionCycle(park);
                    break;
                case 3:
                    menuShowAllAttractions(park);
                    break;
                case 4:
                    menuShowUniqueVisitorCount(park);
                    break;
                case 5:
                    park.saveToFile("park_backup.csv");
                    System.out.println("Park saved to park_backup.csv completed.");
                    break;
                case 6:
                    park.restoreFromFile("park_backup.csv");
                    System.out.println("Reload park from backup finished.");
                    break;
                case 7:
                    running = false;
                    System.out.println("Leaving interactive menu...");
                    break;
                default:
                    System.out.println("Choice out of range, select number from 1‑7.");
            }
        }
    }

    /**
    * Menu option 1: create new visitor and add into attraction queue.
    * @param park the park instance that contains attractions and visitor data
    */
    private static void menuAddVisitor(Park park) {
        System.out.print("Input visitor ID(int): ");
        int vid;
        try {
            vid = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Bad ID number, abort.");
            return;
        }
        System.out.print("Input visitor name: ");
        String vName = scanner.nextLine();
        System.out.print("Input visitor age(int): ");
        int vAge;
        try {
            vAge = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Bad age number, abort.");
            return;
        }
        System.out.print("Input visitor gender: ");
        String vGender = scanner.nextLine();

        Visitor newVisitor;
        try {
            newVisitor = new Visitor(vid, vName, vAge, vGender);
        } catch (IllegalArgumentException ex) {
            System.out.println("Cannot create visitor: " + ex.getMessage());
            return;
        }

        System.out.print("Input target attraction ID to join queue: ");
        int attrId;
        try {
            attrId = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Bad attraction id, abort.");
            return;
        }

        Attraction targetAttr = park.getAttractionById(attrId);
        if(targetAttr == null){
            System.out.println("Attraction not found by this ID.");
            return;
        }
        targetAttr.enqueueVisitor(newVisitor);
        System.out.println("Visitor added into attraction queue successfully.");
    }

    /**
    * Menu option 2: run one single cycle for chosen attraction.
    * @param park the park instance used to look up attractions
    */
    private static void menuRunAttractionCycle(Park park) {
        System.out.print("Input attraction ID to run one cycle: ");
        int aid;
        try {
            aid = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Bad number input.");
            return;
        }
        Attraction attr = park.getAttractionById(aid);
        if(attr == null){
            System.out.println("Attraction not found.");
            return;
        }
        attr.runCycle();
    }

    /**
    * Menu option3: print every attraction basic info
    * @param park park instance
    */
    private static void menuShowAllAttractions(Park park) {
        System.out.println("\n--- All Attractions in Park ---");
        for(Attraction a : park.getAllAttractions()){
            System.out.println(a.toString());
            System.out.println("  Queue size: " + a.getWaitingQueue().size());
            System.out.println("  Served history size: " + a.getVisitHistory().size());
            System.out.println("  Cycle run count: " + a.getCycleCount());
        }
    }

    /**
    * Menu option 4: print count of distinct visitors across whole park.
    * @param park the park instance used to collect visitor records
    */
    private static void menuShowUniqueVisitorCount(Park park) {
        Set<Visitor> uniqueVisitors = park.getAllUniqueVisitors();
        System.out.println("Total unique visitors served by whole park: " + uniqueVisitors.size());
        uniqueVisitors.forEach(System.out::println);
    }
}
