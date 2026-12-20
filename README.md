# SG-EMAE

[![SQA Pipeline](https://github.com/2045346721-boop/cs491-sg-emae-public/actions/workflows/sqa-pipeline.yml/badge.svg?branch=main)](https://github.com/2045346721-boop/cs491-sg-emae-public/actions/workflows/sqa-pipeline.yml)

**Team**: Xunjie (Jerry) Kou and Jay Chen

The Smart Grid Energy Management & Audit Engine is a Java application for the CS 491 Software Quality Assurance mini-project. It validates records, stores accepted records in ascending ID order, rejects duplicate IDs, and reports the accepted record count and aggregate value.

## Requirements

- JDK 21 for compilation and execution. Check with `java -version` and `javac -version`.
- Apache Maven 3.9.x for command-line builds. The project was verified with Maven 3.9.16. Check with `mvn --version` and confirm it reports Java 21. IntelliJ IDEA's bundled Maven can also run the lifecycle goals from the Maven tool window.
- Maven resolves JUnit Jupiter 5.11.4 and Surefire 3.5.4 from `pom.xml`.

## Project Structure

```text
SG-EMAE/
├── pom.xml
├── src/main/java/
│   ├── Main.java
│   ├── ds/CustomSortedList.java
│   ├── model/Record.java
│   └── service/ProcessingService.java
├── src/test/java/
│   ├── CustomSortedListUnitTest.java
│   ├── ProcessingIntegrationTest.java
│   └── SystemEndToEndTest.java
├── .github/workflows/sqa-pipeline.yml
├── System_Execution_Report.txt
└── Report_Materials/
```

## Compile and Run

From the project root, compile the application with Maven, then run its main class with Java.

```sh
mvn clean compile
java -Duser.language.format=en -Duser.country.format=US -cp target/classes Main
```

The locale options reproduce the decimal format in the instructor's sample. The demo shows three valid records in ascending order (101, 102, and 104) and an aggregate value of `$425.75`. It logs the rejected duplicate and invalid ID and writes `System_Execution_Report.txt` in the current working directory, replacing any file of that name. The tracked [sample report](System_Execution_Report.txt) is the expected output used by the CI system check.

## Run the Tests

```sh
mvn clean verify
# If the tests fail, render the coverage data collected during that run.
mvn jacoco:report
```

The suite has six unit, six integration, and six system tests. File-producing system tests run in JUnit temporary directories. The baseline run executed **18 tests**, with **17 passed**, **1 failed**, **0 errors**, and **0 skipped**. Maven returned exit code 1 because UT-03 failed. Surefire writes XML and text reports to `target/surefire-reports/`. Open `target/site/jacoco/index.html` to review coverage. JaCoCo instruments the Surefire JVM. The child JVMs used by the end-to-end tests execute separately. See the [test matrix](Report_Materials/Test_Matrix.md) and the [GitHub Actions runs](https://github.com/2045346721-boop/cs491-sg-emae-public/actions) for current execution evidence.

## Known Defect

UT-03 confirms that `Record` rejects null, empty, and ordinary space/tab-only names. Its additional Unicode robustness assertion expects a name consisting only of EM SPACE (U+2003) to throw `IllegalArgumentException`. The constructor accepts that input because `String.trim()` leaves U+2003 in place. The original assertion remains in the suite, so the baseline workflow reports a failure.

## Continuous Integration

The [SQA Pipeline](.github/workflows/sqa-pipeline.yml) runs on every push and on pull requests targeting `main`. It also supports manual runs. It checks out the project, sets up Temurin JDK 21 and Maven dependency caching, compiles the application, and executes all JUnit tests. When a test fails, the job stays failed while the reporting steps generate coverage from the available execution data, run the sample system check, and upload the available outputs.

On GitHub, open **Actions**, select **SQA Pipeline**, and open the run. In **Artifacts**, download the reports you need.

| Artifact | Contents |
| --- | --- |
| `junit-reports` | Surefire XML and text results, plus the Maven execution log |
| `jacoco-coverage` | HTML, XML, and CSV coverage reports. Extract the archive and open `index.html`. |
| `system-execution-report` | The fresh `System_Execution_Report.txt` from the CI system check |

## Failure Detection Demo

The [public baseline run](https://github.com/2045346721-boop/cs491-sg-emae-public/actions/runs/50672035714) recorded the known UT-03 failure. On `ci-failure-demo`, the [demonstration run](https://github.com/2045346721-boop/cs491-sg-emae-public/actions/runs/50672099738) flagged UT-01 when its expected value was changed from `12.5` to `99.0`. The [restoration run](https://github.com/2045346721-boop/cs491-sg-emae-public/actions/runs/50672328141) reran the original assertion. The temporary change stayed on the demo branch.
