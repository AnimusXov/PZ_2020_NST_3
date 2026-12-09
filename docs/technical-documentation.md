# Technical Documentation

**Task management system for a manufacturing company (parts production)**

Institute of Computer Science, College of Natural Sciences, University of Rzeszów
Course: *Team Programming* (Programowanie zespołowe), Rzeszów 2020
Project team: **L1GR1**, supervisor: mgr inż. Adam Szczur

> This is an English translation of the final Polish technical documentation
> ([`original-pl/Dokumentacja-Techniczna.pdf`](original-pl/Dokumentacja-Techniczna.pdf), June 2020).
> An earlier draft from May 2020 is kept as
> [`original-pl/Dokumentacja-Techniczna-wersja-wstepna.pdf`](original-pl/Dokumentacja-Techniczna-wersja-wstepna.pdf);
> it describes the same project, still calls the client "a software company" and has a less detailed
> report list and ERD, so only the final version is translated.
>
> Sections 1–5 follow the original document. Section 6 and the notes marked
> *"Added"* were written later from the source code to fill gaps (setup, configuration,
> database schema, access levels, security changes).

---

## 1. Project team

Team name: **L1GR1**

| Name               | Role                               | Responsibilities                                                                 |
|--------------------|------------------------------------|----------------------------------------------------------------------------------|
| Dawid Żurek        | Project Manager / System Architect | Organising and "holding together" the whole project; choosing technologies and tools |
| Dawid Łysik        | Tester                             | UAT (user acceptance tests)                                                      |
| Arkadiusz Kornafel | User documentation author          | Writing the manuals and the technical documentation                             |
| Krzysztof Witowski | Tester                             | Unit tests                                                                       |
| Mariusz Olszyk     | Developer                          | Backend                                                                          |
| Piotr Bobusia      | UI/UX Designer                     | Frontend design                                                                  |

## 2. Project specification

### 2.1. Description of the system

#### 2.1.1. Goal

The system is used to manage and monitor the production process. It holds information about the
product being made and its status, which can be exported to a PDF report.

#### 2.1.2. Scope

Products (parts) are entered into the system by the coordinator, who decides which stages the part has
to go through, its name, due date, quantity and which order it belongs to (several parts can belong to
one order).

After a part has been entered – for example with the cutting shop, the locksmith shop and the paint
shop selected – it first appears in the cutting shop. A user of that department can pick it up (status
changes to *WORK IN PROGRESS / CURRENT*) and later finish it (status *FINISHED*), which means the part
can move on to the next department (the locksmith shop).

The PDF module creates a report listing all parts of an order together with their production state,
quantity and due date.

> *Added:* the implemented application is simpler than this specification. A task has a name, an index
> (part/order number), quantity, number of finished pieces, status, priority and **one** current
> department. The "Done" button (*Zakończono*) moves the task to the next department (ordered by
> department id). Due dates and multi-stage routes were not implemented.

### 2.2. Requirements

- The system should consist of several modules:
  - user administration module (roles),
  - reports module,
  - configuration module.
- The system should be able to generate PDF reports.
- The system should work with a database.

### 2.3. Panels / tabs providing the functionality

- **Administrator panel** – the main tool of system administrators; allows every action needed to
  manage the system, e.g. adding, editing and deleting users, creating and modifying groups, managing
  other administrators.
- **Manager panel (production coordinator)** – used to enter parts into the system.
- **Department panels** – they differ only in access to some of the information.
- **Reports tab** – generates PDF reports.

### 2.4. Documents produced by the system and access to them

#### 2.4.1. PDF reports

All users can generate reports, but users with the lowest access level do not have access to all
filtering options.

##### 2.4.1.1. Report types

The original document shows a screenshot of a sample PDF page for each of these report types:

- list of all employees,
- list of employees with their departments,
- list of tasks,
- list of tasks filtered by status and priority (9 possible combinations),
- list of warehouses (stock of materials),
- combinations on one document, e.g. employees together with the task list, or warehouses together
  with employees.

Every report starts with the title *"Raport Zestawień"* (summary report), followed by green-headed tables
(name, index, quantity, finished, status, priority, department for tasks; first name, surname and
optionally department for employees; name, metals, wood, composites, marble and stone for warehouses).

#### 2.4.2. Users and their permissions

- **Administrator** – all permissions.
- **Manager (production coordinator)** – may enter and edit information in the system.
- **User (a production department)** – may view information in the system.

> *Added – how this is implemented.* The `user.access_level` column holds the role:
>
> | Level | Role          | What the application allows                                                                                   |
> |-------|---------------|----------------------------------------------------------------------------------------------------------------|
> | 3     | Administrator | Everything, including the *Manage users* window                                                              |
> | 2     | Manager       | Everything except *Manage users*: manager panel (employees, departments), materials, tasks, reports          |
> | 1     | Worker        | Only *Tasks*; sees only the tasks of their own department, cannot add/delete tasks or open the report menu   |
>
> Unknown values are treated like level 1 (most restricted).

### 2.5. Stakeholders

- Internal stakeholders:
  - employees (technology department, cutting shop, locksmith shop, press brakes, welding shop,
    varnishing shop, paint shop),
  - production coordinator.
- External stakeholders: none.

## 3. UML diagrams

The diagrams are images in the original PDF; they are described here in words.

### 3.1. Use case diagram

Two actors:

- **System coordinator** – *browses parts* and *enters a product into the system*. Entering a product
  includes *adding the stages and details of the part* (name, due date, quantity, order).
- **Department worker** (technology department, cutting shop, locksmith shop, press brakes, welding
  shop, varnishing shop, assembly) – *browses parts*, which includes *changing the status of a part* and
  *generating a report*.

### 3.2. Activity diagram

Two swimlanes: *Production coordinator* and *Department worker*.

1. The coordinator enters a product into the system and specifies the production details of the part:
   name → due date → quantity → order → creates the part order → selects the departments.
2. The part is stored (data store *Part*).
3. The worker of the first department picks up the part and changes its status to
   *WORK IN PROGRESS / CURRENT*.
4. Decision *"Finished?"* – if finished, the part is handed over to the next department, where the
   loop repeats; when there are no tasks left for further departments the status is updated in the data
   store and the flow ends.

### 3.3. Sequence diagram

Lifelines: customer, order system, technology department, warehouse, cutting shop, locksmith shop, press
brakes, welding shop, varnishing shop, assembly.

1. The customer places an order in the order system, which forwards it to the technology department for
   analysis (alternative: the order is rejected).
2. The technology department asks the warehouse to verify material availability (alternative: rejected;
   otherwise confirmed).
3. The order is passed to production and moves through cutting → locksmith → press brakes → welding →
   varnishing → assembly ("passed to the next department" at each step).
4. Assembly passes the finished product to the warehouse, which releases it to the customer.

## 4. Database

### 4.1. ERD

The original ERD (generated in IntelliJ) shows the entities `DepartmentsEntity`, `TaskEntity`,
`EmployeeEntity`, `UserEntity`, `SupplyEntity` and `SuppliersEntity` with these relationships:

- One-to-Many **Departments → Task**
- One-to-Many **Departments → Employee**
- One-to-One **User → Employee**

`SupplyEntity` (warehouses) and `SuppliersEntity` are not related to the other tables.

> *Added – schema* (see [`Skrypty/tables.sql`](../Skrypty/tables.sql)):
>
> | Table         | Columns                                                                                                   | Notes |
> |---------------|-----------------------------------------------------------------------------------------------------------|-------|
> | `departments` | `dep_id` serial PK, `name` text                                                                          | |
> | `"user"`      | `id` int PK, `username` text, `password` text, `access_level` int                                        | `password` holds a PBKDF2 hash; ids from `hibernate_sequence` |
> | `employee`    | `id` serial PK, `name` text, `surname` text, `user_id` int FK → `"user".id`, `dep_id` int FK → `departments` | one employee per user |
> | `task`        | `task_id` int PK, `name`, `index`, `status`, `piority` text, `quantity`, `done` smallint, `dep_id` int FK → `departments` | `piority` is a typo kept for compatibility; ids from `hibernate_sequence` |
> | `supply`      | `supply_id` int PK, `name` text, `metallic_materials`, `wooden_materials`, `composites`, `marble`, `stone_materials` int | warehouses; ids from `hibernate_sequence` |
> | `suppliers`   | `supplier_id` int PK, `company_name` text                                                                 | not used by the UI |
>
> Values used by the UI: status `Oczekujący` (waiting), `W Realizacji` (in progress), `Zakończony`
> (finished); priority `Niski` (low), `Średni` (medium), `Wysoki` (high).

### 4.2. Creating the database structure

To create the database, download PostgreSQL for your operating system from
<https://www.postgresql.org/download/> and follow the installer (master password etc.).

Next you need a database management tool, pgAdmin 4: <https://www.pgadmin.org/download/>.
After installing PostgreSQL and pgAdmin, start pgAdmin and:

1. From the context menu choose **Create → Server…**.
2. In the **Name** field enter a name for the database server.
3. On the **Connection** tab enter `localhost` or `127.0.0.1` as *Host name/address* (for a local
   server) and in **Password** the password given during the PostgreSQL installation (also change
   *Username* if it was changed during installation).
4. Click **Save**.
5. To create the database choose **Create → Database…** from the context menu of *Databases*, enter the
   database name and click **Save**.

The script that creates the tables is called `tables.sql` and is located in the repository at
`Skrypty/tables.sql`:

1. Download the whole repository.
2. The `Skrypty` folder contains `tables.sql`, used to create the tables.
3. Start pgAdmin.
4. Create a new server.
5. *(step missing in the original)*
6. Choose **Restore** from the context menu of the server created before.
7. Load the file `backup.backup`.
8. In *Restore options* tick **Only schema**.
9. Loading the script is finished.

> *Added – current procedure.* The `pg_dump` backup mentioned above is no longer part of the
> repository. `Skrypty/tables.sql` and `Skrypty/insert_data.sql` were regenerated from the last
> backup so that they match the entities, and the demo passwords are now stored as hashes.
> The database must be called `Firma` (unless `DB_URL` says otherwise):
>
> ```bash
> createdb -U postgres Firma
> psql -U postgres -d Firma -f Skrypty/tables.sql
> psql -U postgres -d Firma -f Skrypty/insert_data.sql
> ```
>
> In pgAdmin the same can be done with **Query Tool** on the `Firma` database (open the file, run it).

### 4.3. Technologies

- Java 14 (*added:* now Java 17)
  - Hibernate (*added:* 5.6)
  - iText (*added:* 8)
  - JMetro (frontend CSS theme)
- PostgreSQL database
- Maven
- JavaFX (*added:* now 21)

## 5. User interface

If the client changes their mind, adding more modules will not be a problem.

The screenshots of the original document are described below (dark JMetro theme).

- **Login window** – user name and password fields and a *Zaloguj* (log in) button.
  The original notes a known bug: the text field changes the font colour to black (they were working on
  a fix).
- **Main menu** – four buttons: *Panel Kierownika* (manager panel), *Materiały* (materials),
  *Zarządzaj Użytkownikami* (manage users) and *Zadania* (tasks).
  - The *Materials* window shows warehouses and the amount of each raw material in them.
  - The *Manage users* window contains tools for adding, deleting and editing user information.
  - The *Tasks* window shows current information and tools for adding, deleting and editing tasks,
    and the PDF report generator.
- **Manage users window** – a table of users (user name, access level, password), buttons *Dodaj*
  (add), *Usuń* (delete), *Zatwierdź zmiany* (confirm changes) and *Więcej informacji* (more
  information), input fields for a new user (user name, password, access level, first name, surname,
  department) and a small table with the employee's first name and surname.
  *Add* adds a new user to the system; *Delete* removes the selected user.
  (*Added:* the password column now always shows `********`; typing a new value into it sets a new,
  hashed password.)
- **Manager panel window** – a table of employees (first name, surname, department) that can be edited
  in place, *Potwierdź zmiany* (confirm changes), and a field plus *Dodaj* button to create a new
  department. *Confirm changes* saves the edits. *More information* (in the users window) shows the
  details of the selected user's employee record.
- **Tasks window** – a table view with all information about each task; a combo box with extra tools
  (*Generuj Raport* – generate report).
- **Materials window** – a table of warehouses (name, metal, wood, composites, marble, stone), buttons
  *Dodaj*, *Usuń*, *Zatwierdź zmiany* and input fields for a new warehouse.
- **Report generation window** – check boxes *Pracownicy* (employees, with an optional *Departament*
  column), *Zadania* (tasks, with priority, status and department selectors and *Po priorytecie / Po
  statusie / Po dziale* check boxes that enable each filter), *Magazyny* (warehouses) and the
  *Generuj Raport* button.

---

## 6. Developer notes (added)

### 6.1. Project layout

```
PROJEKT/fx-maven/
├── pom.xml
└── src/
    ├── main/
    │   ├── build_app.bat              native Windows installer (jlink + jpackage), profile build-windows
    │   ├── java/org/
    │   │   ├── main/                  JavaFX application and controllers (one per FXML window)
    │   │   ├── entities/              JPA entities
    │   │   ├── dao/, service/         generic DAO / service on top of Hibernate
    │   │   ├── hibernateutil/         SessionFactory and DB configuration (DbConfig)
    │   │   ├── reportgenerator/       iText PDF reports
    │   │   └── utils/                 ServiceUtils, PasswordHasher, UserSession
    │   └── resources/
    │       ├── hibernate.cfg.xml      Hibernate settings and mapped classes
    │       ├── arial.ttf              font with Polish characters used in reports
    │       └── org/main/*.fxml        window layouts
    └── test/java/                     JUnit 5 + Mockito tests (no database or display needed)
Skrypty/
├── tables.sql                         schema
└── insert_data.sql                    demo data
```

Entry points: `org.main.Main` (JavaFX `Application`) and `org.main.AppLauncher` (plain `main`, used for
the jar/installer so JavaFX can be on the class path).

### 6.2. Configuration

Database connection settings are read at start-up by `org.hibernateutil.DbConfig`
(system property first, then environment variable, then default):

| System property | Environment variable | Default                                  |
|-----------------|----------------------|------------------------------------------|
| `db.url`        | `DB_URL`             | `jdbc:postgresql://localhost:5432/Firma` |
| `db.username`   | `DB_USERNAME`        | `postgres`                               |
| `db.password`   | `DB_PASSWORD`        | *(empty)*                                |

Report output: `report.path` / `REPORT_PATH`, default `C:/temp/Raport.pdf` on Windows (the original
location) and `~/Raport.pdf` elsewhere. Missing directories are created.

Hibernate settings in `hibernate.cfg.xml`:

- `hibernate.dialect = PostgreSQL10Dialect` (was `PostgreSQL82Dialect`; Hibernate 5.6 has no generic
  `PostgreSQLDialect`, that name only exists in Hibernate 6).
- `hibernate.hbm2ddl.auto = update` – Hibernate adds missing tables/columns at start-up but never drops
  anything. Convenient for a student project; for real data a migration tool would be better.
- `hibernate.globally_quoted_identifiers = true` – all identifiers are quoted, which is required because
  of the table name `user` and the column name `index` (both reserved words).
- `hibernate.current_session_context_class = ThreadLocalSessionContext` – the DAO uses
  `getCurrentSession()`; the session is closed automatically on commit/rollback.

### 6.3. Data access

`GenericDAOImpl<T>` runs every operation in its own transaction and rolls back on any exception.
HQL is executed with `list(hql, params)` (select) or `executeUpdate(hql, params)` (update/delete).
`GenericServiceImpl<T>` adds `getAll()` and `deleteAll()`. Controllers that need several operations in
one transaction (adding a user or a task) open their own session with try-with-resources.

### 6.4. Authentication and passwords

- Passwords are hashed with PBKDF2-HMAC-SHA256 (600 000 iterations, 16-byte random salt) by
  `org.utils.PasswordHasher`; the stored format is
  `pbkdf2_sha256$<iterations>$<base64 salt>$<base64 hash>`.
- `LoginController` loads the user by name and verifies the password in Java (the password is never
  part of a SQL query).
- For databases created with the old scripts, plain-text passwords are still accepted once and are
  replaced by a hash on the first successful login.
- New users and password changes in the *Manage users* window are hashed before saving.
- The logged-in user's name, access level and department are kept in `org.utils.UserSession`.

### 6.5. Building, running and testing

Requirements: JDK 17+, Maven 3.8+, PostgreSQL 12+ (only for running the application).

```bash
cd PROJEKT/fx-maven
mvn verify            # compile + unit tests (no DB or display needed)
mvn javafx:run        # start the application
mvn package           # target/fx-maven-1.0-SNAPSHOT.jar + target/libs/
java -jar target/fx-maven-1.0-SNAPSHOT.jar
mvn -P build-windows install   # Windows installer (needs jpackage and WiX)
```

Tests: `src/test/java`. `MainControllerTest` is disabled because it creates JavaFX controls, which need
a running JavaFX toolkit (a display). Everything else uses plain objects or Mockito mocks.

### 6.6. Known limitations

- Workers (level 1) cannot open the report window at all (the *Generuj Raport* combo box is disabled
  for them), while the specification says every user can generate reports with fewer filter options.
- `hbm2ddl.auto=update` can silently change the schema of an existing database.
- The report logo (`large_taskster1.png`) is not in the repository; reports are generated without it
  unless the file is added to `src/main/resources`.
- The `suppliers` table has no window in the UI (`suppliers.fxml` / `user_list.fxml` are empty
  placeholders).
