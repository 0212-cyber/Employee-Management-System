import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Main window with two tabs: "Employees" and "Salary".
public class MainFrame extends JFrame {

    // COLLECTIONS: ArrayList keeps all employees, HashMap finds an employee by ID quickly.
    private List<Employee> employees = FileManager.load();
    private List<Employee> shown = new ArrayList<>();          // rows currently in the table
    private Map<Integer, Employee> employeeById = new HashMap<>();

    // ----- Employees tab -----
    private JTextField nameField = new JTextField(14);
    private JComboBox<String> departmentBox =
            new JComboBox<>(new String[]{"HR", "IT", "Finance", "Marketing", "Sales"});
    private JTextField designationField = new JTextField(14);
    private JComboBox<String> typeBox = new JComboBox<>(Employee.TYPES);
    private JTextField basicField = new JTextField(14);
    private JTextField allowanceField = new JTextField(14);
    private JTextField searchField = new JTextField(14);
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Type", "Department", "Designation", "Basic", "Allowance"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private JTable table = new JTable(tableModel);

    // ----- Salary tab -----
    private JComboBox<Employee> salaryBox = new JComboBox<>();
    private JTextField overtimeField = new JTextField("0", 10);
    private JTextField deductionField = new JTextField("0", 10);
    private JTextArea resultArea = new JTextArea(10, 35);
    private String lastSlip = "";
    private int lastSlipId = -1;

    public MainFrame() {
        setTitle("Employee Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        departmentBox.setEditable(true);   // you can also type a new department

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Employees", buildEmployeeTab());
        tabs.addTab("Salary", buildSalaryTab());
        tabs.addChangeListener(e -> refreshSalaryBox());
        add(tabs);

        showEmployees(employees);
        setSize(900, 560);
        setLocationRelativeTo(null);
    }

    // =====================================================================
    //  EMPLOYEES TAB
    // =====================================================================
    private JPanel buildEmployeeTab() {
        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Department:"));
        form.add(departmentBox);
        form.add(new JLabel("Designation:"));
        form.add(designationField);
        form.add(new JLabel("Employee type:"));
        form.add(typeBox);
        form.add(new JLabel("Basic salary:"));
        form.add(basicField);
        form.add(new JLabel("Allowance:"));
        form.add(allowanceField);

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel left = new JPanel(new BorderLayout(5, 5));
        left.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        left.add(form, BorderLayout.NORTH);
        left.add(buttons, BorderLayout.CENTER);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search by ID or name:"));
        searchBar.add(searchField);
        searchBar.add(searchButton);
        searchBar.add(showAllButton);

        JPanel right = new JPanel(new BorderLayout());
        right.add(searchBar, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(left, BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);

        // EVENT HANDLING
        addButton.addActionListener(e -> addEmployee());
        updateButton.addActionListener(e -> updateEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> searchEmployees());
        searchField.addActionListener(e -> searchEmployees());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            showEmployees(employees);
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelection();
        });
        return panel;
    }

    private void showEmployees(List<Employee> list) {
        shown = list;
        tableModel.setRowCount(0);
        for (Employee e : list) {
            tableModel.addRow(new Object[]{e.getId(), e.getName(), e.getType(), e.getDepartment(),
                    e.getDesignation(), e.getBasicSalary(), e.getAllowance()});
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) return;
        Employee e = shown.get(row);
        nameField.setText(e.getName());
        departmentBox.setSelectedItem(e.getDepartment());
        designationField.setText(e.getDesignation());
        typeBox.setSelectedItem(e.getType());
        basicField.setText(String.valueOf(e.getBasicSalary()));
        allowanceField.setText(String.valueOf(e.getAllowance()));
    }

    private void clearForm() {
        nameField.setText("");
        designationField.setText("");
        basicField.setText("");
        allowanceField.setText("");
        typeBox.setSelectedIndex(0);
        departmentBox.setSelectedIndex(0);
        table.clearSelection();
    }

    // Reads the form. EXCEPTION HANDLING: bad input throws IllegalArgumentException with a clear message.
    private Employee readForm(int id) {
        String name = nameField.getText().trim();
        String department = String.valueOf(departmentBox.getSelectedItem()).trim();
        String designation = designationField.getText().trim();
        if (name.isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
        if (name.contains("|") || designation.contains("|") || department.contains("|")) {
            throw new IllegalArgumentException("The character | is not allowed.");
        }
        if (department.isEmpty()) throw new IllegalArgumentException("Department cannot be empty.");
        if (designation.isEmpty()) throw new IllegalArgumentException("Designation cannot be empty.");
        double basic = parseMoney("Basic salary", basicField.getText());
        double allowance = parseMoney("Allowance", allowanceField.getText());
        return Employee.create((String) typeBox.getSelectedItem(), id, name, department,
                designation, basic, allowance);
    }

    private double parseMoney(String label, String text) {
        try {
            double value = Double.parseDouble(text.trim());
            if (value < 0) throw new IllegalArgumentException(label + " cannot be negative.");
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a number.");
        }
    }

    private int nextId() {
        int max = 0;
        for (Employee e : employees) {
            if (e.getId() > max) max = e.getId();
        }
        return max + 1;
    }

    private void addEmployee() {
        try {
            employees.add(readForm(nextId()));
            saveAndRefresh();
            clearForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateEmployee() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            showError("Select an employee from the table first.");
            return;
        }
        try {
            Employee old = shown.get(row);
            Employee updated = readForm(old.getId());
            employees.set(employees.indexOf(old), updated);   // replace (type may have changed)
            saveAndRefresh();
            clearForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteEmployee() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            showError("Select an employee from the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this employee?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            employees.remove(shown.get(row));
            saveAndRefresh();
            clearForm();
        }
    }

    private void searchEmployees() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            showError("Type an ID or a name to search.");
            return;
        }
        refreshMap();
        List<Employee> found = new ArrayList<>();
        try {                                                   // search by ID with the HashMap
            Employee byId = employeeById.get(Integer.parseInt(keyword));
            if (byId != null) found.add(byId);
        } catch (NumberFormatException ex) {
            // not a number: search by name below
        }
        for (Employee e : employees) {                          // search by name
            if (e.getName().toLowerCase().contains(keyword) && !found.contains(e)) found.add(e);
        }
        showEmployees(found);
        if (found.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No employee found.");
        }
    }

    private void refreshMap() {
        employeeById.clear();
        for (Employee e : employees) employeeById.put(e.getId(), e);
    }

    private void saveAndRefresh() {
        try {
            FileManager.save(employees);
        } catch (IOException ex) {
            showError("Could not save data: " + ex.getMessage());
        }
        searchField.setText("");
        showEmployees(employees);
        refreshSalaryBox();
    }

    // =====================================================================
    //  SALARY TAB
    // =====================================================================
    private JPanel buildSalaryTab() {
        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Employee:"));
        form.add(salaryBox);
        form.add(new JLabel("Overtime hours:"));
        form.add(overtimeField);
        form.add(new JLabel("Deductions:"));
        form.add(deductionField);

        JButton calculateButton = new JButton("Calculate Salary");
        JButton slipButton = new JButton("Save Salary Slip (.txt)");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(calculateButton);
        buttons.add(slipButton);

        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        calculateButton.addActionListener(e -> calculateSalary());
        slipButton.addActionListener(e -> saveSlip());
        refreshSalaryBox();
        return panel;
    }

    private void refreshSalaryBox() {
        Employee selected = (Employee) salaryBox.getSelectedItem();
        salaryBox.removeAllItems();
        for (Employee e : employees) salaryBox.addItem(e);
        if (selected != null && employees.contains(selected)) salaryBox.setSelectedItem(selected);
    }

    private void calculateSalary() {
        Employee e = (Employee) salaryBox.getSelectedItem();
        if (e == null) {
            showError("There is no employee. Add one in the Employees tab.");
            return;
        }
        try {
            double overtime = parseMoney("Overtime hours", overtimeField.getText());
            double deduction = parseMoney("Deductions", deductionField.getText());

            // POLYMORPHISM: the overtime rate depends on the real type of the employee.
            double overtimePay = e.calculateOvertimePay(overtime);
            double net = e.calculateNetSalary(overtime, deduction);

            String line = "=".repeat(40) + "\n";
            lastSlip = line
                    + "            SALARY SLIP\n"
                    + line
                    + String.format("Employee ID   : %d%n", e.getId())
                    + String.format("Name          : %s%n", e.getName())
                    + String.format("Type          : %s%n", e.getType())
                    + String.format("Department    : %s%n", e.getDepartment())
                    + "-".repeat(40) + "\n"
                    + String.format("%-22s %12.2f%n", "Basic salary", e.getBasicSalary())
                    + String.format("%-22s %12.2f%n", "Allowance", e.getAllowance())
                    + String.format("%-22s %12.2f%n", "Overtime (" + overtime + " h)", overtimePay)
                    + String.format("%-22s %12.2f%n", "Deductions", -deduction)
                    + "-".repeat(40) + "\n"
                    + String.format("%-22s %12.2f%n", "NET SALARY", net)
                    + line;
            lastSlipId = e.getId();
            resultArea.setText(lastSlip);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void saveSlip() {
        if (lastSlip.isEmpty()) {
            showError("Click 'Calculate Salary' first.");
            return;
        }
        String fileName = "salary_slip_" + lastSlipId + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.print(lastSlip);
            JOptionPane.showMessageDialog(this, "Saved as " + new java.io.File(fileName).getAbsolutePath());
        } catch (IOException ex) {
            showError("Could not save slip: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
