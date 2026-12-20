import ds.CustomSortedList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import service.ProcessingService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.parallel.ResourceAccessMode.READ;

class SystemEndToEndTest {
    private static final String REPORT_NAME = "System_Execution_Report.txt";
    private static final String RULE = "--------------------------------------------------";
    private static final String TITLE = "               PROCESSED RECORDS REPORT           ";

    private static final String SAMPLE_REPORT = expectedReport(
            String.join("\n",
                    " Record 1: [ID: 101 | Name: Beta Item    | Value:   200.00]",
                    " Record 2: [ID: 102 | Name: Alpha Item   | Value:   150.50]",
                    " Record 3: [ID: 104 | Name: Gamma Item   | Value:    75.25]"),
            3, "425.75");

    // ST-01
    @Test
    @ResourceLock(Resources.LOCALE)
    void formatsEmptyReportWithZeroCountAndTotal() {
        ProcessingService service = new ProcessingService(new CustomSortedList());

        assertEquals(expectedReport(" [No valid records found]", 0, "0.00"),
                formatReportInUsLocale(service));
    }

    // ST-02
    @Test
    @ResourceLock(Resources.LOCALE)
    @ResourceLock(value = Resources.SYSTEM_ERR, mode = READ)
    void formatsOnlyAcceptedRecordsInSortedOrder() {
        ProcessingService service = new ProcessingService(new CustomSortedList());
        assertTrue(service.processAndStore(3, "Debit", -2.50));
        assertTrue(service.processAndStore(1, "Credit", 7.75));
        assertFalse(service.processAndStore(1, "Duplicate", 999));
        assertFalse(service.processAndStore(4, " ", 99));
        assertTrue(service.processAndStore(2, "Zero", 0));

        String expectedRows = String.join("\n",
                " Record 1: [ID: 001 | Name: Credit       | Value:     7.75]",
                " Record 2: [ID: 002 | Name: Zero         | Value:     0.00]",
                " Record 3: [ID: 003 | Name: Debit        | Value:    -2.50]");
        assertEquals(expectedReport(expectedRows, 3, "5.25"), formatReportInUsLocale(service));
    }

    // ST-03
    @Test
    void mainReportsBadInputsAndStillPrintsSummary(@TempDir Path directory) throws Exception {
        MainRun run = runMain(directory);

        assertAll(
                () -> assertEquals(0, run.exitCode(), run.stderr()),
                () -> assertTrue(run.stdout().contains("CS 491 PROJECT: SYSTEM EXECUTION DEMO"), run.stdout()),
                () -> assertTrue(run.stdout().contains(SAMPLE_REPORT), run.stdout()),
                () -> assertTrue(run.stderr().contains("Duplicate ID (101) detected"), run.stderr()),
                () -> assertTrue(run.stderr().contains(
                        "Invalid input record rejected -> Record ID must be positive."), run.stderr()));
    }

    // ST-04
    @Test
    void mainCreatesFileMatchingInstructorSample(@TempDir Path directory) throws Exception {
        Path report = directory.resolve(REPORT_NAME);
        assertFalse(Files.exists(report));

        MainRun run = runMain(directory);

        assertEquals(0, run.exitCode(), run.stderr());
        assertTrue(Files.isRegularFile(report));
        assertEquals(SAMPLE_REPORT, Files.readString(report));
        assertTrue(run.stdout().contains("Report successfully saved to '" + REPORT_NAME + "'."), run.stdout());
    }

    // ST-05
    @Test
    void mainReplacesExistingReportOnRerun(@TempDir Path directory) throws Exception {
        Path report = directory.resolve(REPORT_NAME);
        MainRun firstRun = runMain(directory);
        assertEquals(0, firstRun.exitCode(), firstRun.stderr());
        assertEquals(SAMPLE_REPORT, Files.readString(report));
        Files.writeString(report, "Stale contents from the previous run\n".repeat(30));

        MainRun secondRun = runMain(directory);

        assertEquals(0, secondRun.exitCode(), secondRun.stderr());
        assertEquals(SAMPLE_REPORT, Files.readString(report));
    }

    // ST-06
    @Test
    void mainReportsFileWriteFailureWithoutLosingConsoleSummary(@TempDir Path directory) throws Exception {
        Path blockedReport = Files.createDirectory(directory.resolve(REPORT_NAME));

        MainRun run = runMain(directory);

        assertAll(
                () -> assertEquals(0, run.exitCode(), run.stderr()),
                () -> assertTrue(run.stdout().contains(SAMPLE_REPORT), run.stdout()),
                () -> assertTrue(run.stderr().contains("Error writing execution report to file:"), run.stderr()),
                () -> assertFalse(run.stdout().contains("Report successfully saved"), run.stdout()),
                () -> assertTrue(Files.isDirectory(blockedReport)));
    }

    private static String expectedReport(String rows, int count, String total) {
        return String.join("\n", "", RULE, TITLE, RULE, rows, RULE,
                " Total Records Processed: " + count, " Aggregate Total Value:   $" + total, RULE, "");
    }

    private static String formatReportInUsLocale(ProcessingService service) {
        Locale original = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.US);
            return Main.generateFormattedReport(service);
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, original);
        }
    }

    private static MainRun runMain(Path directory) throws Exception {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        Path java = Path.of(System.getProperty("java.home"), "bin", executable);
        Path applicationClasses = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path stdout = directory.resolve("stdout.txt");
        Path stderr = directory.resolve("stderr.txt");

        // The child working directory controls where Main writes its relative report path.
        Process process = new ProcessBuilder(java.toString(), "-Duser.language=en", "-Duser.country=US",
                "-Duser.language.format=en", "-Duser.country.format=US",
                "-cp", applicationClasses.toString(), Main.class.getName())
                .directory(directory.toFile())
                .redirectOutput(stdout.toFile())
                .redirectError(stderr.toFile())
                .start();
        try {
            assertTrue(process.waitFor(15, TimeUnit.SECONDS), "Main did not exit within 15 seconds");
            return new MainRun(process.exitValue(), Files.readString(stdout), Files.readString(stderr));
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly().waitFor(5, TimeUnit.SECONDS);
            }
        }
    }

    private record MainRun(int exitCode, String stdout, String stderr) {}
}
