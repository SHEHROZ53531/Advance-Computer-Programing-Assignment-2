/**
 * ContractEmployee: Represents an employee on a fixed-duration contract.
 * Inherits from Employee and implements the Payable interface.
 */
public class ContractEmployee extends Employee implements Payable {
    private int contractDuration; // Duration in months
    private static final double TAX_RATE = 0.05; // 5% tax rate

    public ContractEmployee(String empId, String name, double basicSalary, int contractDuration) {
        super(empId, name, basicSalary);
        this.contractDuration = contractDuration;
    }

    // Getter for contractDuration
    public int getContractDuration() {
        return contractDuration;
    }

    /**
     * Implementation of the abstract method from Employee.
     * Tax is 5% of basicSalary.
     */
    @Override
    public double calculateTax() {
        return getBasicSalary() * TAX_RATE;
    }

    /**
     * Implementation of the interface method from Payable.
     * Net Salary = Basic Salary - Tax.
     */
    @Override
    public double calculateNetSalary() {
        return getBasicSalary() - calculateTax();
    }

    /**
     * Displays a formatted payslip breakdown, including contract duration.
     */
    @Override
    public void generatePayslip() {
        System.out.println(SEPARATOR);
        System.out.printf("| Payslip for Contract Employee (ID: %s) |\n", getEmpId());
        System.out.println(SEPARATOR);
        System.out.printf("| Name: %-34s |\n", getName());
        System.out.printf("| Contract Duration: %-21d months |\n", contractDuration);
        System.out.println(SEPARATOR);
        System.out.printf("| Basic Salary: %-25.2f |\n", getBasicSalary());
        System.out.printf("| Tax Deduction (5%%): %-21.2f |\n", calculateTax());
        System.out.println(SEPARATOR);
        System.out.printf("| **NET SALARY**: %-26.2f |\n", calculateNetSalary());
        System.out.println(SEPARATOR);
    }
}
