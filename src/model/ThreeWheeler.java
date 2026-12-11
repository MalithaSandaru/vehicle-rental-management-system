/* OOP concepts: Inheritance, Overriding (Polymorphism) */

package model;

// three wheeler -> extra Rs. 750 insurance
public class ThreeWheeler extends Vehicle {
    public ThreeWheeler(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);   // send values to Vehicle constructor
    }

    @Override
    public String getType() {
        return "ThreeWheeler";
    }

    // daily rate x days + fixed charge
    @Override
    public double calculateRentalFee(int days) {
        return (dailyRate * days) + 750.0;
    }
}
