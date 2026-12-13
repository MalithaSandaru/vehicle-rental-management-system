/* OOP concepts: Inheritance, Overriding (Polymorphism) */

package model;

// scooter -> extra Rs. 400 for helmet and insurance
public class Scooter extends Vehicle {
    public Scooter(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);   // send values to Vehicle constructor
    }

    @Override
    public String getType() {
        return "Scooter";
    }

    // daily rate x days + fixed charge
    @Override
    public double calculateRentalFee(int days) {
        return (dailyRate * days) + 400.0;
    }
}