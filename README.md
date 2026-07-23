# Banking Java Labs — HSBC Engineering Programme

Master Java through real-world banking scenarios: inheritance, interfaces, collections, lambdas, and modern Java.

## Prerequisites

- **Java 21+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)

## Quick Start

```bash
git clone <repo-url>
cd java-banking-labs
mvn compile
```

## How to Work Through Labs

Each lab has a main class and a test harness. There are **two ways to run**:

### Option 1: Maven (recommended)

```bash
# Run a specific lab
mvn exec:java -Dexec.mainClass="com.banking.labs.inheritance.Lab01_AccountHierarchy"

# Run the test harness for a lab
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab01_AccountHierarchy_Test"
```

### Option 2: Raw JDK

```bash
# Compile
javac -d out src/main/java/com/banking/labs/**/*.java src/test/java/com/banking/tests/*.java

# Run
java -cp out com.banking.labs.inheritance.Lab01_AccountHierarchy
java -cp out com.banking.tests.Lab01_AccountHierarchy_Test
```

## Labs

| Lab | Title | Topic |
|-----|-------|-------|
| 01 | Account Hierarchy | Inheritance |
| 02 | Interest Day | Polymorphism |
| 03 | Financial Contracts | Interfaces |
| 04 | Programming to Interfaces | Default Methods |
| 05 | Ledger & Lookup | ArrayList + HashMap |
| 06 | Audit & Fraud Detection | Sorting + HashSet |
| 07 | Pluggable Fee Engine | Lambdas |
| 08 | Transaction Analysis | Predicate, Function, Consumer |
| 09 | Concurrent Banking | Threads + Synchronization |
| 10 | Modern Java Refactor | Records, Switch, Text Blocks |

## Project Structure

```
java-banking-labs/
├── src/main/java/com/banking/labs/   # Lab source code (fill in the TODOs)
├── src/test/java/com/banking/tests/   # Test harnesses (read-only)
├── content/                           # Tutorial markdown
├── java/lab01-10/                     # Per-lab skeleton files (for website)
├── css/                               # Website styles
├── js/                                # Website app
└── index.html                         # Interactive tutorial website
```

## Running the Website Locally

```bash
python3 -m http.server 8000
# Open http://localhost:8000
```
