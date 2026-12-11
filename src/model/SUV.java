/* OOP concepts: Inheritance, Overriding (Polymorphism) */

package model;

// suv -> extra Rs. 3500 for off-road insurance
public class SUV extends Vehicle {
    public SUV(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);   // send values to Vehicle constructor
    }

    @Override
    public String getType() {
        return "SUV";
    }

    // daily rate x days + fixed charge
    @Override
    public double calculateRentalFee(int days) {
        return (dailyRate * days) + 3500.0;
    }
}
