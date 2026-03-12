import java.util.*;

/**
 * ================================================================
 *  FILE 2: DSAAlgorithms.java
 *  Contains: Search, Sort
 *
 *  Algorithms Implemented:
 *   Search:
 *     - Linear Search by ID, Name (partial), Dept, Salary Range
 *     - Binary Search by ID, Name (exact), Salary lower bound
 *
 *   Sort:
 *     - Bubble Sort     O(n^2)      stable
 *     - Insertion Sort  O(n^2)      stable
 *     - Selection Sort  O(n^2)      not stable
 *     - Merge Sort      O(n log n)  stable,   O(n) space
 *     - Quick Sort      O(n log n)  not stable, in-place
 *
 *  Part of: DSA Enterprise Management System
 * ================================================================
 */

// ================================================================
//  ALGORITHMS: Searching
//
//  Linear Search: scan the DLL node by node -- O(n)
//  Binary Search: requires a sorted array    -- O(log n)
//
//  Result object records: algorithm name, step count,
//  elapsed nanoseconds, and found employee(s).
// ================================================================
class Search {

    // ---- Result wrapper ----
    static class Result {
        Employee       emp;    // single-match result
        List<Employee> list;   // multi-match result
        int    steps;
        long   ns;
        String algo;

        Result(Employee e, int steps, long ns, String algo) {
            this.emp = e; this.steps = steps; this.ns = ns; this.algo = algo;
        }
        Result(List<Employee> l, int steps, long ns, String algo) {
            this.list = l; this.steps = steps; this.ns = ns; this.algo = algo;
        }

        boolean found()     { return emp != null || (list != null && !list.isEmpty()); }
        int     foundCount(){ return emp != null ? 1 : (list != null ? list.size() : 0); }
    }

    // ----------------------------------------------------------------
    //  Linear Search by ID
    //  Works on unsorted DLL; visits each node until match found.
    //  Time: O(n)  |  Space: O(1)
    // ----------------------------------------------------------------
    static Result linearById(DLL dll, int target) {
        long t = System.nanoTime();
        int  steps = 0;
        DLL.Node cur = dll.head;
        while (cur != null) {
            steps++;
            if (cur.data.id == target)
                return new Result(cur.data, steps, System.nanoTime() - t, "Linear Search (ID)");
            cur = cur.next;
        }
        return new Result((Employee) null, steps, System.nanoTime() - t, "Linear Search (ID)");
    }

    // ----------------------------------------------------------------
    //  Linear Search by Name -- partial, case-insensitive
    //  Collects all matching employees into a list.
    //  Time: O(n)  |  Space: O(k) where k = matches found
    // ----------------------------------------------------------------
    static Result linearByName(DLL dll, String query) {
        long t = System.nanoTime();
        int  steps = 0;
        List<Employee> found = new ArrayList<>();
        DLL.Node cur = dll.head;
        while (cur != null) {
            steps++;
            if (cur.data.name.toLowerCase().contains(query.toLowerCase()))
                found.add(cur.data);
            cur = cur.next;
        }
        return new Result(found, steps, System.nanoTime() - t, "Linear Search (Name, partial)");
    }

    // ----------------------------------------------------------------
    //  Linear Search by Department -- case-insensitive
    //  Time: O(n)  |  Space: O(k)
    // ----------------------------------------------------------------
    static Result linearByDept(DLL dll, String dept) {
        long t = System.nanoTime();
        int  steps = 0;
        List<Employee> found = new ArrayList<>();
        DLL.Node cur = dll.head;
        while (cur != null) {
            steps++;
            if (cur.data.dept.equalsIgnoreCase(dept)) found.add(cur.data);
            cur = cur.next;
        }
        return new Result(found, steps, System.nanoTime() - t, "Linear Search (Department)");
    }

    // ----------------------------------------------------------------
    //  Linear Search by Salary Range [min, max]
    //  Time: O(n)  |  Space: O(k)
    // ----------------------------------------------------------------
    static Result linearBySalary(DLL dll, double min, double max) {
        long t = System.nanoTime();
        int  steps = 0;
        List<Employee> found = new ArrayList<>();
        DLL.Node cur = dll.head;
        while (cur != null) {
            steps++;
            if (cur.data.salary >= min && cur.data.salary <= max)
                found.add(cur.data);
            cur = cur.next;
        }
        return new Result(found, steps, System.nanoTime() - t, "Linear Search (Salary Range)");
    }

    // ----------------------------------------------------------------
    //  Binary Search by ID (sorted array required)
    //  Repeatedly halves the search space.
    //  Time: O(log n)  |  Space: O(1)
    // ----------------------------------------------------------------
    static Result binaryById(Employee[] sorted, int target) {
        long t = System.nanoTime();
        int  steps = 0, lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            steps++;
            int mid = (lo + hi) / 2;
            if      (sorted[mid].id == target) return new Result(sorted[mid], steps, System.nanoTime() - t, "Binary Search (ID)");
            else if (sorted[mid].id  < target) lo = mid + 1;
            else                               hi = mid - 1;
        }
        return new Result((Employee) null, steps, System.nanoTime() - t, "Binary Search (ID)");
    }

    // ----------------------------------------------------------------
    //  Binary Search by Name -- exact match, case-insensitive
    //  Array must be pre-sorted by name.
    //  Time: O(log n)  |  Space: O(1)
    // ----------------------------------------------------------------
    static Result binaryByName(Employee[] sorted, String target) {
        long t = System.nanoTime();
        int  steps = 0, lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            steps++;
            int mid = (lo + hi) / 2;
            int cmp = sorted[mid].name.compareToIgnoreCase(target);
            if      (cmp == 0) return new Result(sorted[mid], steps, System.nanoTime() - t, "Binary Search (Name)");
            else if (cmp  < 0) lo = mid + 1;
            else               hi = mid - 1;
        }
        return new Result((Employee) null, steps, System.nanoTime() - t, "Binary Search (Name)");
    }

    // ----------------------------------------------------------------
    //  Binary Search -- Lower Bound (first index with salary >= threshold)
    //  Returns the index, or -1 if no match.
    //  Array must be pre-sorted by salary ascending.
    //  Time: O(log n)  |  Space: O(1)
    // ----------------------------------------------------------------
    static int binarySalaryLB(Employee[] sorted, double threshold) {
        int lo = 0, hi = sorted.length - 1, result = -1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (sorted[mid].salary >= threshold) { result = mid; hi = mid - 1; }
            else lo = mid + 1;
        }
        return result;
    }
}


// ================================================================
//  ALGORITHMS: Sorting
//
//  All sort methods accept an Employee[] snapshot and a sort Key.
//  They return a Res object containing: sorted array, algorithm
//  name, comparison count, swap/merge count, and elapsed time.
//
//  The original DLL is never modified by sorting.
// ================================================================
class Sort {

    enum Key { ID, NAME, SALARY, DEPT }

    // Build a comparator for the chosen key
    static Comparator<Employee> cmp(Key k) {
        return switch (k) {
            case ID     -> Comparator.comparingInt(e -> e.id);
            case NAME   -> Comparator.comparing(e -> e.name.toLowerCase());
            case SALARY -> Comparator.comparingDouble(e -> e.salary);
            case DEPT   -> Comparator.comparing(e -> e.dept.toLowerCase());
        };
    }

    // ---- Result wrapper ----
    static class Res {
        Employee[] arr;
        String algo;
        int    comps, swaps;
        long   ns;

        Res(Employee[] arr, String algo, int comps, int swaps, long ns) {
            this.arr   = arr;
            this.algo  = algo;
            this.comps = comps;
            this.swaps = swaps;
            this.ns    = ns;
        }
    }

    // ----------------------------------------------------------------
    //  Bubble Sort -- O(n^2), stable, in-place
    //  Repeatedly swaps adjacent elements that are out of order.
    //  Early-exit optimisation: stop if no swap occurred in a pass.
    //  Best Case: O(n) when already sorted.
    // ----------------------------------------------------------------
    static Res bubble(Employee[] in, Key key) {
        Employee[] a = in.clone();
        Comparator<Employee> c = cmp(key);
        long t = System.nanoTime();
        int  comps = 0, swaps = 0;
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - i - 1; j++) {
                comps++;
                if (c.compare(a[j], a[j + 1]) > 0) {
                    Employee tmp = a[j]; a[j] = a[j + 1]; a[j + 1] = tmp;
                    swaps++;
                    swapped = true;
                }
            }
            if (!swapped) break;    // already sorted -- exit early
        }
        return new Res(a, "Bubble Sort", comps, swaps, System.nanoTime() - t);
    }

    // ----------------------------------------------------------------
    //  Insertion Sort -- O(n^2), stable, in-place
    //  Builds sorted section one element at a time by shifting.
    //  Efficient for small or nearly-sorted arrays (online sort).
    // ----------------------------------------------------------------
    static Res insertion(Employee[] in, Key key) {
        Employee[] a = in.clone();
        Comparator<Employee> c = cmp(key);
        long t = System.nanoTime();
        int  comps = 0, swaps = 0;
        for (int i = 1; i < a.length; i++) {
            Employee cur = a[i];
            int j = i - 1;
            while (j >= 0 && (comps++ > -1) && c.compare(a[j], cur) > 0) {
                a[j + 1] = a[j];
                j--;
                swaps++;
            }
            a[j + 1] = cur;
        }
        return new Res(a, "Insertion Sort", comps, swaps, System.nanoTime() - t);
    }

    // ----------------------------------------------------------------
    //  Selection Sort -- O(n^2), not stable, in-place
    //  Repeatedly selects the minimum unsorted element and places it.
    //  Minimises the number of swaps: exactly n-1 swaps in all cases.
    // ----------------------------------------------------------------
    static Res selection(Employee[] in, Key key) {
        Employee[] a = in.clone();
        Comparator<Employee> c = cmp(key);
        long t = System.nanoTime();
        int  comps = 0, swaps = 0;
        for (int i = 0; i < a.length - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < a.length; j++) {
                comps++;
                if (c.compare(a[j], a[minIdx]) < 0) minIdx = j;
            }
            if (minIdx != i) {
                Employee tmp = a[i]; a[i] = a[minIdx]; a[minIdx] = tmp;
                swaps++;
            }
        }
        return new Res(a, "Selection Sort", comps, swaps, System.nanoTime() - t);
    }

    // ----------------------------------------------------------------
    //  Merge Sort -- O(n log n), stable, O(n) auxiliary space
    //  Divide-and-conquer: split in half, sort each half, merge.
    //  Guaranteed O(n log n) in all cases. Preferred for reports.
    // ----------------------------------------------------------------
    static Res merge(Employee[] in, Key key) {
        Employee[] a = in.clone();
        int[] stats  = {0, 0};   // [0] = comparisons, [1] = merges
        long t       = System.nanoTime();
        mergeHelper(a, 0, a.length - 1, cmp(key), stats);
        return new Res(a, "Merge Sort", stats[0], stats[1], System.nanoTime() - t);
    }

    static void mergeHelper(Employee[] a, int l, int r,
                             Comparator<Employee> c, int[] st) {
        if (l >= r) return;
        int mid = (l + r) / 2;
        mergeHelper(a, l, mid, c, st);
        mergeHelper(a, mid + 1, r, c, st);

        // Merge the two sorted halves
        int n1 = mid - l + 1, n2 = r - mid;
        Employee[] L = Arrays.copyOfRange(a, l, mid + 1);
        Employee[] R = Arrays.copyOfRange(a, mid + 1, r + 1);
        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2) {
            st[0]++;
            if (c.compare(L[i], R[j]) <= 0) a[k++] = L[i++];
            else                             { a[k++] = R[j++]; st[1]++; }
        }
        while (i < n1) a[k++] = L[i++];
        while (j < n2) a[k++] = R[j++];
    }

    // ----------------------------------------------------------------
    //  Quick Sort -- O(n log n) average, O(n^2) worst, not stable
    //  Partitions around a pivot; highly cache-friendly.
    //  Preferred for interactive/dashboard sorting.
    // ----------------------------------------------------------------
    static Res quick(Employee[] in, Key key) {
        Employee[] a = in.clone();
        int[] stats  = {0, 0};   // [0] = comparisons, [1] = swaps
        long t       = System.nanoTime();
        quickHelper(a, 0, a.length - 1, cmp(key), stats);
        return new Res(a, "Quick Sort", stats[0], stats[1], System.nanoTime() - t);
    }

    static void quickHelper(Employee[] a, int lo, int hi,
                             Comparator<Employee> c, int[] st) {
        if (lo >= hi) return;
        int pi = partition(a, lo, hi, c, st);
        quickHelper(a, lo, pi - 1, c, st);
        quickHelper(a, pi + 1, hi, c, st);
    }

    static int partition(Employee[] a, int lo, int hi,
                          Comparator<Employee> c, int[] st) {
        Employee pivot = a[hi];
        int i = lo - 1;
        for (int j = lo; j < hi; j++) {
            st[0]++;
            if (c.compare(a[j], pivot) <= 0) {
                i++;
                Employee tmp = a[i]; a[i] = a[j]; a[j] = tmp;
                st[1]++;
            }
        }
        Employee tmp = a[i + 1]; a[i + 1] = a[hi]; a[hi] = tmp;
        st[1]++;
        return i + 1;
    }
}
