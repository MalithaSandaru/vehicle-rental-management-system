/* OOP concepts: Aggregation, Constructor Overloading, Polymorphism, Exception Handling */

package model;

// one rental = customer + vehicle + days
// rental only uses customer and vehicle, doesn't own them (aggregation)
public class Rental {
    private String rentalId;
    private Customer customer;
    private Vehicle vehicle;
    private int days;
    private double totalFee;
    private String status;

    // no discount -> calls the next constructor with 0
    public Rental(String rentalId, Customer customer, Vehicle vehicle, int days) {
        this(rentalId, customer, vehicle, days, 0);
    }

    // new rental with discount
    public Rental(String rentalId, Customer customer, Vehicle vehicle, int days, double discountPercent) {
        if (days <= 0) {
            throw new IllegalArgumentException("Rental days must be at least 1.");
        }
        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.days = days;
        // runs Car / Van / Bus formula depending on the vehicle (polymorphism)
        if (discountPercent != 0) {
            this.totalFee = vehicle.calculateRentalFee(days, discountPercent);
        } else {
            this.totalFee = vehicle.calculateRentalFee(days);
        }
        this.status = "Active";
        this.vehicle.setStatus("Rented");
    }

    // loading saved rental from database, keep saved fee and status
    public Rental(String rentalId, Customer customer, Vehicle vehicle, int days, double totalFee, String status) {
        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.days = days;
        this.totalFee = totalFee;
        this.status = status;
    }

    // close rental, vehicle available again
    public void returnVehicle() {
        this.status = "Returned";
        this.vehicle.setStatus("Available");
    }

    public String getRentalId() { return rentalId; }
    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public int getDays() { return days; }
    public double getTotalFee() { return totalFee; }
    public String getStatus() { return status; }
}
