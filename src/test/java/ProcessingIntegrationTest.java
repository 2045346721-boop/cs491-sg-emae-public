import ds.CustomSortedList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import service.ProcessingService;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.parallel.ResourceAccessMode.READ;

@ResourceLock(value = Resources.SYSTEM_ERR, mode = READ)
class ProcessingIntegrationTest {
    private final CustomSortedList store = new CustomSortedList();
    private final ProcessingService service = new ProcessingService(store);

    // IT-01
    @Test
    void storesValidInputsInAscendingIdOrder() {
        assertTrue(service.processAndStore(3, "Third", 30));
        assertTrue(service.processAndStore(1, "First", 10));
        assertTrue(service.processAndStore(2, "Second", 20));

        assertAll(
                () -> assertSame(store, service.getDataStore()),
                () -> assertEquals(3, store.size()),
                () -> assertEquals(1, store.get(0).getId()),
                () -> assertEquals(2, store.get(1).getId()),
                () -> assertEquals(3, store.get(2).getId()),
                () -> assertEquals("Second", store.get(1).getName()));
    }

    // IT-02
    @Test
    void continuesProcessingAfterInvalidIds() {
        assertFalse(service.processAndStore(0, "Zero ID", 90));
        assertFalse(service.processAndStore(-1, "Negative ID", 90));
        assertEquals(0, store.size());

        assertTrue(service.processAndStore(1, "Recovered", 12.50));
        assertAll(
                () -> assertEquals(1, store.size()),
                () -> assertEquals(1, store.get(0).getId()),
                () -> assertEquals(12.50, service.calculateTotalValue()));
    }

    // IT-03
    @Test
    void continuesProcessingAfterNullAndBlankNames() {
        assertFalse(service.processAndStore(2, null, 90));
        assertFalse(service.processAndStore(2, " \t ", 90));
        assertEquals(0, store.size());

        assertTrue(service.processAndStore(2, "Valid name", 7.25));
        assertAll(
                () -> assertEquals(1, store.size()),
                () -> assertEquals("Valid name", store.get(0).getName()),
                () -> assertEquals(7.25, service.calculateTotalValue()));
    }

    // IT-04
    @Test
    void excludesDuplicateFromStorageAndAggregate() {
        assertTrue(service.processAndStore(4, "Original", 33));
        assertFalse(service.processAndStore(4, "Duplicate", 99));

        assertAll(
                () -> assertEquals(1, store.size()),
                () -> assertEquals("Original", store.get(0).getName()),
                () -> assertEquals(33.0, store.get(0).getValue()),
                () -> assertEquals(33.0, service.calculateTotalValue()));
    }

    // IT-05
    @Test
    void returnsZeroForEmptyStore() {
        assertEquals(0.0, service.calculateTotalValue());
        assertEquals(0, store.size());
    }

    // IT-06
    @Test
    void sumsPositiveZeroAndNegativeValues() {
        assertTrue(service.processAndStore(3, "Negative", -4.25));
        assertTrue(service.processAndStore(2, "Zero", 0));
        assertTrue(service.processAndStore(1, "Positive", 10.50));

        assertAll(
                () -> assertEquals(3, store.size()),
                () -> assertEquals(10.50, store.get(0).getValue()),
                () -> assertEquals(0.0, store.get(1).getValue()),
                () -> assertEquals(-4.25, store.get(2).getValue()),
                () -> assertEquals(6.25, service.calculateTotalValue()));
    }
}
