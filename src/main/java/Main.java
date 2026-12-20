import ds.CustomSortedList;
import service.ProcessingService;
import model.Record;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * System Entry Point executing workflow and generating formatted output.
 */
public class Main {
    public static void main(String[] args) {
        CustomSortedList list = new CustomSortedList();
        ProcessingService service = new ProcessingService(list);

        System.out.println("==================================================");
        System.out.println("      CS 491 PROJECT: SYSTEM EXECUTION DEMO       ");
        System.out.println("==================================================");

        // Batch processing including edge cases
        service.processAndStore(102, "Alpha Item", 150.50);
        service.processAndStore(101, "Beta Item", 200.00);
        service.processAndStore(104, "Gamma Item", 75.25);
        service.processAndStore(101, "Duplicate", 999.99); // Edge Case: Duplicate ID
        service.processAndStore(-5, "Invalid ID", 50.00);   // Edge Case: Boundary Violation

        String formattedOutput = generateFormattedReport(service);

        // Console Output
        System.out.println(formattedOutput);

        // File Output (.txt writing)
        try (PrintWriter writer = new PrintWriter(new FileWriter("System_Execution_Report.txt"))) {
            writer.print(formattedOutput);
            System.out.println("[INFO] Report successfully saved to 'System_Execution_Report.txt'.");
        } catch (IOException e) {
            System.err.println("Error writing execution report to file: " + e.getMessage());
        }
    }

    public static String generateFormattedReport(ProcessingService service) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--------------------------------------------------\n");
        sb.append("               PROCESSED RECORDS REPORT           \n");
        sb.append("--------------------------------------------------\n");

        CustomSortedList store = service.getDataStore();
        if (store.size() == 0) {
            sb.append(" [No valid records found]\n");
        } else {
            for (int i = 0; i < store.size(); i++) {
                Record r = store.get(i);
                sb.append(String.format(" Record %d: %s\n", (i + 1), r.toString()));
            }
        }

        sb.append("--------------------------------------------------\n");
        sb.append(String.format(" Total Records Processed: %d\n", store.size()));
        sb.append(String.format(" Aggregate Total Value:   $%.2f\n", service.calculateTotalValue()));
        sb.append("--------------------------------------------------\n");
        return sb.toString();
    }
}
