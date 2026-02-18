import java.sql.Connection;
import java.sql.DriverManager;

public class Main {
    public static void main(String[] args) throws Exception {

        String url  = "jdbc:postgresql://localhost:5432/prog3_td";
        String user = "prog3_td";
        String pass = "conelli";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            InvoiceRepository repo = new InvoiceRepository(conn);

            System.out.println("=== Q1 – Total par facture ===");
            repo.findInvoiceTotals().forEach(System.out::println);

            System.out.println("\n=== Q2 – Factures CONFIRMED et PAID ===");
            repo.findConfirmedAndPaidInvoiceTotals().forEach(System.out::println);

            System.out.println("\n=== Q3 – Totaux cumulés par statut ===");
            System.out.println(repo.computeStatusTotals());

            System.out.println("\n=== Q4 – Chiffre d'affaires pondéré ===");
            System.out.println(repo.computeWeightedTurnover());

            System.out.println("\n=== Q5-A - Totaux HT, TVA et TTC par facture ===");
            repo.findInvoiceTaxSummaries().forEach(System.out::println);

            System.out.println("\n=== Q5-B - Chiffre d'affaires TTC pondéré ===");
            System.out.println(repo.computeWeightedTurnoverTtc());
        }
    }
}