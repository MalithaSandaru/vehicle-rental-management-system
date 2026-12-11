/* OOP concepts: Encapsulation, Constructor Overloading, Overriding (toString), Exception Handling */

package model;

// customer details, setters check every value
public class Customer {
    private String custId;
    private String name;
    private String nic;
    private String phone;
    private String email;

    // empty customer, fill later with setters
    public Customer() {
        this.custId = "";
        this.name = "";
        this.nic = "";
        this.phone = "";
        this.email = "";
    }

    // used when loading from database
    public Customer(String custId, String name, String nic, String phone, String email) {
        setCustId(custId);
        setName(name);
        setNic(nic);
        setPhone(phone);
        setEmail(email);
    }

    public String getCustId() { return custId; }

    public void setCustId(String custId) {
        if (custId == null || custId.isBlank()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        this.custId = custId;
    }

    public String getName() { return name; }

    public void setName(String name) {
        // only letters, dots, spaces
        if (name == null || !name.matches("[A-Za-z. ]+")) {
            throw new IllegalArgumentException("Name can only contain letters, spaces and dots.");
        }
        this.name = name;
    }

    public String getNic() { return nic; }

    public void setNic(String nic) {
        // old nic: 9 digits + V/X, new nic: 12 digits
        if (nic == null || !nic.matches("\\d{9}[VX]|\\d{12}")) {
            throw new IllegalArgumentException(
                    "NIC must be 9 digits ending with V/X (e.g. 991234567V) or 12 digits (e.g. 200056789123).");
        }
        this.nic = nic;
    }

    public String getPhone() { return phone; }

    public void setPhone(String phone) {
        // exactly 10 digits
        if (phone == null || !phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits (e.g. 0771234567).");
        }
        this.phone = phone;
    }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        // something@something.com
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Enter a valid email address (e.g. name@gmail.com).");
        }
        this.email = email;
    }

    // shows in dropdown like: CST-001 - Kasun Perera
    @Override
    public String toString() {
        return custId + " - " + name;
    }
}
