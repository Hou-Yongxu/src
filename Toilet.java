import java.util.Date;

/**
 * Toilet is not Attraction, standalone class, implements Inspectable.
 */
public class Toilet implements Inspectable {
    private final int toiletId;
    private final String location;
    private boolean closedForInspect;
    private String lastInspectNote;
    private long lastInspectTs;

    public Toilet(int toiletId, String location) {
        this.toiletId = toiletId;
        this.location = location;
        closedForInspect = false;
        lastInspectNote = "";
        lastInspectTs = 0;
    }

    @Override
    public void inspect(String note) {
        closedForInspect = true;
        lastInspectNote = note;
        lastInspectTs = new Date().getTime();
        System.out.println("[INSPECT] Toilet at " + location + " closed for inspection");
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
        System.out.println("[INSPECT] Toilet at " + location + " reopened");
    }

    @Override
    public String toString() {
        return "Toilet{id=" + toiletId + ", location='" + location + "'}";
    }
}
