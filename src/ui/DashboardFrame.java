/* OOP concepts: Inheritance (extends JFrame), Composition (frame owns its tabs, tables, fields),
Encapsulation, Polymorphism, Exception Handling, Anonymous class, Collections */

package ui;

import db.DatabaseHelper;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

// main window with 3 tabs: vehicles, customers, rent & return
// after every change -> save to database -> reload everything
public class DashboardFrame extends JFrame {
    // data from database
    private ArrayList<Vehicle> vehicleList = new ArrayList<>();
    private ArrayList<Customer> customerList = new ArrayList<>();
    private ArrayList<Rental> rentalList = new ArrayList<>();

    // vehicles tab
    private JComboBox<String> cmbVehicleType;
    private JTextField txtRegNo, txtBrand, txtDailyRate;
    private DefaultTableModel vehicleTableModel;
    private JTable tblVehicles;

    // customers tab
    private JTextField txtCustId, txtCustName, txtNic, txtPhone, txtEmail;
    private DefaultTableModel customerTableModel;
    private JTable tblCustomers;

    // rent & return tab
    private JComboBox<Customer> cmbSelectCustomer;   // holds real Customer objects
    private JComboBox<Vehicle> cmbAvailableVehicle;  // holds real Vehicle objects
    private JTextField txtRentalDays, txtDiscount;
    private JLabel lblTotalFee;
    private JLabel lblTotalIncome, lblActiveRentals, lblCompletedRentals;
    private DefaultTableModel rentalTableModel;
    private JTable tblRentals;

    public DashboardFrame() {
        DatabaseHelper.initDatabase();   // make sure tables exist

        setTitle("Vehicle Rental Management System");
        setSize(1120, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createTopBar(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabbedPane.addTab("  Vehicles  ", createVehiclesTab());
        tabbedPane.addTab("  Customers  ", createCustomersTab());
        tabbedPane.addTab("  Rent & Return  ", createRentalsTab());

        // when tab changes, refill rental dropdowns so new data shows
        tabbedPane.addChangeListener(e -> refreshRentalDropdowns());

        add(tabbedPane, BorderLayout.CENTER);

        reloadFromDatabase();
    }

    // load everything again and update tables, dropdowns, income cards
    private void reloadFromDatabase() {
        vehicleList = DatabaseHelper.getAllVehicles();
        customerList = DatabaseHelper.getAllCustomers();
        rentalList = DatabaseHelper.getAllRentals(customerList, vehicleList);
        refreshAllTables();
        refreshRentalDropdowns();
        refreshIncomeBanner();
    }

    // dark bar on top: title left, logout right
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 41, 59));
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Vehicle Rental Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        topBar.add(title, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);
        return topBar;
    }

    // ---------- vehicles tab ----------

    private JPanel createVehiclesTab() {
        JPanel panel = createTabPanel();

        // form on the left
        JPanel form = createFormCard("Vehicle Details");
        cmbVehicleType = new JComboBox<>(new String[]{"Car", "Van", "SUV", "Bus", "Motorbike", "ThreeWheeler", "Truck", "Scooter"});
        txtRegNo = new JTextField();
        txtBrand = new JTextField();
        txtDailyRate = new JTextField();

        addFormField(form, "Vehicle Type", cmbVehicleType);
        addFormField(form, "Registration No (e.g. CAR-101)", txtRegNo);
        addFormField(form, "Brand & Model", txtBrand);
        addFormField(form, "Daily Rate (Rs.)", txtDailyRate);

        JButton btnAdd = styleButton("Add", new Color(37, 99, 235), Color.WHITE);
        JButton btnUpdate = styleButton("Update", new Color(100, 116, 139), Color.WHITE);
        JButton btnDelete = styleButton("Delete", new Color(220, 38, 38), Color.WHITE);
        JButton btnClear = new JButton("Clear");
        form.add(Box.createVerticalStrut(12));
        form.add(createButtonGrid(btnAdd, btnUpdate, btnDelete, btnClear));

        // table on the right
        vehicleTableModel = createReadOnlyModel("Reg No", "Type", "Brand", "Daily Rate (Rs.)", "Status");
        tblVehicles = new JTable(vehicleTableModel);
        tblVehicles.setRowHeight(28);

        // click a row -> fill the form, lock reg no and type
        tblVehicles.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblVehicles.getSelectedRow();
                if (row >= 0) {
                    Vehicle v = vehicleList.get(row);   // row number = list index
                    txtRegNo.setText(v.getRegNo());
                    cmbVehicleType.setSelectedItem(v.getType());
                    txtBrand.setText(v.getBrand());
                    txtDailyRate.setText(String.valueOf(v.getDailyRate()));
                    txtRegNo.setEditable(false);
                    cmbVehicleType.setEnabled(false);
                }
            }
        });

        btnAdd.addActionListener(e -> addVehicle());
        btnUpdate.addActionListener(e -> updateVehicle());
        btnDelete.addActionListener(e -> deleteVehicle());
        btnClear.addActionListener(e -> clearVehicleForm());

        panel.add(form, BorderLayout.WEST);
        panel.add(wrapTableCard("Vehicle Fleet", tblVehicles), BorderLayout.CENTER);
        return panel;
    }

    private void addVehicle() {
        String reg = txtRegNo.getText().trim().toUpperCase();
        // stop duplicate reg no
        for (Vehicle existing : vehicleList) {
            if (existing.getRegNo().equalsIgnoreCase(reg)) {
                showError("Registration number already exists!");
                return;
            }
        }
        try {
            double rate = Double.parseDouble(txtDailyRate.getText().trim());
            // constructor checks reg no, brand, rate
            Vehicle v = Vehicle.create(cmbVehicleType.getSelectedItem().toString(), reg, txtBrand.getText().trim(), rate);
            if (!DatabaseHelper.addVehicle(v)) {
                showError("Could not save the vehicle to the database.");
                return;
            }
            reloadFromDatabase();
            clearVehicleForm();
        } catch (NumberFormatException ex) {
            // this must be first, it's a child of IllegalArgumentException
            showError("Daily rate must be a number.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateVehicle() {
        int row = tblVehicles.getSelectedRow();
        if (row < 0) {
            showError("Select a vehicle from the table first.");
            return;
        }
        try {
            double rate = Double.parseDouble(txtDailyRate.getText().trim());
            Vehicle v = vehicleList.get(row);
            v.setBrand(txtBrand.getText().trim());   // setters check the values
            v.setDailyRate(rate);
            if (!DatabaseHelper.updateVehicle(v)) {
                showError("Could not update the vehicle in the database.");
            }
            reloadFromDatabase();
            clearVehicleForm();
        } catch (NumberFormatException ex) {
            showError("Daily rate must be a number.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            reloadFromDatabase();   // undo half changes
        }
    }

    private void deleteVehicle() {
        int row = tblVehicles.getSelectedRow();
        if (row < 0) {
            showError("Select a vehicle to delete.");
            return;
        }
        Vehicle v = vehicleList.get(row);
        // can't delete a rented vehicle
        if (v.getStatus().equals("Rented")) {
            showError("This vehicle is currently rented. Return it before deleting.");
            return;
        }
        if (!confirm("Delete vehicle " + v.getRegNo() + "?")) {
            return;
        }
        if (!DatabaseHelper.deleteVehicle(v.getRegNo())) {
            showError("Could not delete the vehicle from the database.");
        }
        reloadFromDatabase();
        clearVehicleForm();
    }

    private void clearVehicleForm() {
        txtRegNo.setText("");
        txtBrand.setText("");
        txtDailyRate.setText("");
        txtRegNo.setEditable(true);
        cmbVehicleType.setEnabled(true);
        tblVehicles.clearSelection();
    }

    // ---------- customers tab ----------

    private JPanel createCustomersTab() {
        JPanel panel = createTabPanel();

        JPanel form = createFormCard("Customer Details");
        txtCustId = new JTextField();
        txtCustName = new JTextField();
        txtNic = new JTextField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();

        addFormField(form, "Customer ID (e.g. CST-001)", txtCustId);
        addFormField(form, "Full Name", txtCustName);
        addFormField(form, "NIC (991234567V or 200156789123)", txtNic);
        addFormField(form, "Phone Number (10 Digits)", txtPhone);
        addFormField(form, "Email Address", txtEmail);

        JButton btnRegister = styleButton("Register", new Color(37, 99, 235), Color.WHITE);
        JButton btnUpdate = styleButton("Update", new Color(100, 116, 139), Color.WHITE);
        JButton btnDelete = styleButton("Delete", new Color(220, 38, 38), Color.WHITE);
        JButton btnClear = new JButton("Clear");
        form.add(Box.createVerticalStrut(8));
        form.add(createButtonGrid(btnRegister, btnUpdate, btnDelete, btnClear));

        customerTableModel = createReadOnlyModel("Customer ID", "Full Name", "NIC", "Phone", "Email");
        tblCustomers = new JTable(customerTableModel);
        tblCustomers.setRowHeight(28);

        // click a row -> fill the form, lock the id
        tblCustomers.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblCustomers.getSelectedRow();
                if (row >= 0) {
                    Customer c = customerList.get(row);
                    txtCustId.setText(c.getCustId());
                    txtCustName.setText(c.getName());
                    txtNic.setText(c.getNic());
                    txtPhone.setText(c.getPhone());
                    txtEmail.setText(c.getEmail());
                    txtCustId.setEditable(false);
                }
            }
        });

        btnRegister.addActionListener(e -> registerCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearCustomerForm());

        panel.add(form, BorderLayout.WEST);
        panel.add(wrapTableCard("Registered Customers", tblCustomers), BorderLayout.CENTER);
        return panel;
    }

    private void registerCustomer() {
        try {
            // empty customer, each setter checks its own field
            Customer c = new Customer();
            c.setCustId(txtCustId.getText().trim().toUpperCase());
            c.setName(txtCustName.getText().trim());
            c.setNic(txtNic.getText().trim().toUpperCase());
            c.setPhone(txtPhone.getText().trim());
            c.setEmail(txtEmail.getText().trim());

            if (isDuplicateCustomer(c.getCustId(), c.getNic(), -1)) {
                return;
            }
            if (!DatabaseHelper.addCustomer(c)) {
                showError("Could not save the customer to the database.");
                return;
            }
            reloadFromDatabase();
            clearCustomerForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateCustomer() {
        int row = tblCustomers.getSelectedRow();
        if (row < 0) {
            showError("Select a customer from the table first.");
            return;
        }
        Customer c = customerList.get(row);
        String nic = txtNic.getText().trim().toUpperCase();
        if (isDuplicateCustomer(c.getCustId(), nic, row)) {   // skip own row
            return;
        }
        try {
            c.setName(txtCustName.getText().trim());
            c.setNic(nic);
            c.setPhone(txtPhone.getText().trim());
            c.setEmail(txtEmail.getText().trim());
            if (!DatabaseHelper.updateCustomer(c)) {
                showError("Could not update the customer in the database.");
            }
            reloadFromDatabase();
            clearCustomerForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            reloadFromDatabase();   // undo half changes
        }
    }

    private void deleteCustomer() {
        int row = tblCustomers.getSelectedRow();
        if (row < 0) {
            showError("Select a customer to delete.");
            return;
        }
        Customer c = customerList.get(row);
        // can't delete if customer still has a vehicle
        for (Rental r : rentalList) {
            if (r.getCustomer() == c && r.getStatus().equals("Active")) {
                showError(c.getName() + " still has an active rental (" + r.getRentalId() + ").");
                return;
            }
        }
        if (!confirm("Delete customer " + c.getName() + "?")) {
            return;
        }
        if (!DatabaseHelper.deleteCustomer(c.getCustId())) {
            showError("Could not delete the customer from the database.");
        }
        reloadFromDatabase();
        clearCustomerForm();
    }

    // check id and nic against other customers (needs the whole list, so it's here)
    private boolean isDuplicateCustomer(String id, String nic, int ignoreRow) {
        for (int i = 0; i < customerList.size(); i++) {
            if (i == ignoreRow) continue;
            Customer existing = customerList.get(i);
            if (existing.getCustId().equalsIgnoreCase(id)) {
                showError("Customer ID already exists!");
                return true;
            }
            if (existing.getNic().equalsIgnoreCase(nic)) {
                showError("A customer with this NIC is already registered!");
                return true;
            }
        }
        return false;
    }

    private void clearCustomerForm() {
        txtCustId.setText("");
        txtCustName.setText("");
        txtNic.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtCustId.setEditable(true);
        tblCustomers.clearSelection();
    }

    // ---------- rent & return tab ----------

    private JPanel createRentalsTab() {
        JPanel panel = createTabPanel();

        JPanel form = createFormCard("Rental Checkout & Return");
        cmbSelectCustomer = new JComboBox<>();
        cmbAvailableVehicle = new JComboBox<>();
        txtRentalDays = new JTextField();
        txtDiscount = new JTextField();

        addFormField(form, "Select Customer", cmbSelectCustomer);
        addFormField(form, "Available Vehicle", cmbAvailableVehicle);
        addFormField(form, "Rental Days", txtRentalDays);
        addFormField(form, "Discount % (optional, max 50)", txtDiscount);

        // blue box that shows the fee
        lblTotalFee = new JLabel("Total Fee: Rs. 0.00", SwingConstants.CENTER);
        lblTotalFee.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotalFee.setForeground(new Color(30, 58, 138));
        lblTotalFee.setOpaque(true);
        lblTotalFee.setBackground(new Color(239, 246, 255));
        lblTotalFee.setBorder(BorderFactory.createLineBorder(new Color(147, 197, 253)));
        lblTotalFee.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        lblTotalFee.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(Box.createVerticalStrut(8));
        form.add(lblTotalFee);
        form.add(Box.createVerticalStrut(12));

        JButton btnCalculate = new JButton("Calculate Fee");
        JButton btnRent = styleButton("Confirm Rent", new Color(22, 163, 74), Color.WHITE);
        JButton btnReturn = styleButton("Return Selected Vehicle", new Color(37, 99, 235), Color.WHITE);

        JPanel topBtns = new JPanel(new GridLayout(1, 2, 8, 0));
        topBtns.setBackground(Color.WHITE);
        topBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        topBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
        topBtns.add(btnCalculate);
        topBtns.add(btnRent);

        btnReturn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnReturn.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(topBtns);
        form.add(Box.createVerticalStrut(8));
        form.add(btnReturn);

        rentalTableModel = createReadOnlyModel("Rental ID", "Customer", "Vehicle", "Days", "Total Fee (Rs.)", "Status");
        tblRentals = new JTable(rentalTableModel);
        tblRentals.setRowHeight(28);

        btnCalculate.addActionListener(e -> calculateRentalPreview());
        btnRent.addActionListener(e -> confirmRental());
        btnReturn.addActionListener(e -> returnSelectedRental());

        // income cards on top, rentals table below
        JPanel rightContainer = new JPanel(new BorderLayout(0, 14));
        rightContainer.setBackground(new Color(241, 245, 249));
        rightContainer.add(createIncomeSummaryBanner(), BorderLayout.NORTH);
        rightContainer.add(wrapTableCard("Active & Past Rentals", tblRentals), BorderLayout.CENTER);

        panel.add(form, BorderLayout.WEST);
        panel.add(rightContainer, BorderLayout.CENTER);
        return panel;
    }

    // 3 cards: income, active, returned
    private JPanel createIncomeSummaryBanner() {
        JPanel banner = new JPanel(new GridLayout(1, 3, 12, 0));
        banner.setBackground(new Color(241, 245, 249));

        lblTotalIncome = new JLabel("Rs. 0.00");
        lblActiveRentals = new JLabel("0");
        lblCompletedRentals = new JLabel("0");

        banner.add(createStatCard("TOTAL RENTAL INCOME", lblTotalIncome, new Color(22, 163, 74)));
        banner.add(createStatCard("ACTIVE RENTALS", lblActiveRentals, new Color(37, 99, 235)));
        banner.add(createStatCard("RETURNED RENTALS", lblCompletedRentals, new Color(15, 23, 42)));
        return banner;
    }

    private JPanel createStatCard(String caption, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblCaption = new JLabel(caption);
        lblCaption.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblCaption.setForeground(new Color(100, 116, 139));
        lblCaption.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblCaption);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        return card;
    }

    // count active and returned rentals + get total income
    private void refreshIncomeBanner() {
        int activeCount = 0;
        int returnedCount = 0;
        for (Rental r : rentalList) {
            if (r.getStatus().equals("Active")) {
                activeCount++;
            } else {
                returnedCount++;
            }
        }
        lblTotalIncome.setText(String.format("Rs. %,.2f", DatabaseHelper.getTotalIncome()));
        lblActiveRentals.setText(String.valueOf(activeCount));
        lblCompletedRentals.setText(String.valueOf(returnedCount));
    }

    // empty discount box = 0
    private double readDiscount() {
        String text = txtDiscount.getText().trim();
        return text.isEmpty() ? 0 : Double.parseDouble(text);
    }

    // only shows the fee, doesn't save
    private void calculateRentalPreview() {
        try {
            Vehicle v = (Vehicle) cmbAvailableVehicle.getSelectedItem();
            int days = Integer.parseInt(txtRentalDays.getText().trim());
            double discount = readDiscount();
            if (v == null || days <= 0) {
                showError("Select an available vehicle and enter at least 1 day.");
                return;
            }
            // polymorphism -> right formula runs, overloading -> discount version only if needed
            double fee = (discount != 0) ? v.calculateRentalFee(days, discount) : v.calculateRentalFee(days);
            lblTotalFee.setText(String.format("Total Fee: Rs. %,.2f", fee));
        } catch (NumberFormatException ex) {
            showError("Days and discount must be numbers.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void confirmRental() {
        try {
            Customer c = (Customer) cmbSelectCustomer.getSelectedItem();
            Vehicle v = (Vehicle) cmbAvailableVehicle.getSelectedItem();
            int days = Integer.parseInt(txtRentalDays.getText().trim());
            double discount = readDiscount();
            if (c == null || v == null) {
                showError("Select a customer and an available vehicle.");
                return;
            }
            // ids start from R-501, rentals are never deleted
            String rentalId = "R-" + (501 + rentalList.size());
            Rental rental = new Rental(rentalId, c, v, days, discount);
            if (!DatabaseHelper.addRental(rental)) {
                showError("Could not save the rental to the database.");
                reloadFromDatabase();
                return;
            }
            txtRentalDays.setText("");
            txtDiscount.setText("");
            lblTotalFee.setText("Total Fee: Rs. 0.00");
            reloadFromDatabase();
            JOptionPane.showMessageDialog(this, String.format("Rental %s confirmed. Total fee: Rs. %,.2f",
                    rentalId, rental.getTotalFee()));
        } catch (NumberFormatException ex) {
            showError("Days and discount must be numbers.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            reloadFromDatabase();   // vehicle might already be set to rented in memory
        }
    }

    private void returnSelectedRental() {
        int row = tblRentals.getSelectedRow();
        if (row < 0) {
            showError("Click an Active rental row in the table first.");
            return;
        }
        Rental r = rentalList.get(row);
        if (r.getStatus().equals("Returned")) {
            showError("This vehicle has already been returned.");
            return;
        }
        r.returnVehicle();
        if (!DatabaseHelper.markRentalReturned(r)) {
            showError("Could not update the rental in the database.");
        } else {
            JOptionPane.showMessageDialog(this, r.getVehicle().getRegNo() + " has been returned and is available again.");
        }
        reloadFromDatabase();
    }

    // ---------- helpers used by all tabs ----------

    // grey tab background
    private JPanel createTabPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(new Color(241, 245, 249));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        return panel;
    }

    // table that can't be edited by typing (anonymous class)
    private DefaultTableModel createReadOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    // 2x2 button grid
    private JPanel createButtonGrid(JButton... buttons) {
        JPanel grid = new JPanel(new GridLayout(2, 2, 8, 8));
        grid.setBackground(Color.WHITE);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        for (JButton b : buttons) {
            grid.add(b);
        }
        return grid;
    }

    // white card for the form
    private JPanel createFormCard(String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(320, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 18, 14, 18)
        ));
        JLabel header = new JLabel(title);
        header.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.setForeground(new Color(15, 23, 42));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(header);
        card.add(Box.createVerticalStrut(10));
        return card;
    }

    // label + input + space
    private void addFormField(JPanel form, String labelText, JComponent input) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(new Color(51, 65, 85));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(label);
        form.add(Box.createVerticalStrut(3));
        form.add(input);
        form.add(Box.createVerticalStrut(8));
    }

    // white card with title + scrollable table
    private JPanel wrapTableCard(String title, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 18, 14, 18)
        ));
        JLabel header = new JLabel(title);
        header.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.setForeground(new Color(15, 23, 42));
        card.add(header, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JButton styleButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    // yes / no popup
    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    // fill tables in the same order as the lists, so row i = list item i
    private void refreshAllTables() {
        vehicleTableModel.setRowCount(0);
        for (Vehicle v : vehicleList) {
            vehicleTableModel.addRow(new Object[]{v.getRegNo(), v.getType(), v.getBrand(), v.getDailyRate(), v.getStatus()});
        }
        customerTableModel.setRowCount(0);
        for (Customer c : customerList) {
            customerTableModel.addRow(new Object[]{c.getCustId(), c.getName(), c.getNic(), c.getPhone(), c.getEmail()});
        }
        rentalTableModel.setRowCount(0);
        for (Rental r : rentalList) {
            rentalTableModel.addRow(new Object[]{
                    r.getRentalId(), r.getCustomer().getName(), r.getVehicle().getRegNo(),
                    r.getDays(), String.format("%,.2f", r.getTotalFee()), r.getStatus()
            });
        }
    }

    // only available vehicles in the dropdown -> can't rent the same vehicle twice
    private void refreshRentalDropdowns() {
        cmbSelectCustomer.removeAllItems();
        for (Customer c : customerList) {
            cmbSelectCustomer.addItem(c);
        }
        cmbAvailableVehicle.removeAllItems();
        for (Vehicle v : vehicleList) {
            if (v.getStatus().equals("Available")) {
                cmbAvailableVehicle.addItem(v);
            }
        }
    }
}
