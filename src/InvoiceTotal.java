import java.math.BigDecimal;

public class InvoiceTotal {
    public int id;
    public String customerName;
    public InvoiceStatus status;
    public BigDecimal total;

    public InvoiceTotal(int id, String customerName, InvoiceStatus status, BigDecimal total) {
        this.id = id;
        this.customerName = customerName;
        this.status = status;
        this.total = total;
    }

    @Override
    public String toString() {
        return id + " | " + customerName
                + (status != null ? " | " + status : "")
                + " | " + total.setScale(2).toPlainString();
    }
}