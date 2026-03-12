import java.util.*;

/**
 * ================================================================
 *  FILE 3: DSADisplay.java
 *  Contains: Display (all console output helpers)
 *
 *  Responsibilities:
 *   - Plain-text banners, menus, tables, cards
 *   - Search stats and sort metrics printing
 *   - Algorithm complexity reference table
 *   - Utility: ok / err / warn / info / prompt / pause
 *
 *  No ANSI colour codes. No animations.
 *  All output is plain ASCII for maximum compatibility.
 *
 *  Part of: DSA Enterprise Management System
 * ================================================================
 */
class Display {

    private static final Scanner SC = new Scanner(System.in);

    // ================================================================
    //  BANNER  (plain ASCII, no colour)
    // ================================================================
    static void printBanner() {
        System.out.println();
        System.out.println("  ============================================================");
        System.out.println("        DSA ENTERPRISE MANAGEMENT SYSTEM");
        System.out.println("        Console Application -- Java");
        System.out.println("  ============================================================");
        System.out.println("   Data Structures:  Hash Table | Doubly Linked List");
        System.out.println("   Algorithms:       Linear & Binary Search | 5 Sort Methods");
        System.out.println("  ============================================================");
        System.out.println();
    }

    // ================================================================
    //  LOGIN SCREEN
    // ================================================================
    static void printLoginScreen() {
        System.out.println();
        System.out.println("  +------------------------------------------+");
        System.out.println("  |         USER AUTHENTICATION               |");
        System.out.println("  +------------------------------------------+");
        System.out.println("  |  DSA: Hash Table + Polynomial Hashing     |");
        System.out.println("  |       Separate Chaining Collision Res.    |");
        System.out.println("  +------------------------------------------+");
        System.out.println("  |  Default accounts:                        |");
        System.out.println("  |    admin   / admin123     [ADMIN]         |");
        System.out.println("  |    manager / manager123   [MANAGER]       |");
        System.out.println("  |    viewer  / viewer123    [VIEWER]        |");
        System.out.println("  +------------------------------------------+");
    }

    // ================================================================
    //  NUMBERED MENU
    //  title   : heading line
    //  options : array of menu item strings
    // ================================================================
    static void printMenu(String title, String[] options) {
        System.out.println();
        System.out.println("  +----------------------------------------------------+");
        System.out.printf ("  |  %-48s|%n", title);
        System.out.println("  +----------------------------------------------------+");
        for (String opt : options) {
            System.out.printf("  |  %-48s|%n", trunc(opt, 48));
        }
        System.out.println("  +----------------------------------------------------+");
        System.out.print("\n  > ");
    }

    // ================================================================
    //  SECTION HEADER  (used above each major operation)
    // ================================================================
    static void section(String title) {
        System.out.println();
        System.out.println("  ================================================================");
        System.out.printf ("    %s%n", title);
        System.out.println("  ================================================================");
    }

    // ================================================================
    //  EMPLOYEE TABLE
    //  Prints a formatted ASCII table of an Employee array.
    //  Handles empty/null input gracefully.
    // ================================================================
    static void printTable(Employee[] arr) {
        if (arr == null || arr.length == 0) {
            warn("No records to display.");
            return;
        }
        String divider = "  +--------+----------------------+----------------+------------------+--------------+";
        System.out.println(divider);
        System.out.printf("  | %-6s | %-20s | %-14s | %-16s | %-12s |%n",
                "ID", "Name", "Department", "Role", "Salary");
        System.out.println(divider);
        for (Employee e : arr) {
            System.out.printf("  | %-6d | %-20s | %-14s | %-16s | $%-11s |%n",
                    e.id,
                    trunc(e.name, 20),
                    trunc(e.dept, 14),
                    trunc(e.role, 16),
                    String.format("%,.0f", e.salary));
        }
        System.out.println(divider);
        System.out.printf("  Total: %d record(s)%n", arr.length);
    }

    // ================================================================
    //  EMPLOYEE CARD  (detailed single-employee view)
    // ================================================================
    static void printCard(Employee e) {
        System.out.println();
        System.out.println("  +---------------------------------------+");
        System.out.println("  |         EMPLOYEE DETAILS              |");
        System.out.println("  +---------------------------------------+");
        prow("ID",         String.valueOf(e.id));
        prow("Name",       e.name);
        prow("Department", e.dept);
        prow("Role",       e.role);
        prow("Salary",     "$" + String.format("%,.2f", e.salary));
        prow("Email",      e.email);
        prow("Join Date",  e.joinDate);
        System.out.println("  +---------------------------------------+");
    }

    // Prints one key-value row inside the card box
    private static void prow(String label, String value) {
        System.out.printf("  |  %-12s : %-23s|%n", label, trunc(value, 23));
    }

    // ================================================================
    //  SEARCH STATISTICS
    //  Shows algorithm name, step count, time, and result count.
    // ================================================================
    static void printSearchStats(Search.Result r) {
        System.out.println();
        System.out.println("  +-------------------------------------------+");
        System.out.printf ("  |  %-43s|%n", " " + r.algo);
        System.out.printf ("  |  Steps / Comparisons : %-20d |%n", r.steps);
        System.out.printf ("  |  Time elapsed        : %-17s ns |%n", r.ns);
        System.out.printf ("  |  Results found       : %-20d |%n", r.foundCount());
        System.out.println("  +-------------------------------------------+");
    }

    // ================================================================
    //  SORT METRICS
    //  Shows algorithm name, comparison count, swap count, and time.
    // ================================================================
    static void printSortStats(Sort.Res r) {
        System.out.println();
        System.out.println("  +--------------------------------------------+");
        System.out.println("  |  SORT METRICS                              |");
        System.out.println("  +--------------------------------------------+");
        System.out.printf ("  |  Algorithm    : %-28s|%n", r.algo);
        System.out.printf ("  |  Records      : %-28d|%n", r.arr.length);
        System.out.printf ("  |  Comparisons  : %-28d|%n", r.comps);
        System.out.printf ("  |  Swaps/Merges : %-28d|%n", r.swaps);
        System.out.printf ("  |  Time (ns)    : %-28d|%n", r.ns);
        System.out.println("  +--------------------------------------------+");
    }

    // ================================================================
    //  SORT COMPARISON TABLE  (all 5 algorithms side-by-side)
    // ================================================================
    static void printCompareAll(Sort.Res[] results, Sort.Key key) {
        System.out.println();
        String div = "  +--------------------+--------------+--------------+--------------------+";
        System.out.println(div);
        System.out.printf("  | %-18s | %-12s | %-12s | %-18s |%n",
                "Algorithm", "Comparisons", "Swaps", "Time (ns)");
        System.out.println(div);
        for (Sort.Res r : results) {
            System.out.printf("  | %-18s | %-12d | %-12d | %-18d |%n",
                    r.algo, r.comps, r.swaps, r.ns);
        }
        System.out.println(div);
        System.out.printf("  n = %d records  |  Sorted by: %s%n",
                results[0].arr.length, key);
    }

    // ================================================================
    //  ALGORITHM COMPLEXITY REFERENCE  (Big-O table)
    // ================================================================
    static void printComplexity() {
        section("ALGORITHM COMPLEXITY REFERENCE -- Big-O");
        System.out.println();
        String div = "  +--------------------+-------------+-------------+-------------+--------+";
        System.out.println(div);
        System.out.printf("  | %-18s | %-11s | %-11s | %-11s | %-6s |%n",
                "Algorithm", "Best", "Average", "Worst", "Stable");
        System.out.println(div);
        String[][] rows = {
            {"Bubble Sort",    "O(n)",       "O(n^2)",     "O(n^2)",     "Yes"},
            {"Insertion Sort", "O(n)",       "O(n^2)",     "O(n^2)",     "Yes"},
            {"Selection Sort", "O(n^2)",     "O(n^2)",     "O(n^2)",     "No"},
            {"Merge Sort",     "O(n log n)", "O(n log n)", "O(n log n)", "Yes"},
            {"Quick Sort",     "O(n log n)", "O(n log n)", "O(n^2)*",    "No"},
            {"Linear Search",  "O(1)",       "O(n)",       "O(n)",       "N/A"},
            {"Binary Search",  "O(1)",       "O(log n)",   "O(log n)",   "N/A"},
            {"Hash Lookup",    "O(1)",       "O(1)",       "O(n)",       "N/A"},
        };
        for (String[] row : rows) {
            System.out.printf("  | %-18s | %-11s | %-11s | %-11s | %-6s |%n",
                    row[0], row[1], row[2], row[3], row[4]);
        }
        System.out.println(div);
        System.out.println("  * Quick Sort worst case with poor pivot; avoided with randomisation.");
    }

    // ================================================================
    //  UTILITY METHODS
    // ================================================================

    /** Print a success message */
    static void ok(String msg)     { System.out.println("\n  [OK]   " + msg); }

    /** Print an error message */
    static void err(String msg)    { System.out.println("\n  [ERR]  " + msg); }

    /** Print a warning message */
    static void warn(String msg)   { System.out.println("\n  [WARN] " + msg); }

    /** Print an informational message */
    static void info(String msg)   { System.out.println("  [INFO] " + msg); }

    /** Print an inline prompt label */
    static void prompt(String msg) { System.out.print("  " + msg + " : "); }

    /** Wait for user to press ENTER before continuing */
    static void pause() {
        System.out.print("\n  Press ENTER to continue...");
        SC.nextLine();
    }

    /** Read and trim a line of user input */
    static String input() { return SC.nextLine().trim(); }

    /** Truncate a string to n characters, appending '...' if cut */
    static String trunc(String s, int n) {
        if (s == null) return "";
        return s.length() <= n ? s : s.substring(0, n - 3) + "...";
    }
}
