/* OOP concepts: Inheritance, Overriding (Polymorphism) */

package model;

// van -> extra Rs. 2500 commercial charge
public class Van extends Vehicle {
    public Van(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);   // send values to Vehicle constructor
    }

    @Override
    public String getType() {
        return "Van";
    }

    // daily rate x days + fixed charge
    @Override
    public double calculateRentalFee(int days) {
        return (dailyRate * days) + 2500.0;
    }
}
