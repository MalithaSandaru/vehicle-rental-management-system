/* OOP concepts: Inheritance, Overriding (Polymorphism) */

package model;

// bus -> extra Rs. 5000 for passenger permit
public class Bus extends Vehicle {
    public Bus(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);   // send values to Vehicle constructor
    }

    @Override
    public String getType() {
        return "Bus";
    }

    // daily rate x days + fixed charge
    @Override
    public double calculateRentalFee(int days) {
        return (dailyRate * days) + 5000.0;
    }
}
