import java.util.*;

/**
 * ================================================================
 *  FILE 1: DSAModels.java
 *  Contains: Employee, User, UserHashTable, DLL
 *
 *  Data Structures Implemented:
 *   - Hash Table with Separate Chaining  (UserHashTable)
 *   - Polynomial Rolling Hash Function   (hash method)
 *   - DJB2-style Password Hash           (hashPass)
 *   - Doubly Linked List                 (DLL)
 *   - Rehashing with next-prime sizing   (rehash)
 *
 *  Part of: DSA Enterprise Management System
 * ================================================================
 */

// ================================================================
//  MODEL: Employee
//  Stores a single employee record. Acts as the data payload
//  for each node in the Doubly Linked List (DLL).
// ================================================================
class Employee {
    int    id;
    String name, dept, role, email, joinDate;
    double salary;

    Employee(int id, String name, String dept, String role,
             double salary, String email, String joinDate) {
        this.id       = id;
        this.name     = name;
        this.dept     = dept;
        this.role     = role;
        this.salary   = salary;
        this.email    = email;
        this.joinDate = joinDate;
    }

    @Override
    public String toString() {
        return String.format("%-6d %-22s %-16s %-18s $%-10.2f",
                id, name, dept, role, salary);
    }
}

// ================================================================
//  MODEL: User
//  Stores user credentials. The 'next' pointer enables
//  Separate Chaining inside UserHashTable buckets.
// ================================================================
class User {
    String  username, passHash, role;
    int     attempts;
    boolean locked;
    User    next;   // singly-linked chain for hash bucket

    User(String username, String passHash, String role) {
        this.username = username;
        this.passHash = passHash;
        this.role     = role;
    }
}

// ================================================================
//  DATA STRUCTURE: Hash Table (Separate Chaining)
//
//  Hash Function : h = (h * 31 + char) % tableSize  [polynomial]
//  Collision     : Linked list per bucket (separate chaining)
//  Load Factor   : 0.75 threshold -> triggers rehash
//
//  Time Complexity:
//    Insert  : O(1) average,  O(n) worst case
//    Lookup  : O(1) average,  O(n) worst case
//    Rehash  : O(n)
// ================================================================
class UserHashTable {
    private static final int    INITIAL_SIZE  = 17;
    private static final double LOAD_FACTOR   = 0.75;

    User[] buckets;
    int    size, tableSize;

    UserHashTable() {
        tableSize = INITIAL_SIZE;
        buckets   = new User[tableSize];
    }

    // Polynomial rolling hash: maps username -> bucket index
    int hash(String key) {
        long h = 0;
        for (char c : key.toCharArray()) {
            h = (h * 31 + c) % tableSize;
        }
        return (int) h;
    }

    // DJB2-style password hash: one-way transformation of plaintext
    static long hashPass(String password) {
        long h = 5381;
        for (char c : password.toCharArray()) {
            h = (h * 33 + c) & 0x7FFFFFFFFFFFFFFFL;
        }
        return h;
    }

    // Insert new user; returns false if username already exists
    boolean insert(User user) {
        if (lookup(user.username) != null) return false;
        if ((double)(size + 1) / tableSize > LOAD_FACTOR) rehash();
        int idx = hash(user.username);
        user.next    = buckets[idx];   // prepend to chain
        buckets[idx] = user;
        size++;
        return true;
    }

    // Lookup by username: traverse chain at hashed bucket
    User lookup(String username) {
        User cur = buckets[hash(username)];
        while (cur != null) {
            if (cur.username.equals(username)) return cur;
            cur = cur.next;
        }
        return null;
    }

    // Rehash: double table size, reinsert all entries -- O(n)
    void rehash() {
        User[] old  = buckets;
        tableSize   = nextPrime(tableSize * 2);
        buckets     = new User[tableSize];
        size        = 0;
        for (User head : old) {
            User cur = head;
            while (cur != null) {
                User nx  = cur.next;
                cur.next = null;
                insert(cur);
                cur = nx;
            }
        }
    }

    int nextPrime(int n) {
        while (!isPrime(n)) n++;
        return n;
    }

    boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    // Authenticate: hash input password and compare
    // Returns: "OK" | "NOT_FOUND" | "LOCKED" | "WRONG:<remaining>"
    String authenticate(String username, String password) {
        User u = lookup(username);
        if (u == null)  return "NOT_FOUND";
        if (u.locked)   return "LOCKED";
        if (hashPass(password) != Long.parseLong(u.passHash)) {
            u.attempts++;
            if (u.attempts >= 3) { u.locked = true; return "LOCKED"; }
            return "WRONG:" + (3 - u.attempts);
        }
        u.attempts = 0;
        return "OK";
    }
}

// ================================================================
//  DATA STRUCTURE: Doubly Linked List
//
//  Each node holds an Employee and two pointers (prev, next).
//  Enables O(1) insertion at tail and O(1) deletion given a node.
//
//  Time Complexity:
//    addLast    : O(1)
//    removeById : O(n)  -- must traverse to find node
//    findById   : O(n)
//    toArray    : O(n)
//    filterByDept: O(n)
// ================================================================
class DLL {

    // ---- Inner node class ----
    static class Node {
        Employee data;
        Node     prev, next;
        Node(Employee e) { data = e; }
    }

    Node head, tail;
    int  size;

    // Append to tail -- O(1)
    void addLast(Employee e) {
        Node n = new Node(e);
        if (head == null) {
            head = tail = n;
        } else {
            n.prev    = tail;
            tail.next = n;
            tail      = n;
        }
        size++;
    }

    // Remove node with matching id -- O(n)
    boolean removeById(int id) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.id == id) {
                if (cur.prev != null) cur.prev.next = cur.next;
                else                  head = cur.next;
                if (cur.next != null) cur.next.prev = cur.prev;
                else                  tail = cur.prev;
                size--;
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    // Linear traversal to find by id -- O(n)
    Employee findById(int id) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.id == id) return cur.data;
            cur = cur.next;
        }
        return null;
    }

    // Collect all nodes into an array snapshot -- O(n)
    Employee[] toArray() {
        Employee[] a = new Employee[size];
        Node cur = head;
        for (int i = 0; i < size; i++) {
            a[i] = cur.data;
            cur  = cur.next;
        }
        return a;
    }

    // Linear scan to collect employees in a department -- O(n)
    List<Employee> filterByDept(String dept) {
        List<Employee> res = new ArrayList<>();
        Node cur = head;
        while (cur != null) {
            if (cur.data.dept.equalsIgnoreCase(dept)) res.add(cur.data);
            cur = cur.next;
        }
        return res;
    }

    // Rebuild DLL from array (used after sorting) -- O(n)
    void fromArray(Employee[] a) {
        head = tail = null;
        size = 0;
        for (Employee e : a) addLast(e);
    }

    boolean existsById(int id) { return findById(id) != null; }
}
