/* OOP concepts: Static methods, Encapsulation (all SQL is inside this class), Exception Handling,
Collections (ArrayList) */

package db;

import model.*;
import java.sql.*;
import java.util.ArrayList;

// all database work happens here, UI never writes SQL
// add / update / delete return true or false so the UI can show an error
public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:rental_system.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // create tables on first run + add sample data
    public static void initDatabase() {
        String createVehicles = """
                CREATE TABLE IF NOT EXISTS vehicles (
                    reg_no TEXT PRIMARY KEY,
                    type TEXT NOT NULL,
                    brand TEXT NOT NULL,
                    daily_rate REAL NOT NULL,
                    status TEXT NOT NULL
                );
                """;

        String createCustomers = """
                CREATE TABLE IF NOT EXISTS customers (
                    cust_id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    nic TEXT UNIQUE NOT NULL,
                    phone TEXT NOT NULL,
                    email TEXT NOT NULL
                );
                """;

        String createRentals = """
                CREATE TABLE IF NOT EXISTS rentals (
                    rental_id TEXT PRIMARY KEY,
                    cust_id TEXT NOT NULL,
                    reg_no TEXT NOT NULL,
                    days INTEGER NOT NULL,
                    total_fee REAL NOT NULL,
                    status TEXT NOT NULL
                );
                """;

        boolean isNewDb = false;

        // try-with-resources -> connection closes automatically
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(createVehicles);
            stmt.execute(createCustomers);
            stmt.execute(createRentals);

            // no vehicles = new database
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM vehicles")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    isNewDb = true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not set up the database: " + e.getMessage());
        }

        // sample data so the app isn't empty
        if (isNewDb) {
            addVehicle(new Car("CAR-101", "Toyota Axio", 6500.0));
            addVehicle(new Van("VAN-202", "Toyota HiAce", 11000.0));
            addCustomer(new Customer("CST-001", "Kasun Perera", "991234567V", "0771234567", "kasun@gmail.com"));
            addCustomer(new Customer("CST-002", "Nimali Silva", "200156789123", "0719876543", "nimali@gmail.com"));
        }
    }

    // ---------- vehicles ----------

    public static ArrayList<Vehicle> getAllVehicles() {
        ArrayList<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {   // go row by row
                // type text decides which subclass is made
                Vehicle v = Vehicle.create(rs.getString("type"), rs.getString("reg_no"),
                        rs.getString("brand"), rs.getDouble("daily_rate"));
                v.setStatus(rs.getString("status"));
                list.add(v);
            }
        } catch (SQLException e) {
            System.err.println("Could not load vehicles: " + e.getMessage());
        }
        return list;
    }

    public static boolean addVehicle(Vehicle v) {
        // ? = placeholder, safe from sql injection
        String sql = "INSERT INTO vehicles(reg_no, type, brand, daily_rate, status) VALUES(?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getRegNo());
            ps.setString(2, v.getType());
            ps.setString(3, v.getBrand());
            ps.setDouble(4, v.getDailyRate());
            ps.setString(5, v.getStatus());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Could not add vehicle: " + e.getMessage());
            return false;
        }
    }

    // only brand and rate can be edited
    public static boolean updateVehicle(Vehicle v) {
        String sql = "UPDATE vehicles SET brand = ?, daily_rate = ? WHERE reg_no = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getBrand());
            ps.setDouble(2, v.getDailyRate());
            ps.setString(3, v.getRegNo());
            return ps.executeUpdate() == 1;   // 1 row changed = ok
        } catch (SQLException e) {
            System.err.println("Could not update vehicle: " + e.getMessage());
            return false;
        }
    }

    // private -> only used inside this class
    private static boolean updateVehicleStatus(String regNo, String status) {
        String sql = "UPDATE vehicles SET status = ? WHERE reg_no = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, regNo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Could not update vehicle status: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteVehicle(String regNo) {
        String sql = "DELETE FROM vehicles WHERE reg_no = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, regNo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Could not delete vehicle: " + e.getMessage());
            return false;
        }
    }

    // ---------- customers ----------

    public static ArrayList<Customer> getAllCustomers() {
        ArrayList<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Customer(
                        rs.getString("cust_id"),
                        rs.getString("name"),
                        rs.getString("nic"),
                        rs.getString("phone"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Could not load customers: " + e.getMessage());
        }
        return list;
    }

    public static boolean addCustomer(Customer c) {
        String sql = "INSERT INTO customers(cust_id, name, nic, phone, email) VALUES(?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCustId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getNic());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getEmail());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Could not add customer: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateCustomer(Customer c) {
        String sql = "UPDATE customers SET name = ?, nic = ?, phone = ?, email = ? WHERE cust_id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getNic());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getCustId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Could not update customer: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteCustomer(String custId) {
        String sql = "DELETE FROM customers WHERE cust_id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, custId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Could not delete customer: " + e.getMessage());
            return false;
        }
    }

    // ---------- rentals ----------

    // table only has cust_id and reg_no, so match them with the loaded objects
    public static ArrayList<Rental> getAllRentals(ArrayList<Customer> customers, ArrayList<Vehicle> vehicles) {
        ArrayList<Rental> list = new ArrayList<>();
        String sql = "SELECT * FROM rentals";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String custId = rs.getString("cust_id");
                String regNo = rs.getString("reg_no");

                Customer customer = findCustomer(customers, custId);
                if (customer == null) {
                    // customer deleted, but keep the rental history
                    customer = new Customer();
                    customer.setCustId(custId);
                    customer.setName("Deleted Customer");
                }

                Vehicle vehicle = findVehicle(vehicles, regNo);
                if (vehicle == null) {
                    // vehicle removed, rate not needed because saved fee is used
                    vehicle = new Car(regNo, "Removed Vehicle", 1.0);
                }

                list.add(new Rental(rs.getString("rental_id"), customer, vehicle,
                        rs.getInt("days"), rs.getDouble("total_fee"), rs.getString("status")));
            }
        } catch (SQLException e) {
            System.err.println("Could not load rentals: " + e.getMessage());
        }
        return list;
    }

    private static Customer findCustomer(ArrayList<Customer> customers, String custId) {
        for (Customer c : customers) {
            if (c.getCustId().equals(custId)) {
                return c;
            }
        }
        return null;   // not found
    }

    private static Vehicle findVehicle(ArrayList<Vehicle> vehicles, String regNo) {
        for (Vehicle v : vehicles) {
            if (v.getRegNo().equals(regNo)) {
                return v;
            }
        }
        return null;
    }

    // sum of all rental fees, 0 if no rentals
    public static double getTotalIncome() {
        String sql = "SELECT COALESCE(SUM(total_fee), 0) FROM rentals";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Could not calculate income: " + e.getMessage());
        }
        return 0.0;
    }

    // save rental, then mark vehicle as rented
    public static boolean addRental(Rental r) {
        String sql = "INSERT INTO rentals(rental_id, cust_id, reg_no, days, total_fee, status) VALUES(?,?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getRentalId());
            ps.setString(2, r.getCustomer().getCustId());
            ps.setString(3, r.getVehicle().getRegNo());
            ps.setInt(4, r.getDays());
            ps.setDouble(5, r.getTotalFee());
            ps.setString(6, r.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Could not save rental: " + e.getMessage());
            return false;
        }
        return updateVehicleStatus(r.getVehicle().getRegNo(), "Rented");
    }

    // close rental, vehicle back to available
    public static boolean markRentalReturned(Rental r) {
        String sql = "UPDATE rentals SET status = 'Returned' WHERE rental_id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getRentalId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Could not mark rental as returned: " + e.getMessage());
            return false;
        }
        return updateVehicleStatus(r.getVehicle().getRegNo(), "Available");
    }
}
