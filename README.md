# Simple Employee Management System (Java Swing)

No MySQL, no jar, no setup. Only JDK 17+ is needed.

## How to run in VS Code
1. Install JDK 21 (https://adoptium.net, tick "Add to PATH") and restart VS Code.
2. Install the VS Code extension "Extension Pack for Java".
3. File > Open Folder > choose this folder (the one that contains Main.java).
4. Open Main.java and click "Run" above `public static void main`.
   (The Code Runner play button also works.)

Or double-click run.bat.

Login: admin / admin123

## Features
- Login screen
- Add, update, delete, view employees
- Search by ID or name
- Salary calculation with overtime and deductions
- Salary slip saved as a .txt file
- Data is saved automatically in employees.txt

## Files
| File | What it does |
|------|--------------|
| Main.java | Starts the program |
| LoginFrame.java | Login window |
| MainFrame.java | Main window (Employees tab, Salary tab) |
| Employee.java | Abstract parent class |
| FullTimeEmployee.java, PartTimeEmployee.java, AdministrativeStaff.java | Child classes |
| FileManager.java | Saves/loads employees.txt |

## OOP concepts used
Classes and objects, encapsulation (private fields + getters/setters), inheritance, abstraction
(abstract class Employee), polymorphism (overriding getOvertimeRate, overloading calculateNetSalary),
exception handling, collections (ArrayList, HashMap), event handling (ActionListener).

## Salary formula
overtime pay = overtime hours x (basic / 160) x rate   (Full-Time 1.5, Part-Time 1.25, Administrative 2.0)
net salary   = basic + allowance + overtime pay - deductions
