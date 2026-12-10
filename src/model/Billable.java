package model;

/**
 * Anything the rental counter can charge a customer for.
 * Vehicle implements this, so every vehicle type is guaranteed to have a fee calculation.
 */
public interface Billable {
    double calculateRentalFee(int days);

    // Overloaded version of the same method, used when the customer gets a discount
    double calculateRentalFee(int days, double discountPercent);
}