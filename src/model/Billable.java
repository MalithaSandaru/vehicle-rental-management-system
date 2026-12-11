/* OOP concepts: Interface (Abstraction), Method Overloading */

package model;

// every vehicle must have a fee calculation
public interface Billable {
    double calculateRentalFee(int days);

    // same name, extra parameter -> overloading
    double calculateRentalFee(int days, double discountPercent);
}