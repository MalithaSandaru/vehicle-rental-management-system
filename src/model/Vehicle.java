// OOP concepts: Abstraction (abstract class), Interface, Inheritance (parent class),
// Encapsulation, Method Overloading, Overriding (Polymorphism), Exception Handling 

package model;

// parent class of all vehicles, can't create a Vehicle object directly
public abstract class Vehicle implements Billable {
    protected String regNo;      // protected -> subclasses can use these
    protected String brand;
    protected double dailyRate;
    private String status;       // only vehicle class can access this

    public Vehicle(String regNo, String brand, double dailyRate) {
        if (regNo == null || regNo.isBlank()) {
            throw new IllegalArgumentException("Registration number cannot be empty.");
        }
        this.regNo = regNo;
        setBrand(brand);             // use setters so checks run
        setDailyRate(dailyRate);
        this.status = "Available";  // new vehicle is always available
    }

        // makes the correct vehicle object from the type text
    public static Vehicle create(String type, String regNo, String brand, double dailyRate) {
        return switch (type) {
            case "Car" -> new Car(regNo, brand, dailyRate);
            case "Van" -> new Van(regNo, brand, dailyRate);
            case "SUV" -> new SUV(regNo, brand, dailyRate);
            case "Bus" -> new Bus(regNo, brand, dailyRate);
            case "Motorbike" -> new Motorbike(regNo, brand, dailyRate);
            case "ThreeWheeler" -> new ThreeWheeler(regNo, brand, dailyRate);
            case "Truck" -> new Truck(regNo, brand, dailyRate);
            case "Scooter" -> new Scooter(regNo, brand, dailyRate);
            default -> throw new IllegalArgumentException("Unknown vehicle type: " + type);
        };
    }

    public abstract String getType();

    // each subclass writes its own fee formula
    @Override
    public abstract double calculateRentalFee(int days);

    // discount version -> normal fee minus discount %
    @Override
    public double calculateRentalFee(int days, double discountPercent) {
        if (discountPercent < 0 || discountPercent > 50) {
            throw new IllegalArgumentException("Discount must be between 0% and 50%.");
        }
        double fullFee = calculateRentalFee(days);
        return fullFee - (fullFee * discountPercent / 100.0);
    }

    public String getRegNo() { return regNo; }   // no setter, reg no never changes

    public String getBrand() { return brand; }

    public void setBrand(String brand) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand & model cannot be empty.");
        }
        this.brand = brand;
    }

    public double getDailyRate() { return dailyRate; }

    public void setDailyRate(double dailyRate) {
        if (dailyRate <= 0) {
            throw new IllegalArgumentException("Daily rate must be greater than zero.");
        }
        this.dailyRate = dailyRate;
    }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    // shows in dropdown like: CAR-101 - Toyota Axio (Car)
    @Override
    public String toString() {
        return regNo + " - " + brand + " (" + getType() + ")";
    }
}
