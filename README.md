# Student Placement Eligibility Tracker (Java + JDBC + MySQL)

## Requirements
- JDK 17 or newer
- VS Code with Microsoft's Extension Pack for Java
- Maven (VS Code can import the Maven project)
- MySQL Server

## 1. Create the database
Open MySQL Workbench and run `database/schema.sql`.

## 2. Set your MySQL password
Open `src/main/java/PlacementManager.java` and replace:

```java
String password = "YOUR_MYSQL_PASSWORD";
```

with your MySQL password. The default username in this example is `root`.
If your MySQL username is different, change `user` too.

## 3. Open in VS Code
Open the folder containing this README (the project root) in VS Code.
When prompted, import/open it as a Maven project and allow Java dependencies to download.
The MySQL JDBC driver is declared in `pom.xml`; you do not need to manually add a JAR.

## 4. Run
Open `src/main/java/Main.java` and click **Run** above the `main` method.
Alternatively, from the project root run:

```bash
mvn compile
mvn exec:java -Dexec.mainClass=Main
```

If the `exec:java` command is unavailable, use the VS Code **Run** action.

## Features
1. Add student
2. View all students
3. Add company
4. Check a student's eligibility
5. Display eligible students
6. Rank students by CGPA
7. Export a company placement report to a text file
8. Exit

## Notes
- Student and company records are stored in MySQL.
- Ranking is displayed in descending CGPA order without changing database records.
- Roll numbers and company names are primary keys, so duplicates are rejected by MySQL.
