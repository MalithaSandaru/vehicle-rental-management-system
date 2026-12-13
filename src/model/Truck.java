/* OOP concepts: Inheritance, Overriding (Polymorphism) */

package model;

// truck -> extra Rs. 5000 for goods-in-transit insurance
public class Truck extends Vehicle {
    public Truck(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);   // send values to Vehicle constructor
    }

    @Override
    public String getType() {
        return "Truck";
    }

    // daily rate x days + fixed charge
    @Override
    public double calculateRentalFee(int days) {
        return (dailyRate * days) + 5000.0;
    }
}