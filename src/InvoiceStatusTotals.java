import java.math.BigDecimal;

public class InvoiceStatusTotals {
    public BigDecimal totalPaid;
    public BigDecimal totalConfirmed;
    public BigDecimal totalDraft;

    public InvoiceStatusTotals(BigDecimal paid, BigDecimal confirmed, BigDecimal draft) {
        this.totalPaid = paid;
        this.totalConfirmed = confirmed;
        this.totalDraft = draft;
    }

    @Override
    public String toString() {
        return "total_paid = " + totalPaid.setScale(2).toPlainString()
                + "\ntotal_confirmed = " + totalConfirmed.setScale(2).toPlainString()
                + "\ntotal_draft = " + totalDraft.setScale(2).toPlainString();
    }
}