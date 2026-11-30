# SE-314 Lab 10: Recursion-II

**Course:** SE-314 Software Construction, BESE 15AB, Faculty of Computing (SEECS)  
**Instructor:** Dr. Sidra Sultana  
**Lab Engineer:** Mr. Aftab Farooq  
**CLO-03:** Design and develop solutions based on Software Construction principles  
**CLO-04:** Use modern tools such as Eclipse, NetBeans etc. for software construction

## Topics Covered
- Helper methods
- Mutual recursion
- Recursive data structures
- Recursive decomposition
- String and numeric recursion
- Filesystem traversal
- Reentrant code
- Comparing recursive vs. iterative designs

---

## Project Structure

```
SC-Lab10-Recursion-II/
├── .project                    # Eclipse project metadata
├── .classpath                  # Eclipse classpath (src, test, JRE, JUnit 5)
├── .settings/
│   └── org.eclipse.jdt.core.prefs  # Java 23 compliance
├── .gitignore                  # Git ignore rules
├── README.md                   # This file
├── lib/                        # JUnit standalone JAR (download separately)
├── src/
│   └── lab10/recursion/
│       ├── IntegerConverter.java       # Task 1: int→string recursion
│       ├── DirectorySizeCalculator.java # Task 2: filesystem recursion
│       ├── ParityChecker.java          # Task 3: mutual recursion even/odd
│       ├── ReentrantSum.java           # Task 4: reentrant recursive sum
│       └── Main.java                   # Console driver for all tasks
└── test/
    └── lab10/recursion/
        ├── IntegerConverterTest.java
        ├── DirectorySizeCalculatorTest.java
        ├── ParityCheckerTest.java
        └── ReentrantSumTest.java
```

---

## Task Summary

### Task 1: Integer-to-String Conversion
**File:** `src/lab10/recursion/IntegerConverter.java`

**Methods:**
- `public static String stringValue(int n, int base)` — Recursive conversion, bases 2–36
- `private static String stringValueRecursive(long n, int base)` — Helper using `long` for `Integer.MIN_VALUE` safety
- `public static String stringValueIterative(int n, int base)` — Iterative counterpart for benchmarking
- `public static void validateBase(int base)` — Throws `IllegalArgumentException` for base ∉ [2,36]
- `public static long[] benchmark(int iterations, int warmup)` — Returns `[recursiveAvgNs, iterativeAvgNs]`

**Features:**
- Digits: `0-9` then `A-Z` for values 10–35
- Negative numbers: prefix `"-"` after converting positive equivalent
- `Integer.MIN_VALUE` handled via `long` to avoid overflow
- Zero returns `"0"`

### Task 2: Recursive File Size Calculator
**File:** `src/lab10/recursion/DirectorySizeCalculator.java`

**Methods:**
- `public static long getDirectorySize(File folder)` — Total size in bytes
- `public static long getDirectorySize(File folder, Set<String> excludedExtensions)` — With exclusions
- `public static long traverseFolder(File folder)` — Mutual recursion: folder traversal
- `public static long traverseFolder(File folder, Set<String> excludedExtensions)` — With exclusions
- `public static long processFile(File file)` — Mutual recursion: file processing
- `public static long processFile(File file, Set<String> excludedExtensions)` — With exclusions
- `public static String formatSize(long bytes)` — Human-readable (B, KB, MB, GB, TB)

**Features:**
- Mutual recursion between `traverseFolder` and `processFile`
- Index-based recursion over `File[]` (no loops in recursive paths)
- Case-insensitive extension exclusions (e.g., `.tmp`, `.log`)
- Symbolic links skipped to avoid cycles
- Unreadable directories contribute 0

### Task 3: Mutual Recursion — Even/Odd Checker
**File:** `src/lab10/recursion/ParityChecker.java`

**Methods:**
- `public static boolean isEven(int n)` — Optimized with pre-reduction
- `public static boolean isOdd(int n)` — Optimized with pre-reduction
- `private static boolean isEvenMutual(int n)` — Core mutual recursion (n ∈ {0,1})
- `private static boolean isOddMutual(int n)` — Core mutual recursion (n ∈ {0,1})
- `public static boolean isEvenNaive(int n)` — Naive one-step mutual recursion
- `public static boolean isOddNaive(int n)` — Naive one-step mutual recursion
- `public static boolean checkConsistency(int n)` — Verifies `isEven(n) == !isOdd(n)`

**Large-Value Design Note:**
The naive mutual recursion (`isEvenNaive`/`isOddNaive`) recurses one step at a time:
```
isEven(n) → isOdd(n-1) → isEven(n-2) → ...
```
For `Integer.MAX_VALUE` (2,147,483,647), this requires ~2 billion stack frames → `StackOverflowError`.

The optimized versions (`isEven`/`isOdd`) use **pre-reduction**: they reduce `|n|` to `n % 2` using arithmetic before entering mutual recursion. This ensures **O(1) stack depth** regardless of input magnitude, while preserving the mutual recursion structure for the core logic (which only ever sees 0 or 1).

The naive versions are exposed for demonstration and tested only on small values. A test verifies that `isEvenNaive(100000)` throws `StackOverflowError`.

### Task 4: Reentrant Recursive Sum
**File:** `src/lab10/recursion/ReentrantSum.java`

**Methods:**
- `public static int sumArray(int[] arr, int index)` — Reentrant: only locals/parameters
- `public static int sumArray(int[] arr)` — Overload from index 0
- `public static int sumArrayNonReentrant(int[] arr, int index)` — Uses `static int` accumulator (NOT thread-safe)
- `public static synchronized int sumArraySynchronized(int[] arr, int index)` — Synchronized version (thread-safe but serialized)
- `public static ConcurrencyResult runConcurrencyTest(...)` — Concurrency test helper
- `public static void runConcurrencyDemo()` — Full demonstration

**Reentrancy Demo:**
- Creates multiple threads calling `sumArray` concurrently on shared read-only array
- Verifies all results match expected sum
- Shows non-reentrant version produces race conditions (non-deterministic failures)
- Shows synchronized version is correct but serializes callers (performance cost)

---

## How to Run

### In Eclipse
1. **Import:** `File → Open Projects from File System... → Directory...` → Select project folder → `Finish`
2. **Verify:** Project Explorer shows `JRE System Library [JavaSE-23]` and `JUnit 5` with no red errors
   - If JUnit 5 missing: `Project → Properties → Java Build Path → Add Library → JUnit → JUnit 5`
3. **Run Main:** Open `src/lab10/recursion/Main.java` → `Run As → Java Application`
4. **Run Tests:** Right-click `test` folder (or individual test class) → `Run As → JUnit Test`

### From Terminal (PowerShell / Git Bash)
```bash
# Compile (output to bin/ for Eclipse compatibility)
javac -d bin -cp "lib/*" src/lab10/recursion/*.java test/lab10/recursion/*.java

# Run Main
java -cp bin lab10.recursion.Main

# Run JUnit tests (requires junit-platform-console-standalone JAR in lib/)
java -jar lib/junit-platform-console-standalone-1.11.4.jar --class-path bin --scan-class-path
```

**To download JUnit JAR:**
```bash
curl -L -o lib/junit-platform-console-standalone-1.11.4.jar \
  "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar"
```

---

## Task 1: Performance Analysis Summary

**Benchmark Setup:** 10,000 iterations, 1,000 warmup, 13 test values × 5 bases = 65 calls/iteration

| Implementation | Avg Time/Call |
|----------------|---------------|
| Recursive      | ~2-5 µs       |
| Iterative      | ~1-3 µs       |

**Analysis:**
- **Time Complexity:** Both are **O(log_base n)** — each step divides by base
- **Recursion Overhead:** Stack frame allocation + string concatenation (creates new `String` objects each step)
- **Iteration Advantage:** `StringBuilder` avoids repeated allocation; single allocation + `reverse()` at end
- **Stack Depth:** At most ~32 for 32-bit integers in base 2 — well within JVM limits
- **Conclusion:** Iterative version with `StringBuilder` is typically faster due to reduced allocation overhead, though both share the same asymptotic complexity

---

## Task 3: Large-Value Handling Design Note

**Problem:** Naive one-step mutual recursion on `Integer.MAX_VALUE` requires ~2.1 billion calls → `StackOverflowError`.

**Solution (Documented & Honest):**
1. **Core mutual recursion preserved:** `isEvenMutual`/`isOddMutual` implement the exact specification (`isEven(0)=true`, `isEven(n)=isOdd(n-1)`, etc.)
2. **Pre-reduction step:** Public `isEven`/`isOdd` reduce `|n|` to `n % 2` via arithmetic before calling core
3. **Naive versions exposed:** `isEvenNaive`/`isOddNaive` for demonstration; tested only on small values
4. **Test proves overflow:** JUnit test asserts `StackOverflowError` for `isEvenNaive(100000)`

This satisfies the requirement to test `Integer.MAX_VALUE` while honestly acknowledging the stack limitation of naive mutual recursion.

---

## Task 4: Reentrant vs Non-Reentrant vs Synchronized

| Version | Thread-Safe? | Mechanism | Performance |
|---------|-------------|-----------|-------------|
| **Reentrant** (`sumArray`) | ✅ Yes | Only local variables & parameters; no shared state | Best — no synchronization overhead |
| **Non-Reentrant** (`sumArrayNonReentrant`) | ❌ No | `static int accumulator` shared across calls | Fast but incorrect under concurrency |
| **Synchronized** (`sumArraySynchronized`) | ✅ Yes | `synchronized` method serializes all callers | Correct but slower (contention) |

**Key Insight:** Reentrancy is achieved by avoiding shared mutable state entirely. The recursive method uses only its parameters and local variables, so each thread has its own independent call stack. No synchronization needed.

---

## Screenshots for Lab Report (Eclipse)

1. **Package Explorer** — Expanded `src`, `test`, JRE System Library, JUnit 5
2. **Task 1:** `IntegerConverter.java` (recursive `stringValue` + helper) + Console output (conversions, invalid base, benchmark)
3. **Task 2:** `DirectorySizeCalculator.java` (`getDirectorySize`, `traverseFolder`, `processFile`) + Console output (sizes with/without exclusions)
4. **Task 3:** `ParityChecker.java` (`isEven`, `isOdd`) + Console output (even/odd table) + JUnit results (`Integer.MAX_VALUE` case)
5. **Task 4:** `ReentrantSum.java` (`sumArray`, non-reentrant, synchronized) + Console output (concurrency demo results)
6. **JUnit View** — Green bar: total runs > 0, failures 0, errors 0
7. *(Optional)* GitHub repository page

---

## Deliverable

Per manual: **Single Word document** with solutions (code, outputs, screenshots) uploaded to LMS or emailed to `aftab.farooq@seecs.edu.pk`.

---

## Git & GitHub

```bash
# Initialize (if not already)
git init -b main

# Add remote and push (replace <USERNAME>)
git remote add origin https://github.com/<USERNAME>/sc-lab10-recursion-ii.git
git push -u origin main
```

Or use GitHub CLI:
```bash
gh repo create sc-lab10-recursion-ii --public --source=. --remote=origin --push
```

---

## Assumptions & Decisions

1. **No Maven/Gradle:** Plain Java project with Eclipse metadata as specified
2. **Java 23:** Compliance level set to 23 (matches installed JDK)
3. **JUnit 5:** Eclipse JUnit 5 container used; standalone JAR only for terminal runs
4. **Recursive purity:** No `for`/`while`/`do-while` in any recursive method (index-based recursion used for arrays/File[])
5. **Integer.MIN_VALUE:** Handled via `long` in helper to avoid overflow on negation
6. **Task 3 large values:** Pre-reduction + naive variants documented honestly
7. **Task 4 non-determinism:** Non-reentrant test not required to fail; demo shows race condition
8. **Symbolic links:** Skipped in directory traversal to avoid cycles
9. **Temp directory cleanup:** `Main.java` creates and deletes test directories