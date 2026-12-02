import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract Attraction class, parent of Ride and Show.
 * Shared queue, history, operator, cycle counter.
 */
public abstract class Attraction {
    private final int attractionId;
    private final String attractionName;
    private final Queue<Visitor> waitingQueue;
    private final List<Visitor> visitHistory;
    private Staff operator;
    private final int maxPerCycle;
    protected int cycleCount;

    /**
     * Constructor for abstract Attraction
     * @param attractionId unique attraction identifier
     * @param attractionName name of attraction
     * @param maxPerCycle max visitors handled for each run cycle
     */
    public Attraction(int attractionId, String attractionName, int maxPerCycle) {
        this.attractionId = attractionId;
        this.attractionName = attractionName;
        this.maxPerCycle = maxPerCycle;
        // Java 8 没有 synchronizedQueue，原始LinkedList，后续操作手动加锁
        this.waitingQueue = new LinkedList<>();
        this.visitHistory = Collections.synchronizedList(new ArrayList<>());
        this.operator = null;
        this.cycleCount = 0;
    }

    /**
     * Assign or replace staff operator for attraction
     * @param operator staff member operating this attraction
     */
    public void setOperator(Staff operator) {
        this.operator = operator;
        System.out.println("[ATTRACTION] " + attractionName + " new operator: " + (operator == null ? "NONE" : operator.getName()));
    }

    public Staff getOperator() {
        return operator;
    }

    public int getAttractionId() {
        return attractionId;
    }

    public String getAttractionName() {
        return attractionName;
    }

    public int getMaxPerCycle() {
        return maxPerCycle;
    }

    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * Return a copy of waiting queue, Java8 no unmodifiableQueue
     * @return read‑only copy queue
     */
    public Queue<Visitor> getWaitingQueue() {
        synchronized (waitingQueue) {
            return new LinkedList<>(waitingQueue);
        }
    }

    /**
     * Return unmodifiable view of visit history list.
     * @return read‑only list of served visitors
     */
    public List<Visitor> getVisitHistory() {
        synchronized (visitHistory) {
            return Collections.unmodifiableList(new ArrayList<>(visitHistory));
        }
    }

    /**
     * Add visitor into waiting queue
     * @param v target visitor
     * @return true if add success, false for null visitor
     */
    public boolean enqueueVisitor(Visitor v) {
        if (v == null) return false;
        synchronized (waitingQueue) {
            waitingQueue.offer(v);
        }
        System.out.println("[QUEUE] " + v.getName() + " joined queue of " + attractionName);
        return true;
    }

    /**
     * Remove front visitor from queue
     * @return next visitor or null when queue empty
     */
    public Visitor dequeueVisitor() {
        Visitor v;
        synchronized (waitingQueue) {
            v = waitingQueue.poll();
        }
        if (v != null) {
            System.out.println("[QUEUE] " + v.getName() + " left queue of " + attractionName);
        }
        return v;
    }

    /**
     * Extension 1: peek queue head without removing element
     * @return front visitor or null
     */
    public Visitor peekQueueHead() {
        synchronized (waitingQueue) {
            return waitingQueue.peek();
        }
    }

    /**
     * Extension 2: clear all visitors in waiting queue
     */
    public void clearQueue() {
        synchronized (waitingQueue) {
            waitingQueue.clear();
        }
        System.out.println("[QUEUE] Queue cleared for " + attractionName);
    }

    /**
     * Append visitor into served‑visit history
     * @param v visitor being recorded
     */
    public void addToHistory(Visitor v) {
        synchronized (visitHistory) {
            visitHistory.add(v);
        }
    }

    /**
     * Check if visitor already exists inside visit history
     * @param v target visitor
     * @return true if contained
     */
    public boolean hasVisitorInHistory(Visitor v) {
        synchronized (visitHistory) {
            return visitHistory.contains(v);
        }
    }

    /**
     * Abstract method: judge whether attraction can start one cycle
     * @return true if ready to run
     */
    public abstract boolean canRunCycle();

    /**
     * Abstract method: execute one operation cycle for attraction
     */
    public abstract void runCycle();

    @Override
    public String toString() {
        return "Attraction{id=" + attractionId + ", name='" + attractionName + "'}";
    }
}


