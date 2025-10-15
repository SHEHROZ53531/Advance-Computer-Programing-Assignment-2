import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Locale;

/**
 * PayrollSystem: Contains the main application logic, menu, and employee management.
 * This class uses the separate Employee classes and the Payable interface to run the program.
 */
public class PayrollSystem {
    // List to hold all employee objects (using polymorphism).
    private List<Employee> employees = new ArrayList<>();
    private final int MAX_EMPLOYEES = 5;
    private Scanner scanner = new Scanner(System.in).useLocale(Locale.US);

    /**
     * The main entry point of the program.
     */
    public static void main(String[] args) {
        // Instantiate the system and start the main loop.
        PayrollSystem system = new PayrollSystem();
        system.run();
    }

    /**
     * Main application loop and menu display.
     */
    public void run() {
        int choice = 0;
        // Loop runs until the user chooses the 'Exit' option (7).
        while (choice != 7) {
            displayMenu();
            choice = getIntInput("Choose an option: ");

            // Switch statement for menu navigation.
            switch (choice) {
                case 1:
                    addEmployee();
                    break;
                case 2:
                    viewAllEmployees();
                    break;
                case 3:
                    searchEmployee();
                    break;
                case 4:
                    findHighestNetSalary();
                    break;
                case 5:
                    calculateAverageSalary();
                    break;
                case 6:
                    generatePayslip();
                    break;
                case 7:
                    displayExitSummary();
                    break;
                default:
                    System.out.println("\n[Error] Invalid option. Please choose between 1 and 7.");
            }
        }
        // Close the scanner resource when exiting.
        scanner.close();
    }

    /**
     * Prints the main menu to the console.
     */
    private void displayMenu() {
        System.out.println("\n=============================================");
        System.out.println("  Welcome to Employee Payroll Management System");
        System.out.println("=============================================");
        System.out.println("1. Add Employee");
        System.out.println("2. View All Employees");
        System.out.println("3. Search Employee");
        System.out.println("4. Highest Net Salary");
        System.out.println("5. Average Salary");
        System.out.println("6. Generate Payslip");
        System.out.println("7. Exit");
        System.out.println("=============================================");
    }

    /**
     * Handles validated integer input, dealing with non-numeric input gracefully.
     * @param prompt The message to display to the user.
     * @return A valid integer.
     */
    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                if (scanner.hasNextInt()) {
                    int input = scanner.nextInt();
                    scanner.nextLine(); // Consume newline
                    return input;
                } else {
                    System.out.println("[Input Error] Invalid input. Please enter a whole number.");
                    scanner.nextLine(); // Clear the invalid input from the buffer.
                }
            } catch (Exception e) {
                System.out.println("[System Error] An unexpected error occurred during integer input.");
                scanner.nextLine(); 
                return -1; 
            }
        }
    }

    /**
     * Handles validated positive double input, ensuring salary constraints are met.
     * @param prompt The message to display to the user.
     * @return A valid positive double value.
     */
    private double getPositiveDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                if (scanner.hasNextDouble()) {
                    double input = scanner.nextDouble();
                    scanner.nextLine(); 
                    if (input > 0) {
                        return input;
                    } else {
                        System.out.println("[Input Constraint] Value must be positive.");
                    }
                } else {
                    System.out.println("[Input Error] Invalid input. Please enter a positive number.");
                    scanner.nextLine(); 
                }
            } catch (Exception e) {
                System.out.println("[System Error] An unexpected error occurred during double input.");
                scanner.nextLine(); 
            }
        }
    }

    /**
     * Checks if the employee ID is unique across the employee list (constraint check).
     * @param id The ID to check.
     * @return True if the ID is unique, false otherwise.
     */
    private boolean isIdUnique(String id) {
        for (Employee emp : employees) {
            if (emp.getEmpId().equalsIgnoreCase(id)) {
                return false; // ID already exists
            }
        }
        return true; // ID is unique
    }

    /**
     * Option 1: Adds a new Permanent or Contract employee (handling constraints and type logic).
     */
    private void addEmployee() {
        if (employees.size() >= MAX_EMPLOYEES) {
            System.out.printf("\n[Constraint] Maximum of %d employees reached. Cannot add more.\n", MAX_EMPLOYEES);
            return;
        }

        System.out.println("\n--- Add New Employee ---");
        String type;
        while (true) {
            System.out.print("Enter Employee Type (Permanent/Contract): ");
            type = scanner.nextLine().trim();
            if (type.equalsIgnoreCase("Permanent") || type.equalsIgnoreCase("Contract")) {
                break;
            }
            System.out.println("[Input Error] Invalid employee type. Must be 'Permanent' or 'Contract'.");
        }

        String empId;
        while (true) {
            System.out.print("Enter ID (e.g., E101): ");
            empId = scanner.nextLine().trim();
            if (isIdUnique(empId)) {
                break;
            }
            System.out.println("[Constraint] Employee ID must be unique. This ID already exists.");
        }

        System.out.print("Enter Name: ");
        String name = scanner.nextLine().trim();

        double basicSalary = getPositiveDoubleInput("Enter Basic Salary: ");

        Employee newEmployee = null;

        if (type.equalsIgnoreCase("Permanent")) {
            double bonus = getPositiveDoubleInput("Enter Bonus: ");
            newEmployee = new PermanentEmployee(empId, name, basicSalary, bonus); 
        } else if (type.equalsIgnoreCase("Contract")) {
            int duration = getIntInput("Enter Contract Duration (in months): ");
            while (duration <= 0) {
                System.out.println("[Input Constraint] Duration must be a positive whole number.");
                duration = getIntInput("Enter Contract Duration (in months): ");
            }
            newEmployee = new ContractEmployee(empId, name, basicSalary, duration);
        }

        if (newEmployee != null) {
            employees.add(newEmployee);
            System.out.println("\n[Success] Employee added successfully!");
        }
    }

    /**
     * Option 2: Displays all employees in a formatted tabular format.
     */
    private void viewAllEmployees() {
        if (employees.isEmpty()) {
            System.out.println("\n[Info] No employees in the system to display.");
            return;
        }

        System.out.println("\n=========================================================================================================");
        System.out.printf("| %-4s | %-20s | %-8s | %-12s | %-12s | %-10s | %-12s |\n",
                "ID", "Name", "Type", "Basic Salary", "Extra Detail", "Tax", "Net Salary");
        System.out.println("=========================================================================================================");

        for (Employee emp : employees) {
            String type = (emp instanceof PermanentEmployee) ? "Permanent" : "Contract";
            double tax = emp.calculateTax();
            // Polymorphism: Calling calculateNetSalary through the Payable interface
            double netSalary = ((Payable) emp).calculateNetSalary();

            String extraDetail;
            if (emp instanceof PermanentEmployee permanent) {
                extraDetail = String.format("%.2f (Bonus)", permanent.getBonus());
            } else if (emp instanceof ContractEmployee contract) {
                extraDetail = String.format("%d (Months)", contract.getContractDuration());
            } else {
                extraDetail = "N/A";
            }

            System.out.printf("| %-4s | %-20s | %-8s | %-12.2f | %-12s | %-10.2f | %-12.2f |\n",
                    emp.getEmpId(), emp.getName(), type, emp.getBasicSalary(),
                    extraDetail, tax, netSalary);
        }
        System.out.println("=========================================================================================================");
    }

    /**
     * Helper method to search for an employee by ID.
     */
    private Employee findEmployeeById(String empId) {
        for (Employee emp : employees) {
            if (emp.getEmpId().equalsIgnoreCase(empId)) {
                return emp;
            }
        }
        return null;
    }

    /**
     * Option 3: Searches for a single employee by ID and displays their payslip/details.
     */
    private void searchEmployee() {
        System.out.println("\n--- Search Employee ---");
        if (employees.isEmpty()) {
            System.out.println("[Info] No employees in the system.");
            return;
        }

        System.out.print("Enter Employee ID to search: ");
        String searchId = scanner.nextLine().trim();

        Employee foundEmployee = findEmployeeById(searchId);

        if (foundEmployee != null) {
            System.out.println("\n[Success] Employee found! Details:");
            ((Payable) foundEmployee).generatePayslip();
        } else {
            System.out.printf("\n[Error] Employee with ID '%s' not found.\n", searchId);
        }
    }

    /**
     * Option 4: Finds and displays the employee with the highest net salary.
     */
    private void findHighestNetSalary() {
        if (employees.isEmpty()) {
            System.out.println("\n[Info] Cannot calculate highest salary. No employees in the system.");
            return;
        }

        Employee highestPaid = employees.get(0);
        double maxNetSalary = ((Payable) employees.get(0)).calculateNetSalary();

        for (int i = 1; i < employees.size(); i++) {
            Employee current = employees.get(i);
            double currentNetSalary = ((Payable) current).calculateNetSalary();

            if (currentNetSalary > maxNetSalary) {
                maxNetSalary = currentNetSalary;
                highestPaid = current;
            }
        }

        System.out.println("\n=============================================");
        System.out.println("  Employee with the Highest Net Salary");
        System.out.println("=============================================");
        System.out.printf("ID: %s\n", highestPaid.getEmpId());
        System.out.printf("Name: %s\n", highestPaid.getName());
        System.out.printf("Highest Net Salary: %.2f\n", maxNetSalary);
        System.out.println("=============================================");
        
        ((Payable) highestPaid).generatePayslip();
    }

    /**
     * Option 5: Calculates and displays the average net salary of all employees.
     */
    private void calculateAverageSalary() {
        if (employees.isEmpty()) {
            System.out.println("\n[Info] Cannot calculate average salary. No employees in the system.");
            return;
        }

        double totalNetSalary = 0;
        for (Employee emp : employees) {
            totalNetSalary += ((Payable) emp).calculateNetSalary();
        }

        double averageSalary = totalNetSalary / employees.size();

        System.out.println("\n=============================================");
        System.out.println("  Overall Average Net Salary");
        System.out.println("=============================================");
        System.out.printf("Total Employees: %d\n", employees.size());
        System.out.printf("Total Net Salary Paid: %.2f\n", totalNetSalary);
        System.out.printf("Average Net Salary: %.2f\n", averageSalary);
        System.out.println("=============================================");
    }

    /**
     * Option 6: Generates a payslip for a selected employee by ID.
     */
    private void generatePayslip() {
        System.out.println("\n--- Generate Payslip ---");
        if (employees.isEmpty()) {
            System.out.println("[Info] No employees in the system.");
            return;
        }

        System.out.print("Enter Employee ID to generate payslip: ");
        String searchId = scanner.nextLine().trim();

        Employee foundEmployee = findEmployeeById(searchId);

        if (foundEmployee != null) {
            System.out.println("\n[Success] Generating Payslip...");
            ((Payable) foundEmployee).generatePayslip();
        } else {
            System.out.printf("\n[Error] Employee with ID '%s' not found.\n", searchId);
        }
    }

    /**
     * Option 7: Displays the final summary before exiting the program.
     */
    private void displayExitSummary() {
        System.out.println("\n=============================================");
        System.out.println("   Thank You for Using the Payroll System! ");
        System.out.println("=============================================");

        if (employees.isEmpty()) {
            System.out.println("Total Employees Processed: 0");
            System.out.println("Overall Average Net Salary: 0.00");
        } else {
            // Re-calculating for final summary report
            double totalNetSalary = 0;
            for (Employee emp : employees) {
                totalNetSalary += ((Payable) emp).calculateNetSalary();
            }
            double averageSalary = totalNetSalary / employees.size();

            System.out.printf("Total Employees Processed: %d\n", employees.size());
            System.out.printf("Overall Average Net Salary: %.2f\n", averageSalary);
        }

        System.out.println("Program terminated successfully.");
        System.out.println("=============================================");
    }
}
