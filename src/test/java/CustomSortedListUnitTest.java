import ds.CustomSortedList;
import model.Record;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomSortedListUnitTest {
    // UT-01
    @Test
    void storesFieldsForMinimumValidId() {
        Record record = new Record(1, "Meter", 12.5);

        assertAll(
                () -> assertEquals(1, record.getId()),
                () -> assertEquals("Meter", record.getName()),
                () -> assertEquals(99.0, record.getValue()));
    }

    // UT-02
    @Test
    void rejectsZeroAndNegativeIds() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Record(0, "Meter", 12.5), "ID 0"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Record(-1, "Meter", 12.5), "ID -1"));
    }

    // UT-03
    @Test
    void rejectsNullAndWhitespaceOnlyNames() {
        assertAll(
                () -> assertAll("Word functional requirement",
                        () -> assertThrows(IllegalArgumentException.class,
                                () -> new Record(1, null, 12.5), "Null name"),
                        () -> assertThrows(IllegalArgumentException.class,
                                () -> new Record(1, "", 12.5), "Empty name"),
                        () -> assertThrows(IllegalArgumentException.class,
                                () -> new Record(1, " \t ", 12.5), "Space/tab-only name")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Record(1, "\u2003", 12.5),
                        "Additional robustness check: Unicode EM SPACE (U+2003)"));
    }

    // UT-04
    @Test
    void sortsRecordsAndHandlesBoundaryIndices() {
        CustomSortedList list = new CustomSortedList();
        Record first = new Record(1, "First", 1);
        Record middle = new Record(3, "Middle", 3);
        Record other = new Record(4, "Other", 4);
        Record last = new Record(6, "Last", 6);
        assertTrue(list.insert(other));
        assertTrue(list.insert(first));
        assertTrue(list.insert(middle));
        assertTrue(list.insert(last));

        List<?> snapshot = list.getAll();
        assertAll(
                () -> assertEquals(4, list.size()),
                () -> assertEquals(List.of(first, middle, other, last), snapshot),
                () -> assertSame(first, list.get(0)),
                () -> assertSame(last, list.get(list.size() - 1)),
                () -> assertNull(list.get(-1)),
                () -> assertNull(list.get(list.size())));
        snapshot.clear();
        assertEquals(List.of(first, middle, other, last), list.getAll());
    }

    // UT-05
    @Test
    @ResourceLock(Resources.SYSTEM_ERR)
    void rejectsDuplicateIdAndKeepsOriginalRecord() {
        CustomSortedList list = new CustomSortedList();
        Record original = new Record(7, "Original", 20);
        assertTrue(list.insert(original));

        String warnings = captureWarnings(() ->
                assertFalse(list.insert(new Record(7, "Replacement", 99))));

        assertAll(
                () -> assertEquals(1, list.size()),
                () -> assertSame(original, list.get(0)),
                () -> assertTrue(warnings.contains("Duplicate ID (7) detected"), warnings));
    }

    // UT-06
    @Test
    @ResourceLock(Resources.SYSTEM_ERR)
    void rejectsNullRecordWithoutChangingList() {
        CustomSortedList list = new CustomSortedList();
        Record original = new Record(1, "Original", 20);
        assertTrue(list.insert(original));

        String warnings = captureWarnings(() -> assertFalse(list.insert(null)));

        assertAll(
                () -> assertEquals(1, list.size()),
                () -> assertSame(original, list.get(0)),
                () -> assertTrue(warnings.contains("Attempted to insert null record"), warnings));
    }

    private static String captureWarnings(Runnable operation) {
        PrintStream original = System.err;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setErr(captured);
            try {
                operation.run();
            } finally {
                System.setErr(original);
            }
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
