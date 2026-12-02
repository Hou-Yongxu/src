import java.util.ArrayList;
import java.util.List;

/**
 * Staff class represents park employee.
 * Can perform inspection on Inspectable items.
 * Extension1: jobTitle
 * Extension2: store inspection history of this staff
 */
public class Staff {
    private final int staffId;
    private final String name;
    private final int age;
    private final String jobTitle;       // extension1
    private final List<String> inspectionHistory;          // extension2

    public Staff(int staffId, String name, int age, String jobTitle) {
        if (age < 16 || age > 70) {
            throw new IllegalArgumentException("Staff age invalid");
        }
        this.staffId = staffId;
        this.name = name;
        this.age = age;
        this.jobTitle = jobTitle;
        this.inspectionHistory = new ArrayList<>();
    }

    public int getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    // 新增getAge，解决Park.java op.getAge()编译报错
    public int getAge() {
        return age;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void performInspection(Inspectable target, String note) {
        target.inspect(note);
        inspectionHistory.add("Inspect " + target + " | note: " + note);
        System.out.println("[STAFF LOG] " + name + " finished inspection for " + target);
    }

    public List<String> getInspectionHistory() {
        return new ArrayList<>(inspectionHistory);
    }

    @Override
    public String toString() {
        return "Staff{id=" + staffId + ", name='" + name + "', age=" + age + ", job='" + jobTitle + "'}";
    }
}
