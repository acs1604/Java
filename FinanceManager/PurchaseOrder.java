package FinanceManager;

public class PurchaseOrder {
    private String poId, status, generatedBy, checkedBy;

    public PurchaseOrder(String poId, String status, String generatedBy, String checkedBy) {
        this.poId = poId;
        this.status = status;
        this.generatedBy = generatedBy;
        this.checkedBy = checkedBy;
    }

    public String getPoId() { return poId; }
    public String getStatus() { return status; }
    public String getGeneratedBy() { return generatedBy; }
    public String getCheckedBy() { return checkedBy; }
}
