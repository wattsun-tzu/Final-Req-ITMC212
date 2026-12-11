# University Enrollment & Billing System — OOP Refactoring

Refactored multi-file Object-Oriented Java implementation of the legacy monolithic `UniversityLegacySystem.java`, accompanied by the DCS LaTeX Technical Manuscript.

## Project Structure

```text
university-enrollment-oop/
├── legacy/
│   └── UniversityLegacySystem.java          # Original monolithic legacy codebase (reference)
├── src/
│   └── edu/university/enrollment/
│       ├── Main.java                        # Entry point (Dependency Injection)
│       ├── interfaces/                      # Segregated capability interfaces (ISP)
│       │   ├── Billable.java
│       │   ├── Clearable.java
│       │   ├── Compensated.java
│       │   ├── Enrollable.java
│       │   └── GrantEligible.java
│       ├── model/                           # Abstract base classes, concrete entities, value objects
│       │   ├── AcademicStudent.java
│       │   ├── Course.java
│       │   ├── ExternalAuditor.java
│       │   ├── GraduateStudent.java
│       │   ├── InternationalExchangeStudent.java
│       │   ├── RegularUndergrad.java
│       │   ├── TeachingAssistant.java
│       │   ├── UniversityPerson.java
│       │   └── VisaStatus.java
│       ├── strategy/                        # Composable billing & grant strategies (OCP)
│       │   ├── AuditPerCourseBillingStrategy.java
│       │   ├── BillingStrategy.java
│       │   ├── FlatExchangeBillingStrategy.java
│       │   ├── FlatGrantPolicy.java
│       │   ├── GrantPolicy.java
│       │   ├── PercentageDiscountPolicy.java
│       │   ├── PerUnitBillingStrategy.java
│       │   └── SurchargeDiscountPolicy.java
│       ├── service/                         # Domain registry & lookup service (SRP)
│       │   └── UniversityRegistryService.java
│       ├── controller/                      # Console menu controller (polymorphic dispatch)
│       │   └── ConsoleMenuController.java
│       └── util/                            # Validated console input wrapper
│           └── ConsoleInputHelper.java
└── manuscript/                              # Modified DCS LaTeX Manuscript (Overleaf-ready)
```

## Build & Run (Standard JDK 17+)

### Windows (PowerShell)
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp out edu.university.enrollment.Main
```

### macOS / Linux (Bash)
```bash
javac -d out $(find src -name "*.java")
java -cp out edu.university.enrollment.Main
```

## Key Architectural Improvements
1. **Interface Segregation (ISP):** Replaced the bloated `UniversityEntityOperations` interface with five cohesive capability interfaces (`Enrollable`, `Billable`, `Clearable`, `GrantEligible`, `Compensated`).
2. **Clean Inheritance Topology (LSP):** Introduced `UniversityPerson` -> `AcademicStudent` so credit-bearing students inherit unit-cap logic while `ExternalAuditor` extends `UniversityPerson` directly without inheriting inapplicable credit-unit rules.
3. **Strategy Pattern (OCP):** Externalized fee formulas into `BillingStrategy` and financial aid calculations into `GrantPolicy`, resolving the legacy parameter-meaning conflict between percentage discounts and flat grants.
4. **Strict Encapsulation & Immutability:** Locked down all entity fields as `private`, introduced an immutable `Course` value object and `VisaStatus` enum, and dynamically computed `totalUnits` to permanently eliminate the legacy `totalUnits -= 3` drop bug.
5. **Crash-Proof Polymorphic Controller:** Eliminated unsafe downcasting (`ClassCastException`) in Option 8 and unhandled `NumberFormatException` crashes via `ConsoleInputHelper` and runtime `instanceof` capability guards.
