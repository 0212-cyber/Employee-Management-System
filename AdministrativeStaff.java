public class AdministrativeStaff extends Employee {

    public AdministrativeStaff(int id, String name, String department, String designation,
                               double basicSalary, double allowance) {
        super(id, name, department, designation, basicSalary, allowance);
    }

    @Override
    public String getType() { return "Administrative"; }

    @Override
    public double getOvertimeRate() { return 2.0; }
}
