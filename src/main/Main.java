package main;

import juarioactivity.juarioactivity;
import java.util.Scanner;
import java.util.List;
import java.util.Map;

public class Main {

    // ===============================
    // VIEW APPOINTMENTS
    // ===============================
    public static void viewAppointments() {

    // JOIN appointments + customers to get customer_name
    String Query =
    "SELECT a.appointment_id, c.customer_name, a.barber_name, a.appointment_date, a.status " +
    "FROM tbl_appointments a " +
    "LEFT JOIN tbl_customers c ON a.customer_id = c.customer_id";

    String[] headers = {"Appointment ID", "Customer Name", "Barber Name", "Appointment Date", "Status"};
    String[] columns = {"appointment_id", "customer_name", "barber_name", "appointment_date", "status"};

    juarioactivity conf = new juarioactivity();
    conf.viewRecords(Query, headers, columns);
    
}
    public static void viewApprovedAppointments() {

    String Query =
    "SELECT a.appointment_id, c.customer_name, a.barber_name, a.appointment_date, a.status " +
    "FROM tbl_appointments a " +
    "LEFT JOIN tbl_customers c ON a.customer_id = c.customer_id " +
    "WHERE a.status = 'Approved'";

    String[] headers = {"Appointment ID", "Customer Name", "Barber Name", "Appointment Date", "Status"};
    String[] columns = {"appointment_id", "customer_name", "barber_name", "appointment_date", "status"};

    juarioactivity conf = new juarioactivity();
    conf.viewRecords(Query, headers, columns);
}



    // ===============================
    // VIEW CUSTOMERS (TABLE FORMAT)
    // ===============================
    public static void viewCustomers() {
        String Query = "SELECT * FROM tbl_customers";
        juarioactivity conf = new juarioactivity();

        List<Map<String, Object>> customers = conf.fetchRecords(Query);

        // Print table header always
        System.out.println("+---------------+---------------------------+--------------------------------+---------------+");
        System.out.println("| Customer ID   | Name                      | Email                          | Status        |");
        System.out.println("+---------------+---------------------------+--------------------------------+---------------+");

        if (customers.isEmpty()) {
            System.out.println("|         NO RECORDS FOUND IN DATABASE                                 |");
        } else {
            for (Map<String, Object> customer : customers) {
                int id = (int) customer.get("customer_id");
                String name = (String) customer.get("customer_name");
                String email = (String) customer.get("customer_email");
                String status = (String) customer.get("customer_status");

                System.out.printf("| %-13d | %-25s | %-30s | %-13s |\n", id, name, email, status);
            }
        }

        System.out.println("+---------------+---------------------------+--------------------------------+---------------+");
    }

    // ===============================
    // VIEW BARBERS
    // ===============================
    public static void viewBarbers() {
        String Query = "SELECT * FROM tbl_barbers";
        juarioactivity conf = new juarioactivity();

        List<Map<String, Object>> barbers = conf.fetchRecords(Query);

        System.out.println("+-----------+---------------------------+--------------------+");
        System.out.println("| Barber ID | Name                      | Specialty          |");
        System.out.println("+-----------+---------------------------+--------------------+");

        if (barbers.isEmpty()) {
            System.out.println("|         NO RECORDS FOUND IN DATABASE                    |");
        } else {
            for (Map<String, Object> barber : barbers) {
                int id = (int) barber.get("barber_id");
                String name = (String) barber.get("barber_name");
                String specialty = (String) barber.get("barber_specialty");

                System.out.printf("| %-9d | %-25s | %-18s |\n", id, name, specialty);
            }
        }

        System.out.println("+-----------+---------------------------+--------------------+");
    }

    // ===============================
    // ADD LOG
    // ===============================
    public static void addLog(String user, String action) {
        String sql = "INSERT INTO tbl_logs (u_name, action, log_date) VALUES (?, ?, datetime('now','localtime'))";
        juarioactivity conf = new juarioactivity();
        conf.addRecord(sql, user, action);
    }

    // ===============================
    // MAIN PROGRAM
    // ===============================
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        juarioactivity conf = new juarioactivity();
        char cont;

        do {
            System.out.println("==== MAIN MENU ====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. View Records");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();

            switch (choice) {

                // ============= LOGIN =============
                case 1:
                    System.out.print("Enter Email: ");
                    String email = sc.next();

                    System.out.print("Enter Password: ");
                    String password = sc.next();

                    String checkEmail = "SELECT * FROM tbl_user WHERE u_email = ?";
                    List<Map<String, Object>> emailCheck = conf.fetchRecords(checkEmail, email);

                    if (emailCheck.isEmpty()) {
                        System.out.println("Account not registered.");
                        break;
                    }

                    String loginSQL = "SELECT * FROM tbl_user WHERE u_email=? AND u_pass=?";
                    List<Map<String, Object>> login = conf.fetchRecords(loginSQL, email, password);

                    if (login.isEmpty()) {
                        System.out.println("INVALID CREDENTIALS");
                        break;
                    }

                    Map<String, Object> user = login.get(0);

                    String status = user.get("u_status").toString();
                    String type = user.get("u_type").toString();
                    String uname = user.get("u_name").toString();

                    if (status.equals("Pending")) {
                        System.out.println("Account pending, contact admin.");
                        break;
                    }

                    System.out.println("LOGIN SUCCESS!");
                    addLog(uname, "Logged In");

                    // ADMIN DASHBOARD
                    if (type.equals("Admin")) {
                        adminDashboard(uname);
                    } else {
                        barberMenu(uname);
                    }

                    break;

                // ============= REGISTER =============
                case 2:
                    System.out.print("Enter Name: ");
                    String name = sc.next();

                    System.out.print("Enter Email: ");
                    email = sc.next();

                    while (true) {
                        String check = "SELECT * FROM tbl_user WHERE u_email=?";
                        List<Map<String, Object>> exists = conf.fetchRecords(check, email);

                        if (exists.isEmpty()) break;

                        System.out.print("Email exists. Enter another: ");
                        email = sc.next();
                    }

                    System.out.print("Enter Type (1=Admin, 2=Barber): ");
                    int typeNum = sc.nextInt();

                    String userType = (typeNum == 1 ? "Admin" : "Barber");

                    System.out.print("Enter Password: ");
                    password = sc.next();

                    String insert =
                            "INSERT INTO tbl_user(u_name,u_email,u_type,u_status,u_pass) VALUES (?,?,?,?,?)";

                    conf.addRecord(insert, name, email, userType, "Pending", password);
                    System.out.println("Registration complete! Waiting for approval.");
                    break;

                // ============= VIEW RECORDS =============
                case 3:
                    System.out.println("1. View Customers");
                    System.out.println("2. View Appointments");
                    System.out.println("3. View Barbers");
                    System.out.print("Your choice: ");
                    int view = sc.nextInt();

                    if (view == 1) viewCustomers();
                    else if (view == 2) viewAppointments();
                    else if (view == 3) viewBarbers();
                    else System.out.println("Invalid choice.");

                    break;

                case 4:
                    System.out.println("EXITING...");
                    return;

                default:
                    System.out.println("Invalid option.");
            }

            System.out.print("Continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Program ended.");
    }

    // ===============================
    // ADMIN DASHBOARD
    // ===============================
    public static void adminDashboard(String uname) {
    Scanner sc = new Scanner(System.in);
    juarioactivity conf = new juarioactivity();

    int choice;
    do {
        System.out.println("==== ADMIN DASHBOARD ====");
        System.out.println("1. Approve Customer");
        System.out.println("2. View Approved Appointments");
        System.out.println("3. Logout");
        System.out.print("Enter choice: ");
        choice = sc.nextInt();

        switch (choice) {

            case 1:
                viewCustomers();
                System.out.print("Enter ID to Approve: ");
                int id = sc.nextInt();

                String sql = "UPDATE tbl_appointments SET status=? WHERE customer_id=?";
                conf.updateRecord(sql, "Approved", id);

                addLog(uname, "Approved customer ID " + id);
                break;

            case 2:
                System.out.println("=== APPROVED APPOINTMENTS ===");
                viewApprovedAppointments();
                break;

            case 3:
                addLog(uname, "Logged Out");
                System.out.println("Logging out...");
                break;

            default:
                System.out.println("Invalid.");
        }

    } while (choice != 3);
}


    // ===============================
    // BARBER MENU
    // ===============================
    public static void barberMenu(String barberName) {

        Scanner sc = new Scanner(System.in);
        juarioactivity conf = new juarioactivity();
        int choice;

        do {
            System.out.println("==== BARBER MENU ====");
            System.out.println("1. Add Customer");
            System.out.println("2. Add Appointment");
            System.out.println("3. View Appointments");
            System.out.println("4. View Customers");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter Customer Name: ");
                    String cname = sc.next();

                    System.out.print("Enter Customer Email: ");
                    String cemail = sc.next();

                    String sql =
                            "INSERT INTO tbl_customers (customer_name,customer_email,customer_status,user_type,customer_pass) VALUES (?,?,?,?,?)";

                    conf.addRecord(sql, cname, cemail, "Approved", "Customer", "none");

                    addLog(barberName, "Added customer " + cname);
                    break;

                case 2:
                    System.out.print("Enter Appointment Date: ");
                    String date = sc.next();

                    System.out.print("Enter Customer ID: ");
                    int cid = sc.nextInt();

                    String appointment =
                            "INSERT INTO tbl_appointments(customer_id,barber_name,appointment_date,status) VALUES (?,?,?,?)";

                    conf.addRecord(appointment, cid, barberName, date, "Scheduled");

                    addLog(barberName, "Added appointment for customer ID " + cid);
                    break;

                case 3:
                    viewAppointments();
                    break;

                case 4:
                    viewCustomers();
                    break;

                case 5:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid.");
            }

        } while (choice != 5);
    }
}
