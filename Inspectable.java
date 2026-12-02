/**
 * Inspectable interface for objects that can be safety checked.
 * Ride and Toilet implement this. Show cannot be inspected.
 * Extension1: store inspection note
 * Extension2: keep inspection timestamp record
 */
public interface Inspectable {
    void inspect(String note);
    boolean isClosedByInspection();
    String getLastInspectionNote(); // extension1
    long getLastInspectTimeStamp(); // extension2
}
