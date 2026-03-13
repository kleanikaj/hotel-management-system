package hotel.model;


public interface Billable {
    double calculateSubtotal();
    double calculateVAT();
    double calculateGrandTotal();
    String getBillSummary();
}
