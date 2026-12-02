import java.util.Date;

/**
 * Ride attraction, implements Inspectable.
 * Rule: can run only if operator exists, queue not empty, not closed.
 * Extension 1: inspection note
 * Extension 2: inspection timestamp
 */
public class Ride extends Attraction implements Inspectable {
    private boolean closedForInspect;
    private String lastInspectNote;
    private long lastInspectTs;

    public Ride(int attractionId, String attractionName, int maxPerCycle) {
        super(attractionId, attractionName, maxPerCycle);
        closedForInspect = false;
        lastInspectNote = "";
        lastInspectTs = 0;
    }

    @Override
    public void inspect(String note) {
        closedForInspect = true;
        lastInspectNote = note;
        lastInspectTs = new Date().getTime();
        System.out.println("[INSPECT] Ride " + getAttractionName() + " is now closed for inspection");
    }

    @Override
    public boolean isClosedByInspection() {
        return closedForInspect;
    }

    @Override
    public String getLastInspectionNote() {
        return lastInspectNote;
    }

    @Override
    public long getLastInspectTimeStamp() {
        return lastInspectTs;
    }

    public void reopenAfterInspect() {
        closedForInspect = false;
        System.out.println("[INSPECT] Ride " + getAttractionName() + " reopened");
    }

    @Override
    public boolean canRunCycle() {
        return getOperator() != null && !getWaitingQueue().isEmpty() && !closedForInspect;
    }

    @Override
    public void runCycle() {
        if (!canRunCycle()) {
            System.out.println("[RUN] Ride " + getAttractionName() + " cannot run. Check operator/queue/inspect status.");
            return;
        }
        int take = Math.min(getMaxPerCycle(), getWaitingQueue().size());
        System.out.println("[RUN CYCLE] Ride " + getAttractionName() + " starting, take " + take + " visitors");
        for (int i = 0; i < take; i++) {
            Visitor v = dequeueVisitor();
            addToHistory(v);
        }
        cycleCount++;
        System.out.println("[RUN CYCLE] Ride " + getAttractionName() + " finished cycle " + cycleCount);
    }
}
