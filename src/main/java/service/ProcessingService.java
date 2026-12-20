package service;

import ds.CustomSortedList;
import model.Record;

/**
 * Service class handling data processing and business logic (Integration Level target).
 */
public class ProcessingService {
    private final CustomSortedList dataStore;

    public ProcessingService(CustomSortedList dataStore) {
        this.dataStore = dataStore;
    }

    public boolean processAndStore(int id, String name, double value) {
        try {
            Record rec = new Record(id, name, value);
            return dataStore.insert(rec);
        } catch (IllegalArgumentException e) {
            System.err.println("Graceful Degradation Notice: Invalid input record rejected -> " + e.getMessage());
            return false;
        }
    }

    public double calculateTotalValue() {
        double total = 0.0;
        for (int i = 0; i < dataStore.size(); i++) {
            Record r = dataStore.get(i);
            if (r != null) {
                total += r.getValue();
            }
        }
        return total;
    }

    public CustomSortedList getDataStore() {
        return dataStore;
    }
}
