// OOP: Interface, Overloading

package model;

// Every vehicle must be able to calculate a rental fee
public interface Billable 
{
    double calculateRentalFee(int days);

    // same method but with a discount
    double calculateRentalFee(int days, double discountPercent);
}