import java.util.Objects;

/**
 * Visitor class represents a park visitor.
 * Implements Comparable for age sorting.
 * Extension 1: gender field
 * Extension 2: validate age range in constructor
 */
public class Visitor implements Comparable<Visitor> {
    private final int visitorId;
    private final String name;
    private final int age;
    private final String gender; // extension 1

    public Visitor(int visitorId, String name, int age, String gender) {
        if (age < 0 || age > 120) {            // extension 2: age validation
            throw new IllegalArgumentException("Age must be between 0 and 120");
        }
        this.visitorId = visitorId;
        this.name = name;
        this.age = age;
        this.gender = gender;
    }

    public int getVisitorId() {
        return visitorId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.age, other.age);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Visitor visitor = (Visitor) o;
        return visitorId == visitor.visitorId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(visitorId);
    }

    @Override
    public String toString() {
        return "Visitor{id=" + visitorId + ", name='" + name + "', age=" + age + ", gender='" + gender + "'}";
    }
}
