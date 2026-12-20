package ds;

import model.Record;
import java.util.ArrayList;
import java.util.List;

/**

Custom Data Structure maintaining records sorted by ID.
Implements defensive checks and graceful handling of edge cases.
*/
public class CustomSortedList {
private final List<Record> records;

public CustomSortedList() {
this.records = new ArrayList<>();
}

/**
 * Inserts a record maintaining sorted order by ID.
 * Rejects null and duplicate records gracefully.
 */
public boolean insert(Record record) {
    if (record == null) {
        System.err.println("Graceful Warning: Attempted to insert null record. Operation ignored.");
        return false;
    }

    int index = 0;
    while (index < records.size()) {
        if (records.get(index).getId() == record.getId()) {
            System.err.println("Graceful Warning: Duplicate ID (" + record.getId() + ") detected. Insertion skipped.");
            return false;
        }
        if (records.get(index).getId() > record.getId()) {
            break;
        }
        index++;
    }
    records.add(index, record);
    return true;
}

public Record get(int index) {
    if (index < 0 || index >= records.size()) {
        return null; // Graceful degradation on out-of-bounds access
    }
    return records.get(index);
}

public int size() {
    return records.size();
}

public List getAll() {
    return new ArrayList<>(records);
}
}
