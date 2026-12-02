import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Main entry of A2 assignment.
 * Divided into 8 parts as requirement.
 */
public class AssignmentTwo {
    public static void main(String[] args) throws InterruptedException {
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

        // ========= Part8: Multi-thread concurrent run =========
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
    }
}






