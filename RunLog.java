import java.time.LocalDateTime;

/**
 * Helper log record for run cycle. Extension for Part5
 */
public class RunLog {
    private final String attractionName;
    private final int cycleNo;
    private final LocalDateTime time;
    private final int servedCount;

    public RunLog(String attractionName, int cycleNo, int servedCount) {
        this.attractionName = attractionName;
        this.cycleNo = cycleNo;
        this.time = LocalDateTime.now();
        this.servedCount = servedCount;
    }

    @Override
    public String toString() {
        return "RunLog[" + attractionName + " | cycle:" + cycleNo + " | time:" + time + " | served:" + servedCount + "]";
    }
}
