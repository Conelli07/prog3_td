import java.math.BigDecimal;

public class InvoiceTaxSummary {
    public int id;
    public BigDecimal totalHt;
    public BigDecimal totalTva;
    public BigDecimal totalTtc;

    public InvoiceTaxSummary(int id, BigDecimal ht, BigDecimal tva, BigDecimal ttc) {
        this.id = id;
        this.totalHt = ht;
        this.totalTva = tva;
        this.totalTtc = ttc;
    }

    @Override
    public String toString() {
        return id
                + " | HT " + totalHt.setScale(2).toPlainString()
                + " | TVA " + totalTva.setScale(2).toPlainString()
                + " | TTC " + totalTtc.setScale(2).toPlainString();
    }
}