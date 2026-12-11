/* OOP concepts: Inheritance, Overriding (Polymorphism) */

package model;

// car -> extra Rs. 1000 for insurance
public class Car extends Vehicle {
    public Car(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);   // send values to Vehicle constructor
    }

    @Override
    public String getType() {
        return "Car";
    }

    // daily rate x days + fixed charge
    @Override
    public double calculateRentalFee(int days) {
        return (dailyRate * days) + 1000.0;
    }
}
