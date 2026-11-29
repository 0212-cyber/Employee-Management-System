// INHERITANCE: FullTimeEmployee gets everything from Employee.
// POLYMORPHISM (overriding): it gives its own type and overtime rate.
public class FullTimeEmployee extends Employee {

    public FullTimeEmployee(int id, String name, String department, String designation,
                            double basicSalary, double allowance) {
        super(id, name, department, designation, basicSalary, allowance);
    }

    @Override
    public String getType() { return "Full-Time"; }

    @Override
    public double getOvertimeRate() { return 1.5; }
}
