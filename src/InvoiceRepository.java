import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceRepository {

    private final Connection connection;

    public InvoiceRepository(Connection connection) {
        this.connection = connection;
    }

    // Q1 - Total par facture
    public List<InvoiceTotal> findInvoiceTotals() throws SQLException {
        String sql = """
            SELECT i.id, i.customer_name, i.status,
                   SUM(il.quantity * il.unit_price) AS total
            FROM invoice i
            JOIN invoice_line il ON il.invoice_id = i.id
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
        """;
        List<InvoiceTotal> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new InvoiceTotal(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        InvoiceStatus.valueOf(rs.getString("status")),
                        rs.getBigDecimal("total")
                ));
            }
        }
        return results;
    }

    // Q2 - Factures CONFIRMED et PAID
    public List<InvoiceTotal> findConfirmedAndPaidInvoiceTotals() throws SQLException {
        String sql = """
            SELECT i.id, i.customer_name, i.status,
                   SUM(il.quantity * il.unit_price) AS total
            FROM invoice i
            JOIN invoice_line il ON il.invoice_id = i.id
            WHERE i.status IN ('CONFIRMED', 'PAID')
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
        """;
        List<InvoiceTotal> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new InvoiceTotal(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        InvoiceStatus.valueOf(rs.getString("status")),
                        rs.getBigDecimal("total")
                ));
            }
        }
        return results;
    }

    // Q3 - Totaux cumulés par statut
    public InvoiceStatusTotals computeStatusTotals() throws SQLException {
        String sql = """
            SELECT
                SUM(CASE WHEN i.status = 'PAID'
                    THEN il.quantity * il.unit_price ELSE 0 END) AS total_paid,
                SUM(CASE WHEN i.status = 'CONFIRMED'
                    THEN il.quantity * il.unit_price ELSE 0 END) AS total_confirmed,
                SUM(CASE WHEN i.status = 'DRAFT'
                    THEN il.quantity * il.unit_price ELSE 0 END) AS total_draft
            FROM invoice i
            JOIN invoice_line il ON il.invoice_id = i.id
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new InvoiceStatusTotals(
                        rs.getBigDecimal("total_paid"),
                        rs.getBigDecimal("total_confirmed"),
                        rs.getBigDecimal("total_draft")
                );
            }
        }
        return null;
    }

    // Q4 - Chiffre d'affaires pondéré
    public BigDecimal computeWeightedTurnover() throws SQLException {
        String sql = """
        SELECT SUM(
            CASE i.status
                WHEN 'PAID'      THEN il.quantity * il.unit_price
                WHEN 'CONFIRMED' THEN il.quantity * il.unit_price * 0.5
                ELSE 0
            END
        ) AS weighted_turnover
        FROM invoice i
        JOIN invoice_line il ON il.invoice_id = i.id
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal("weighted_turnover");
            }
        }
        return null;
    }

    // Q5-A - Totaux HT, TVA et TTC par facture
    public List<InvoiceTaxSummary> findInvoiceTaxSummaries() throws SQLException {
        String sql = """
            SELECT i.id,
                   ROUND(SUM(il.quantity * il.unit_price), 2) AS total_ht,
                   ROUND(SUM(il.quantity * il.unit_price) * (t.rate::numeric / 100), 2) AS total_tva,
                   ROUND(SUM(il.quantity * il.unit_price) * (1 + t.rate::numeric / 100), 2) AS total_ttc
            FROM invoice i
            JOIN invoice_line il ON il.invoice_id = i.id
            CROSS JOIN (SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1) t
            GROUP BY i.id, t.rate
            ORDER BY i.id;
        """;
        List<InvoiceTaxSummary> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new InvoiceTaxSummary(
                        rs.getInt("id"),
                        rs.getBigDecimal("total_ht"),
                        rs.getBigDecimal("total_tva"),
                        rs.getBigDecimal("total_ttc")
                ));
            }
        }
        return results;
    }

    // Q5-B - Chiffre d'affaires TTC pondéré
    public BigDecimal computeWeightedTurnoverTtc() throws SQLException {
        String sql = """
            SELECT ROUND(SUM(
                CASE i.status
                    WHEN 'PAID'      THEN il.quantity * il.unit_price * (1 + t.rate::numeric/100) * 1
                    WHEN 'CONFIRMED' THEN il.quantity * il.unit_price * (1 + t.rate::numeric/100) * 0.5
                    ELSE 0
                END
            ), 2) AS weighted_ttc
            FROM invoice i
            JOIN invoice_line il ON il.invoice_id = i.id
            CROSS JOIN (SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1) t;
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal("weighted_ttc");
            }
        }
        return null;
    }
}