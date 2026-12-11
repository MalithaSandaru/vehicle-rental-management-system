/* OOP concepts: Inheritance, Overriding (Polymorphism) */

package model;

// motorbike -> extra Rs. 500 for helmet and insurance
public class Motorbike extends Vehicle {
    public Motorbike(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);   // send values to Vehicle constructor
    }

    @Override
    public String getType() {
        return "Motorbike";
    }

    // daily rate x days + fixed charge
    @Override
    public double calculateRentalFee(int days) {
        return (dailyRate * days) + 500.0;
    }
}
