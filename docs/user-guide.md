# User Guide

**Task management system for a manufacturing company (parts production)**

Institute of Computer Science, College of Natural Sciences, University of Rzeszów
Course: *Team Programming*, Rzeszów 2020 – project team **L1GR1**, supervisor: mgr inż. Adam Szczur

> English translation of [`original-pl/Instrukcja-Uzytkownika.pdf`](original-pl/Instrukcja-Uzytkownika.pdf).
> Screenshots from the original are described in words. The application itself is in Polish, so button
> and window names are given in Polish with an English translation in brackets.
> Notes marked *"Added"* were written later and reflect the current state of the repository.

## Contents

1. [About the program](#1-about-the-program)
2. [Installation](#2-installation)
3. [The program's windows](#3-the-programs-windows)
4. [Using the program](#4-using-the-program)

---

## 1. About the program

The program is used to manage users and tasks in a company.

Main features:

- adding and deleting users (with information such as the department the person works in),
- assigning access levels to users,
- adding, deleting and modifying tasks for the individual departments,
- generating PDF reports with filters chosen by the user.

## 2. Installation

### 2.1. Hardware and software requirements

Hardware:

- 1.8 GHz dual-core processor
- 2 GB RAM
- 500 MB of free disk space

Software:

- Java 14.0.1 (*added:* the current version needs **Java 17** or newer)
- JavaFX 14.0.1 (*added:* now JavaFX 21, downloaded automatically by Maven)
- PostgreSQL 12
- a PostgreSQL management tool (e.g. pgAdmin)

### 2.2. Preparing the database

The original installer of the application shipped the PostgreSQL installer as well; the steps below
follow the PostgreSQL installer for Windows.

1. **Run the installer** and confirm with *Next*.
2. **Choose the installation folder.** If you do not want to change the suggested location, confirm
   with *Next*.
3. **Choose additional components.** By default only *PostgreSQL Database Server* is installed. To also
   install *pgDevOps* and *pgAdmin*, tick their check boxes. Confirm with *Next*.
4. **Set the superuser password.** In the *Password* field the original guide uses `iostream123`, then
   click *Next*.
   *(Added: use your own password and pass it to the application with the `DB_PASSWORD` environment
   variable – see the [README](../README.md#configuration).)*
5. **Set the administrator name and password**, confirm with *Next*.
6. **Summary window** – shows all selected options. Confirm with *Next*.
7. The installation starts.
8. Updates are checked automatically.
9. Additional components are installed automatically (if selected earlier).
10. A message informs that the PostgreSQL installation is finished.
11. **Open pgAdmin** and log in with the master password given during the PostgreSQL installation.
12. **Create a new server:** right-click *Servers* and choose *Create → Server…*.
13. **Configure the server:** in *Name* enter a name for the server, then go to the *Connection* tab.
    In *Host name/address* enter `127.0.0.1` and in *Password* the superuser password.
14. **Create the database:** right-click *Databases* and choose *Create → Database…*. In the *Database*
    field enter **`Firma`** and click *Save*.
15. **Load the backup:** right-click the new database and choose *Restore*. In *Filename* give the path to
    the file *Baza* delivered with the installer, open *Restore Options*, tick the required check boxes
    and click *Restore*. Done – pgAdmin can be closed.

> *Added – current procedure.* The backup file is no longer distributed. Instead, open the
> *Query Tool* on the `Firma` database and run, in this order,
> [`Skrypty/tables.sql`](../Skrypty/tables.sql) and [`Skrypty/insert_data.sql`](../Skrypty/insert_data.sql)
> (or use `psql`, see the README).

### 2.3. Installing the program

The original guide describes a Windows installer:

1. Run the installer.
2. Choose the installation language.
3. Tick *Create a desktop shortcut* (**important**) and click *Next* (*Dalej*).
4. In the next window click *Install* (*Instaluj*).
5. Wait until the installation is finished.
6. If the database software has not been installed yet, tick both check boxes and click *Finish*
   (*Zakończ*).

> *Added:* the installer is not part of the repository. Build and run the application from source
> (`mvn javafx:run` in `PROJEKT/fx-maven`), or build an installer with `mvn -P build-windows install`
> – see the README.

### 2.4. First start

Use the desktop shortcut **Taskster.bat**.

When logging in for the first time use the default administrator account (added by the database script):

- Login: **Admin**
- Password: **123456**

> *Added:* these are demo credentials. Change the password in the *Manage users* window. The other demo
> accounts are listed in the README.

## 3. The program's windows

All windows use a dark theme.

### Login window

1. Text field for the user name.
2. Text field for the password.
3. *Zaloguj* (log in) button.

After a wrong login the message *"Nie poprawne Hasło lub Login"* (wrong password or login) is shown.

### Main menu

1. *Panel Kierownika* (manager panel) – tools for managers to edit information about employees.
2. *Materiały* (materials) – information about the stock in the warehouses.
3. *Zarządzaj Użytkownikami* (manage users) – tools for managing users.
4. *Zadania* (tasks) – information about tasks and tools for modifying them.

Buttons that the logged-in user is not allowed to use are greyed out (see
[access levels](#access-levels)).

### Warehouse stock window (*Materiały*)

1. Table with the stock of each warehouse (name, metal, wood, composites, marble, stone).
2. Buttons for managing warehouses: *Dodaj* (add), *Usuń* (delete), *Zatwierdź Zmiany* (confirm changes).
3. Text fields needed when adding a new warehouse.

### User management window (*Zarządzaj Użytkownikami*)

1. Table with users (user name, access level, password).
2. Text fields needed when adding a new user (user name, password, access level, first name, surname)
   and a drop-down list with the department.
3. Additional information about the user (first name and surname of the employee).
4. Management buttons: *Dodaj*, *Usuń*, *Zatwierdź Zmiany*, *Więcej Informacji* (more information).

> *Added:* passwords are no longer displayed – the column shows `********`.

### Task management window (*Zadania*)

1. Table with tasks (name, index, quantity, finished pieces, status, priority, department).
2. Buttons for managing tasks: *Dodaj*, *Usuń*, *Zatwierdź Zmiany*.
3. Text fields for new tasks.
4. PDF report function (drop-down list with *Generuj Raport*).
5. *Zakończono* (done) button – marks the task as done in the current department; the task moves on to
   the next department.

### Report generation window

1. Check boxes choosing what goes into the report: *Pracownicy* (employees), *Zadania* (tasks),
   *Magazyny* (warehouses).
2. *Generuj Raport* (generate report) button.
3. Additional filter options: priority, status and department drop-down lists; *Departament* for the
   employee list.
4. Check boxes deciding whether a given filter is used: *Po piorytecie* (by priority), *Po statusie* (by
   status), *Po dziale* (by department).

### Manager panel window (*Panel Kierownika*)

1. Text field for the name of a new department.
2. *Potwierdź Zmiany* (confirm changes) button – saves edits.
3. *Dodaj* button – adds a new department.
4. Table with employees (first name, surname, department).

### Access levels

The original guide shows screenshots of the main window, the login window and the administrator,
manager and user panels. In short:

| Access level | Role          | Available                                                             |
|--------------|---------------|-----------------------------------------------------------------------|
| 3            | Administrator | all windows                                                           |
| 2            | Manager       | all windows except *Manage users*                                    |
| 1            | User (worker) | only *Tasks*, limited to the tasks of their own department; cannot add or delete tasks or generate reports |

## 4. Using the program

### 4.1. Activating / deactivating a user

To deactivate a user, delete them from the database:

1. Select the user to deactivate in the table.
2. Click *Usuń* (delete), then *Zatwierdź Zmiany* (confirm changes).

### 4.2. Sorting users

1. Sort by a column: click the column header once or twice to sort ascending/descending
   (numerically or alphabetically).
2. You can choose which columns are displayed (menu button in the table's top-right corner).

### 4.3. Showing user details

1. Select the user in the list.
2. Click *Więcej Informacji* (more information).
3. The small table shows additional information about the selected user.

### Adding a new department

Employee information is edited the same way as elsewhere (confirm the changes with *Potwierdź Zmiany*).
To add a department, type its name in the text field of the manager panel and click *Dodaj*. If there is a
problem (e.g. a department with that name already exists) a message is shown.

### 4.4. Editing task data

1. Double-click a cell of a task in the table – a text field for the new value appears.
   For *Status* and *Priority* a list of allowed values is shown.
2. When finished, click *Zatwierdź Zmiany* (confirm changes).

### 4.5. Adding a user to a group (department)

1. Fill in **all** text fields, then choose the department the user will work in.
2. Click *Dodaj* (add).

The access level must be 1, 2 or 3. If something is missing, *"Wypełnij wszystkie pola"* (fill in all
fields) is shown.

### 4.6. Changing the status of a task

See 4.4 – edit *Status* and click *Zatwierdź Zmiany*.

### 4.7. Sorting tasks

The same as for the user list: click the column header once or twice.

### 4.8. Generating reports

#### 4.8.1. Task reports

Choose *Generuj Raport* in the drop-down list of the task window. To create a task report tick
*Zadania* (tasks). Tasks can be filtered by priority and/or status (and by department): choose the value
in the drop-down list and tick the matching *Po …* check box.

#### 4.8.2. Employee reports

The same as for task reports. Ticking *Departament* adds the department each employee belongs to.

> *Added:* the report is saved as `C:\temp\Raport.pdf` on Windows (`~/Raport.pdf` on other systems);
> the location can be changed with the `REPORT_PATH` environment variable.
