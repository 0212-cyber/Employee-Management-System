// Abstract parent class. Every type of employee (Full-Time, Part-Time, Administrative) extends this.
// ABSTRACTION  : the class is abstract, so you cannot write "new Employee()".
// ENCAPSULATION: fields are private, we use getters and setters.
public abstract class Employee {

    public static final String[] TYPES = {"Full-Time", "Part-Time", "Administrative"};

    private int id;
    private String name;
    private String department;
    private String designation;
    private double basicSalary;
    private double allowance;

    public Employee(int id, String name, String department, String designation,
                    double basicSalary, double allowance) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.designation = designation;
        this.basicSalary = basicSalary;
        this.allowance = allowance;
    }

    // Each child class must tell its own type and its own overtime rate.
    public abstract String getType();

    public abstract double getOvertimeRate();

    // Overtime pay = hours x (basic / 160) x rate
    public double calculateOvertimePay(double overtimeHours) {
        return overtimeHours * (basicSalary / 160.0) * getOvertimeRate();
    }

    // METHOD OVERLOADING: same name, different parameters.
    public double calculateNetSalary(double overtimeHours, double deduction) {
        return basicSalary + allowance + calculateOvertimePay(overtimeHours) - deduction;
    }

    public double calculateNetSalary() {
        return calculateNetSalary(0, 0);
    }

    // Creates the correct child object for a given type text.
    public static Employee create(String type, int id, String name, String department,
                                  String designation, double basic, double allowance) {
        if (type.equals("Part-Time")) {
            return new PartTimeEmployee(id, name, department, designation, basic, allowance);
        } else if (type.equals("Administrative")) {
            return new AdministrativeStaff(id, name, department, designation, basic, allowance);
        } else {
            return new FullTimeEmployee(id, name, department, designation, basic, allowance);
        }
    }

    // One line of text for the data file:  type|id|name|department|designation|basic|allowance
    public String toFileLine() {
        return getType() + "|" + id + "|" + name + "|" + department + "|"
                + designation + "|" + basicSalary + "|" + allowance;
    }

    // Reads one line of the data file back into an object.
    public static Employee fromFileLine(String line) {
        String[] p = line.split("\\|");
        return create(p[0], Integer.parseInt(p[1]), p[2], p[3], p[4],
                Double.parseDouble(p[5]), Double.parseDouble(p[6]));
    }

    // Shown inside combo boxes
    @Override
    public String toString() {
        return id + " - " + name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public double getAllowance() { return allowance; }
    public void setAllowance(double allowance) { this.allowance = allowance; }
}
