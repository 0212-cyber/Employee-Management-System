public class PartTimeEmployee extends Employee {

    public PartTimeEmployee(int id, String name, String department, String designation,
                            double basicSalary, double allowance) {
        super(id, name, department, designation, basicSalary, allowance);
    }

    @Override
    public String getType() { return "Part-Time"; }

    @Override
    public double getOvertimeRate() { return 1.25; }
}
