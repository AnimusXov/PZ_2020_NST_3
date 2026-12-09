# PZ_2020_NST_3 – Taskster

A desktop application for managing tasks in a company that manufactures parts (metal components).
It was written in 2020 by a six-person student team (L1GR1) as the assignment for the *Team
Programming* course at the University of Rzeszów. The user interface is in Polish.

Production tasks are assigned to departments (cutting shop, locksmith shop, welding shop, ...). Workers see
the tasks of their own department and mark them as done, which moves the task on to the next department.
Managers keep track of employees, departments and warehouse stock. Administrators also manage user
accounts. The data can be exported to PDF reports.

## Features

- Login with three access levels (administrator, manager, worker)
- User management: add, edit and delete users together with their employee record and department
- Task management: add, edit (inline in the table), delete, change status/priority, move a task to the
  next department
- Manager panel: edit employees, change their department, create departments
- Warehouse stock (materials) per warehouse
- PDF reports: tasks (filtered by priority, status, department), employees (optionally with departments),
  warehouses – in any combination

## Tech stack

- Java 17
- JavaFX 21 with the [JMetro](https://pixelduke.com/java-javafx-theme-jmetro/) dark theme
- Hibernate ORM 5.6 (JPA annotations)
- PostgreSQL (JDBC driver 42.7)
- iText 8 (PDF reports)
- Maven, JUnit 5, Mockito

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer
- PostgreSQL 12 or newer

## Database setup

Create a database called `Firma`, then load the schema and the demo data:

```bash
createdb -U postgres Firma
psql -U postgres -d Firma -f Skrypty/tables.sql
psql -U postgres -d Firma -f Skrypty/insert_data.sql
```

(With pgAdmin: create the `Firma` database, open the *Query Tool* and run the two scripts in this order.)

Hibernate runs with `hbm2ddl.auto=update`, so it also creates missing tables on first start, but the
demo data only comes from `insert_data.sql`.

## Configuration

The database connection is configured with environment variables (or the equivalent JVM system
properties). Nothing secret is stored in the repository.

| Environment variable | System property | Default                                  |
|----------------------|-----------------|------------------------------------------|
| `DB_URL`             | `db.url`        | `jdbc:postgresql://localhost:5432/Firma` |
| `DB_USERNAME`        | `db.username`   | `postgres`                               |
| `DB_PASSWORD`        | `db.password`   | *(empty)*                                |
| `REPORT_PATH`        | `report.path`   | `C:/temp/Raport.pdf` on Windows, `~/Raport.pdf` elsewhere |

Example (bash):

```bash
export DB_PASSWORD='your-postgres-password'
```

PowerShell:

```powershell
$env:DB_PASSWORD = 'your-postgres-password'
```

## Build and run

```bash
cd PROJEKT/fx-maven
mvn verify          # compile and run the unit tests (no database or display needed)
mvn javafx:run      # start the application
```

Or build a runnable jar (dependencies are copied to `target/libs`):

```bash
mvn package
java -jar target/fx-maven-1.0-SNAPSHOT.jar
```

A native Windows installer can be built with `mvn -P build-windows install` (needs a JDK with
`jpackage` and the WiX toolset).

## Demo accounts

`Skrypty/insert_data.sql` creates these accounts. **They are demo credentials for local testing only** –
change the passwords (in *Zarządzaj Użytkownikami*) or don't load the demo data if the database is used
for anything else. Passwords are stored as PBKDF2 hashes.

| Login      | Password     | Access level      | Employee / department              |
|------------|--------------|-------------------|------------------------------------|
| Admin      | 123456       | 3 – administrator | Jan Kowalski, Ślusarnia            |
| Kierownik  | haslo        | 2 – manager       | Janusz Nowak, Dział Technologii    |
| Kierownik2 | 1235433334   | 2 – manager       | Patrycja Ostrowska, HR             |
| Kierownik3 | 01223111     | 2 – manager       | Hubert Wiśniewski, Krajalnia       |
| Pracownik  | haslo2       | 1 – worker        | Paweł Kamiński, Ślusarnia          |
| Pracownik2 | 1234567      | 1 – worker        | Marcin Sienkiewicz, Prasy krawędziowe |
| Pracownik3 | 54321        | 1 – worker        | Miłosz Jankowski, Spawalnia        |
| Pracownik4 | 10294        | 1 – worker        | Mateusz Kaźmierczak, Lakiernia     |
| Pracownik5 | 0001123      | 1 – worker        | Jerzy Karpiński, Montaż            |

Access levels:

- **3 – administrator**: everything
- **2 – manager**: everything except user management
- **1 – worker**: only the task list of their own department (can edit and finish tasks, cannot add or
  delete them)

## Project structure

```
├── PROJEKT/fx-maven/            Maven project
│   ├── pom.xml
│   └── src/
│       ├── main/java/org/
│       │   ├── main/            JavaFX application and window controllers
│       │   ├── entities/        JPA entities (user, employee, department, task, supply, supplier)
│       │   ├── dao/, service/   generic Hibernate DAO and service
│       │   ├── hibernateutil/   SessionFactory and database configuration
│       │   ├── reportgenerator/ PDF reports (iText)
│       │   └── utils/           password hashing, logged-in user session, service helpers
│       ├── main/resources/      FXML views, hibernate.cfg.xml, report font
│       ├── main/build_app.bat   Windows installer script (jlink + jpackage)
│       └── test/java/           unit tests
├── Skrypty/                     SQL scripts (schema + demo data)
└── docs/                        documentation
```

## Documentation

- [Technical documentation](docs/technical-documentation.md) – specification, UML, database, architecture,
  configuration
- [User guide](docs/user-guide.md) – installation and how to use each window
- Original Polish documents: [docs/original-pl/](docs/original-pl/)

## Authors

Project team L1GR1: Dawid Żurek, Dawid Łysik, Arkadiusz Kornafel, Krzysztof Witowski, Mariusz Olszyk,
Piotr Bobusia.
