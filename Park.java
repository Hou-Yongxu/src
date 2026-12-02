import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Park manager class. Store attractions, save/load to CSV file.
 * Extension 1: search attraction by name keyword
 * Extension 2: find busiest attraction
 */
public class Park {
    private final Map<Integer, Attraction> attractionMap;
    private final AtomicInteger globalTotalServed; // thread safe counter

    public Park() {
        attractionMap = new HashMap<>();
        globalTotalServed = new AtomicInteger(0);
    }

    public void addAttraction(Attraction a) {
        attractionMap.put(a.getAttractionId(), a);
        System.out.println("[PARK] Added attraction: " + a.getAttractionName());
    }

    public Attraction getAttractionById(int id) {
        return attractionMap.get(id);
    }

    // extension 1: fuzzy search by name
    public List<Attraction> searchAttractionByName(String keyword) {
        return attractionMap.values().stream()
                .filter(a -> a.getAttractionName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    // extension 2: find busiest (most total served visitors)
    public Attraction getBusiestAttraction() {
        Attraction res = null;
        int max = -1;
        for (Attraction a : attractionMap.values()) {
            List<Visitor> hist = a.getVisitHistory();
            int total = hist.size();
            if (total > max) {
                max = total;
                res = a;
            }
        }
        return res;
    }

    public Set<Visitor> getAllUniqueVisitors() {
        Set<Visitor> set = new HashSet<>();
        for (Attraction a : attractionMap.values()) {
            List<Visitor> history = a.getVisitHistory();
            set.addAll(history);
        }
        return set;
    }

    public void incrementGlobalServed(int num) {
        globalTotalServed.addAndGet(num);
    }

    public int getGlobalTotalServed() {
        return globalTotalServed.get();
    }

    public Collection<Attraction> getAllAttractions() {
        return attractionMap.values();
    }

    // ====== IO Save & Restore Part7 FIXED VERSION (Java8) =====
    public boolean saveToFile(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("# PARK BACKUP " + new Date()); // extension: timestamp header
            for (Attraction a : attractionMap.values()) {
                pw.println("ATTR," + a.getAttractionId() + "," + a.getAttractionName() + ","
                        + a.getClass().getSimpleName() + "," + a.getMaxPerCycle());

                Staff op = a.getOperator();
                if (op != null) {
                    pw.println("STAFF," + op.getStaffId() + "," + op.getName() + "," + op.getAge() + "," + op.getJobTitle());
                }

                Queue<Visitor> q = a.getWaitingQueue();
                for (Visitor v : q) {
                    pw.println("QUEUE," + v.getVisitorId() + "," + v.getName() + "," + v.getAge() + "," + v.getGender());
                }

                List<Visitor> hist = a.getVisitHistory();
                for (Visitor v : hist) {
                    pw.println("HIST," + v.getVisitorId() + "," + v.getName() + "," + v.getAge() + "," + v.getGender());
                }
            }
            System.out.println("[IO] Backup saved to " + filePath);
            return true;
        } catch (IOException e) {
            System.out.println("[IO ERROR] Failed save: " + e.getMessage());
            return false;
        }
    }

    public boolean restoreFromFile(String filePath) {
        File f = new File(filePath);
        if (!f.exists()) {
            System.out.println("[IO ERROR] File not found");
            return false;
        }
        Map<Integer, Attraction> tempMap = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            Attraction currentAttr = null;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#") || line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 2) {
                    writeBadLineLog(line);
                    continue;
                }
                String type = parts[0];
                switch (type) {
                    case "ATTR":
                        if (parts.length < 5) {
                            writeBadLineLog(line);
                            currentAttr = null;
                            break;
                        }
                        int aid = Integer.parseInt(parts[1]);
                        String aname = parts[2];
                        String cls = parts[3];
                        int maxCycle = Integer.parseInt(parts[4]);
                        if (cls.equals("Ride")) {
                            currentAttr = new Ride(aid, aname, maxCycle);
                        } else if (cls.equals("Show")) {
                            currentAttr = new Show(aid, aname, maxCycle);
                        } else {
                            System.out.println("[IO WARNING] Unknown attraction class: " + cls);
                            currentAttr = null;
                            break;
                        }
                        tempMap.put(aid, currentAttr);
                        break;
                    case "STAFF":
                        if (currentAttr == null || parts.length < 5) {
                            writeBadLineLog(line);
                            break;
                        }
                        Staff s = new Staff(Integer.parseInt(parts[1]), parts[2],
                                Integer.parseInt(parts[3]), parts[4]);
                        currentAttr.setOperator(s);
                        break;
                    case "QUEUE":
                        if (currentAttr == null || parts.length < 5) {
                            writeBadLineLog(line);
                            break;
                        }
                        Visitor vq = new Visitor(Integer.parseInt(parts[1]), parts[2],
                                Integer.parseInt(parts[3]), parts[4]);
                        currentAttr.enqueueVisitor(vq);
                        break;
                    case "HIST":
                        if (currentAttr == null || parts.length < 5) {
                            writeBadLineLog(line);
                            break;
                        }
                        Visitor vh = new Visitor(Integer.parseInt(parts[1]), parts[2],
                                Integer.parseInt(parts[3]), parts[4]);
                        currentAttr.addToHistory(vh);
                        break;
                    default:
                        writeBadLineLog(line);
                        break;
                }
            }
            attractionMap.clear();
            attractionMap.putAll(tempMap);
            System.out.println("[IO] Restore finished, loaded attractions count: " + attractionMap.size());
            return true;
        } catch (NumberFormatException e) {
            System.out.println("[IO ERROR] Number parse error during restore: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("[IO ERROR] Load exception: " + e.getMessage());
            return false;
        }
    }

    /** Helper: write corrupted line to error.log */
    private void writeBadLineLog(String line) {
        try (PrintWriter errPw = new PrintWriter(new FileWriter("error.log", true))) {
            errPw.println("BAD LINE: " + line);
        } catch (IOException ignored) {
        }
        System.out.println("[IO WARNING] Skipping malformed line >> " + line);
    }
}

