package model;

/**
 * Represents a single data record containing an ID, a name, and a numeric value.
 */
public class Record {
    private final int id;
    private final String name;
    private final double value;

    public Record(int id, String name, double value) {
        if (id <= 0) {
            throw new IllegalArgumentException("Record ID must be positive.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Record name cannot be null or empty.");
        }
        this.id = id;
        this.name = name;
        this.value = value;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getValue() { return value; }

    @Override
    public String toString() {
        return String.format("[ID: %03d | Name: %-12s | Value: %8.2f]", id, name, value);
    }
}
