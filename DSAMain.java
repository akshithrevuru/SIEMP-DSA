import java.util.*;

/**
 * ================================================================
 *  FILE 4: DSAMain.java
 *  Contains: DSAMain (entry point + all menu controllers)
 *
 *  Responsibilities:
 *   - Application state (Scanner, authTable, empList, currentUser)
 *   - Seed data (default users + 15 employees)
 *   - Login / Register loop
 *   - Main menu
 *   - Employee Management menu (Add, Update, Remove, View, Filter)
 *   - Search menu (4 x Linear, 3 x Binary)
 *   - Sort menu   (5 algorithms + side-by-side comparison)
 *
 *  Compile:
 *    javac DSAModels.java DSAAlgorithms.java DSADisplay.java DSAMain.java
 *
 *  Run:
 *    java DSAMain
 * ================================================================
 */
public class DSAMain {

    // ================================================================
    //  APPLICATION STATE  (shared across all static menu methods)
    // ================================================================
    static final Scanner       SC        = new Scanner(System.in);
    static final UserHashTable authTable = new UserHashTable();
    static final DLL           empList   = new DLL();
    static User currentUser = null;
    static int  nextId      = 1001;

    // ================================================================
    //  ENTRY POINT
    // ================================================================
    public static void main(String[] args) {
        seedUsers();
        seedEmployees();
        Display.printBanner();
        loginLoop();
    }

    // ================================================================
    //  SEED: Default Users
    //  Three roles: ADMIN  > MANAGER  > VIEWER
    //  Passwords are stored as DJB2-style hashes (never plain text).
    // ================================================================
    static void seedUsers() {
        register("admin",   "admin123",   "ADMIN");
        register("manager", "manager123", "MANAGER");
        register("viewer",  "viewer123",  "VIEWER");
    }

    static boolean register(String username, String password, String role) {
        String hash = String.valueOf(UserHashTable.hashPass(password));
        return authTable.insert(new User(username, hash, role));
    }

    // ================================================================
    //  SEED: 15 Sample Employees  (loaded into Doubly Linked List)
    // ================================================================
    static void seedEmployees() {
        addEmp("Alice Hartman",  "Engineering", "Senior Dev",         95000, "alice@corp.com",  "2021-03-15");
        addEmp("Bob Nguyen",     "Engineering", "Junior Dev",         62000, "bob@corp.com",    "2023-01-10");
        addEmp("Carol Singh",    "HR",          "HR Manager",         78000, "carol@corp.com",  "2020-07-22");
        addEmp("David Okafor",   "Finance",     "Financial Analyst",  82000, "david@corp.com",  "2019-11-05");
        addEmp("Eva Martinez",   "Sales",       "Sales Lead",         91000, "eva@corp.com",    "2018-05-30");
        addEmp("Frank Zhou",     "Engineering", "DevOps Engineer",    88000, "frank@corp.com",  "2022-08-19");
        addEmp("Grace Patel",    "Marketing",   "Marketing Manager",  76000, "grace@corp.com",  "2021-12-01");
        addEmp("Henry Thompson", "Sales",       "Account Executive",  67000, "henry@corp.com",  "2022-04-14");
        addEmp("Isla Chen",      "Finance",     "Accountant",         71000, "isla@corp.com",   "2020-09-08");
        addEmp("James Kowalski", "HR",          "Recruiter",          58000, "james@corp.com",  "2023-06-27");
        addEmp("Karen Osei",     "Engineering", "QA Engineer",        74000, "karen@corp.com",  "2021-02-11");
        addEmp("Leo Fernandez",  "Marketing",   "Content Strategist", 61000, "leo@corp.com",    "2022-10-03");
        addEmp("Maya Williams",  "Operations",  "Operations Manager", 89000, "maya@corp.com",   "2017-08-16");
        addEmp("Nathan Blake",   "Operations",  "Logistics Coord",    64000, "nathan@corp.com", "2023-03-22");
        addEmp("Olivia Johnson", "Engineering", "Tech Lead",         105000, "olivia@corp.com", "2016-06-01");
    }

    static void addEmp(String name, String dept, String role,
                       double salary, String email, String date) {
        empList.addLast(new Employee(nextId++, name, dept, role, salary, email, date));
    }

    // ================================================================
    //  ROLE HELPERS
    // ================================================================
    static boolean isAdmin()    { return currentUser != null && currentUser.role.equals("ADMIN"); }
    static boolean canManage()  { return currentUser != null &&
            (currentUser.role.equals("ADMIN") || currentUser.role.equals("MANAGER")); }
    static void    noAccess()   {
        Display.err("Access denied. Your role: " +
                (currentUser != null ? currentUser.role : "N/A"));
        Display.pause();
    }

    // ================================================================
    //  LOGIN LOOP
    //  Shows authentication menu until a user logs in or exits.
    // ================================================================
    static void loginLoop() {
        while (true) {
            Display.printLoginScreen();
            Display.printMenu("AUTHENTICATION MENU", new String[]{
                "[1] Login",
                "[2] Register New User",
                "[0] Exit Application"
            });
            switch (Display.input()) {
                case "1"  -> doLogin();
                case "2"  -> doRegister();
                case "0"  -> { Display.info("Goodbye!"); System.exit(0); }
                default   -> Display.warn("Invalid option. Enter 1, 2, or 0.");
            }
        }
    }

    // ----------------------------------------------------------------
    //  Login: hash-table lookup + password hash comparison
    //  DSA: UserHashTable.authenticate  O(1) average
    // ----------------------------------------------------------------
    static void doLogin() {
        Display.section("USER LOGIN  [Hash Table Lookup + Password Hashing]");
        Display.prompt("Username"); String username = Display.input();
        Display.prompt("Password"); String password = Display.input();

        String result = authTable.authenticate(username, password);
        switch (result) {
            case "OK" -> {
                currentUser = authTable.lookup(username);
                Display.ok("Login successful! Welcome, " + username +
                           " [" + currentUser.role + "]");
                Display.pause();
                mainMenu();
            }
            case "NOT_FOUND" -> Display.err("Username not found.");
            case "LOCKED"    -> Display.err(
                    "Account LOCKED after 3 failed attempts. Contact an admin.");
            default -> {
                if (result.startsWith("WRONG:"))
                    Display.err("Incorrect password. " +
                                result.split(":")[1] + " attempt(s) remaining.");
            }
        }
    }

    // ----------------------------------------------------------------
    //  Register: insert new user into hash table
    //  DSA: UserHashTable.insert  O(1) average
    // ----------------------------------------------------------------
    static void doRegister() {
        Display.section("REGISTER NEW USER");
        Display.prompt("Username");                    String username = Display.input();
        Display.prompt("Password");                    String password = Display.input();
        Display.prompt("Role (ADMIN / MANAGER / VIEWER)");
        String role = Display.input().toUpperCase();

        if (!Set.of("ADMIN", "MANAGER", "VIEWER").contains(role)) {
            Display.err("Invalid role. Must be ADMIN, MANAGER, or VIEWER.");
            return;
        }
        if (register(username, password, role))
            Display.ok("User '" + username + "' registered as " + role + ".");
        else
            Display.err("Username '" + username + "' already exists.");
    }

    // ================================================================
    //  MAIN MENU
    //  Shown after successful login; routes to feature sub-menus.
    // ================================================================
    static void mainMenu() {
        while (true) {
            Display.section("MAIN MENU  --  " + currentUser.username +
                            " [" + currentUser.role + "]");
            Display.printMenu("NAVIGATE", new String[]{
                "[1] Employee Management  (MANAGER / ADMIN)",
                "[2] Search Employees",
                "[3] Sort and View Records",
                "[4] View All Employees",
                "[5] Algorithm Complexity Reference",
                "[0] Logout"
            });
            switch (Display.input()) {
                case "1" -> { if (canManage()) empMenu(); else noAccess(); }
                case "2" -> searchMenu();
                case "3" -> sortMenu();
                case "4" -> { Display.printTable(empList.toArray()); Display.pause(); }
                case "5" -> { Display.printComplexity(); Display.pause(); }
                case "0" -> { currentUser = null; Display.info("Logged out."); return; }
                default  -> Display.warn("Enter a number from 0 to 5.");
            }
        }
    }

    // ================================================================
    //  EMPLOYEE MANAGEMENT MENU
    //  DSA: Doubly Linked List operations
    //   addLast O(1)  |  removeById O(n)  |  findById O(n)
    // ================================================================
    static void empMenu() {
        while (true) {
            Display.section("EMPLOYEE MANAGEMENT  [Doubly Linked List]");
            Display.info("DS: Doubly Linked List  |  addLast O(1)  |" +
                         " removeById O(n)  |  findById O(n)");
            Display.printMenu("EMPLOYEE CRUD", new String[]{
                "[1] Add New Employee",
                "[2] Update Employee  (ADMIN only)",
                "[3] Remove Employee  (ADMIN only)",
                "[4] View Employee by ID",
                "[5] View All Employees",
                "[6] Filter by Department",
                "[0] Back to Main Menu"
            });
            switch (Display.input()) {
                case "1" -> addEmployee();
                case "2" -> { if (isAdmin()) updateEmployee(); else noAccess(); }
                case "3" -> { if (isAdmin()) removeEmployee(); else noAccess(); }
                case "4" -> viewById();
                case "5" -> { Display.printTable(empList.toArray()); Display.pause(); }
                case "6" -> filterDept();
                case "0" -> { return; }
                default  -> Display.warn("Enter a number from 0 to 6.");
            }
        }
    }

    // ----------------------------------------------------------------
    //  Add Employee  --  DLL.addLast  O(1)
    // ----------------------------------------------------------------
    static void addEmployee() {
        Display.section("ADD EMPLOYEE  [DLL addLast -> O(1)]");
        try {
            Display.prompt("Full Name");
            String name = Display.input();

            Display.prompt("Department");
            String dept = Display.input();

            Display.prompt("Role");
            String role = Display.input();

            Display.prompt("Salary");
            double salary = Double.parseDouble(Display.input());

            Display.prompt("Email");
            String email = Display.input();

            Display.prompt("Join Date (YYYY-MM-DD)");
            String date = Display.input();

            Employee e = new Employee(nextId++, name, dept, role, salary, email, date);
            empList.addLast(e);
            Display.ok("Employee added! Assigned ID: " + e.id);
            Display.printCard(e);
        } catch (NumberFormatException ex) {
            Display.err("Invalid salary value. Please enter a number.");
        }
        Display.pause();
    }

    // ----------------------------------------------------------------
    //  Update Employee  --  DLL.findById O(n) + in-place field update
    // ----------------------------------------------------------------
    static void updateEmployee() {
        Display.section("UPDATE EMPLOYEE  [findById O(n) + update O(1)]");
        try {
            Display.prompt("Employee ID");
            int id = Integer.parseInt(Display.input());
            Employee e = empList.findById(id);
            if (e == null) {
                Display.err("Employee ID " + id + " not found.");
                Display.pause();
                return;
            }
            Display.printCard(e);
            Display.info("Press ENTER to keep the current value.");

            Display.prompt("New Name    [" + e.name + "]");
            String n = Display.input();
            if (!n.isEmpty()) e.name = n;

            Display.prompt("New Dept    [" + e.dept + "]");
            String d = Display.input();
            if (!d.isEmpty()) e.dept = d;

            Display.prompt("New Role    [" + e.role + "]");
            String r = Display.input();
            if (!r.isEmpty()) e.role = r;

            Display.prompt("New Salary  [" + e.salary + "]");
            String s = Display.input();
            if (!s.isEmpty()) e.salary = Double.parseDouble(s);

            Display.ok("Employee record updated.");
            Display.printCard(e);
        } catch (NumberFormatException ex) {
            Display.err("Invalid input.");
        }
        Display.pause();
    }

    // ----------------------------------------------------------------
    //  Remove Employee  --  DLL.removeById  O(n)
    // ----------------------------------------------------------------
    static void removeEmployee() {
        Display.section("REMOVE EMPLOYEE  [DLL removeById -> O(n)]");
        try {
            Display.prompt("Employee ID");
            int id = Integer.parseInt(Display.input());
            Employee e = empList.findById(id);
            if (e == null) {
                Display.err("Employee not found.");
                Display.pause();
                return;
            }
            Display.printCard(e);
            Display.prompt("Confirm deletion? (yes / no)");
            if (Display.input().equalsIgnoreCase("yes")) {
                empList.removeById(id);
                Display.ok("Employee " + id + " removed from Doubly Linked List.");
            } else {
                Display.info("Deletion cancelled.");
            }
        } catch (NumberFormatException ex) {
            Display.err("Invalid ID.");
        }
        Display.pause();
    }

    // ----------------------------------------------------------------
    //  View Single Employee by ID
    // ----------------------------------------------------------------
    static void viewById() {
        Display.prompt("Employee ID");
        try {
            Employee e = empList.findById(Integer.parseInt(Display.input()));
            if (e != null) Display.printCard(e);
            else           Display.err("Employee not found.");
        } catch (NumberFormatException ex) {
            Display.err("Invalid ID.");
        }
        Display.pause();
    }

    // ----------------------------------------------------------------
    //  Filter Employees by Department  --  DLL.filterByDept  O(n)
    // ----------------------------------------------------------------
    static void filterDept() {
        Display.prompt("Department name");
        String dept = Display.input();
        List<Employee> results = empList.filterByDept(dept);
        if (results.isEmpty()) {
            Display.warn("No employees found in department: " + dept);
        } else {
            Display.ok(results.size() + " employee(s) found in " + dept + ":");
            Display.printTable(results.toArray(new Employee[0]));
        }
        Display.pause();
    }

    // ================================================================
    //  SEARCH MENU
    //  Linear Search: works on the DLL directly       O(n)
    //  Binary Search: requires a sorted array first   O(log n)
    // ================================================================
    static void searchMenu() {
        while (true) {
            Display.section("SEARCH EMPLOYEES");
            Display.printMenu("SEARCH ALGORITHMS", new String[]{
                "--- LINEAR SEARCH  (Linked List, O(n)) ---",
                "[1] By Employee ID",
                "[2] By Name  (partial match)",
                "[3] By Department",
                "[4] By Salary Range",
                "--- BINARY SEARCH  (Sorted Array, O(log n)) ---",
                "[5] By Employee ID",
                "[6] By Exact Name",
                "[7] All employees with salary >= threshold",
                "[0] Back to Main Menu"
            });
            switch (Display.input()) {
                case "1" -> srLinearId();
                case "2" -> srLinearName();
                case "3" -> srLinearDept();
                case "4" -> srLinearSalary();
                case "5" -> srBinaryId();
                case "6" -> srBinaryName();
                case "7" -> srBinarySalaryLB();
                case "0" -> { return; }
                default  -> Display.warn("Enter a number from 0 to 7.");
            }
        }
    }

    // ---- Search handlers ----

    static void srLinearId() {
        Display.info("LINEAR SEARCH by ID  |  Time: O(n)  |  Space: O(1)");
        Display.prompt("Employee ID");
        try {
            Search.Result r = Search.linearById(empList, Integer.parseInt(Display.input()));
            Display.printSearchStats(r);
            if (r.found()) Display.printCard(r.emp);
            else           Display.err("Employee not found.");
        } catch (NumberFormatException ex) { Display.err("Invalid ID."); }
        Display.pause();
    }

    static void srLinearName() {
        Display.info("LINEAR SEARCH by Name  |  Time: O(n)  |  Partial match");
        Display.prompt("Name (partial)");
        Search.Result r = Search.linearByName(empList, Display.input());
        Display.printSearchStats(r);
        if (r.found()) Display.printTable(r.list.toArray(new Employee[0]));
        else           Display.err("No matching employees found.");
        Display.pause();
    }

    static void srLinearDept() {
        Display.info("LINEAR SEARCH by Department  |  Time: O(n)");
        Display.prompt("Department");
        Search.Result r = Search.linearByDept(empList, Display.input());
        Display.printSearchStats(r);
        if (r.found()) Display.printTable(r.list.toArray(new Employee[0]));
        else           Display.err("No employees in that department.");
        Display.pause();
    }

    static void srLinearSalary() {
        Display.info("LINEAR SEARCH by Salary Range  |  Time: O(n)");
        try {
            Display.prompt("Minimum Salary");
            double min = Double.parseDouble(Display.input());
            Display.prompt("Maximum Salary");
            double max = Double.parseDouble(Display.input());
            Search.Result r = Search.linearBySalary(empList, min, max);
            Display.printSearchStats(r);
            if (r.found()) Display.printTable(r.list.toArray(new Employee[0]));
            else           Display.warn("No employees in range $" + min + " to $" + max);
        } catch (NumberFormatException ex) { Display.err("Invalid salary value."); }
        Display.pause();
    }

    static void srBinaryId() {
        Display.info("BINARY SEARCH by ID  |  Time: O(log n)  |  Pre-sorting with Quick Sort...");
        Employee[] sorted = Sort.quick(empList.toArray(), Sort.Key.ID).arr;
        Display.prompt("Employee ID");
        try {
            Search.Result r = Search.binaryById(sorted, Integer.parseInt(Display.input()));
            Display.printSearchStats(r);
            if (r.found()) Display.printCard(r.emp);
            else           Display.err("Employee not found.");
        } catch (NumberFormatException ex) { Display.err("Invalid ID."); }
        Display.pause();
    }

    static void srBinaryName() {
        Display.info("BINARY SEARCH by Name  |  Time: O(log n)  |  Exact match  |  Pre-sorting with Merge Sort...");
        Employee[] sorted = Sort.merge(empList.toArray(), Sort.Key.NAME).arr;
        Display.prompt("Exact Full Name");
        Search.Result r = Search.binaryByName(sorted, Display.input());
        Display.printSearchStats(r);
        if (r.found()) Display.printCard(r.emp);
        else           Display.err("No exact match found.");
        Display.pause();
    }

    static void srBinarySalaryLB() {
        Display.info("BINARY SEARCH lower bound  |  Time: O(n log n + log n)  |  Pre-sorting with Merge Sort...");
        try {
            Employee[] sorted = Sort.merge(empList.toArray(), Sort.Key.SALARY).arr;
            Display.prompt("Minimum Salary threshold ($)");
            double threshold = Double.parseDouble(Display.input());
            int idx = Search.binarySalaryLB(sorted, threshold);
            if (idx == -1) {
                Display.warn("No employees with salary >= $" + threshold);
            } else {
                int count = sorted.length - idx;
                Display.ok(count + " employee(s) with salary >= $" + threshold + ":");
                Display.printTable(Arrays.copyOfRange(sorted, idx, sorted.length));
            }
        } catch (NumberFormatException ex) { Display.err("Invalid salary value."); }
        Display.pause();
    }

    // ================================================================
    //  SORT MENU
    //  Each algorithm runs on a snapshot of empList (DLL -> array).
    //  The live DLL is never modified by sorting operations.
    // ================================================================
    static void sortMenu() {
        while (true) {
            Display.section("SORT EMPLOYEE RECORDS");
            Display.printMenu("SORTING ALGORITHMS", new String[]{
                "[1] Bubble Sort       O(n^2)       stable",
                "[2] Insertion Sort    O(n^2)       stable",
                "[3] Selection Sort    O(n^2)       not stable",
                "[4] Merge Sort        O(n log n)   stable  (reports)",
                "[5] Quick Sort        O(n log n)   in-place (interactive)",
                "[6] Compare All 5 Algorithms Side-by-Side",
                "[0] Back to Main Menu"
            });
            switch (Display.input()) {
                case "1" -> runSort("bubble");
                case "2" -> runSort("insertion");
                case "3" -> runSort("selection");
                case "4" -> runSort("merge");
                case "5" -> runSort("quick");
                case "6" -> compareAll();
                case "0" -> { return; }
                default  -> Display.warn("Enter a number from 0 to 6.");
            }
        }
    }

    // ---- Ask the user which field to sort by ----
    static Sort.Key pickKey() {
        Display.printMenu("Sort By", new String[]{
            "[1] ID",
            "[2] Name",
            "[3] Salary",
            "[4] Department"
        });
        return switch (Display.input()) {
            case "2" -> Sort.Key.NAME;
            case "3" -> Sort.Key.SALARY;
            case "4" -> Sort.Key.DEPT;
            default  -> Sort.Key.ID;
        };
    }

    // ---- Run a single named sort and display results ----
    static void runSort(String algorithm) {
        String title = algorithm.substring(0, 1).toUpperCase() +
                       algorithm.substring(1) + " Sort";
        Display.section(title);
        Sort.Key key = pickKey();
        Employee[] arr = empList.toArray();
        Sort.Res res = switch (algorithm) {
            case "bubble"    -> Sort.bubble(arr, key);
            case "insertion" -> Sort.insertion(arr, key);
            case "selection" -> Sort.selection(arr, key);
            case "merge"     -> Sort.merge(arr, key);
            default          -> Sort.quick(arr, key);
        };
        Display.printSortStats(res);
        Display.printTable(res.arr);
        Display.pause();
    }

    // ---- Run all 5 sorts and show a side-by-side comparison ----
    static void compareAll() {
        Display.section("ALL SORTING ALGORITHMS -- SIDE-BY-SIDE COMPARISON");
        Sort.Key key = pickKey();
        Employee[] arr = empList.toArray();
        Sort.Res[] results = {
            Sort.bubble(arr, key),
            Sort.insertion(arr, key),
            Sort.selection(arr, key),
            Sort.merge(arr, key),
            Sort.quick(arr, key)
        };
        Display.printCompareAll(results, key);
        Display.pause();
    }
}
