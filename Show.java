/**
 * Show attraction. NOT Inspectable.
 * Rule: can run with operator even queue empty.
 */
public class Show extends Attraction {

    public Show(int attractionId, String attractionName, int maxPerCycle) {
        super(attractionId, attractionName, maxPerCycle);
    }

    @Override
    public boolean canRunCycle() {
        return getOperator() != null;
    }

    @Override
    public void runCycle() {
        if (!canRunCycle()) {
            System.out.println("[RUN] Show " + getAttractionName() + " cannot run, no operator.");
            return;
        }
        int take = Math.min(getMaxPerCycle(), getWaitingQueue().size());
        System.out.println("[RUN CYCLE] Show " + getAttractionName() + " starting, take " + take + " visitors (empty queue allowed)");
        for (int i = 0; i < take; i++) {
            Visitor v = dequeueVisitor();
            addToHistory(v);
        }
        cycleCount++;
        System.out.println("[RUN CYCLE] Show " + getAttractionName() + " finished cycle " + cycleCount);
    }
}
