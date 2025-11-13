Bank Application (Java + MySQL + Swing + Console)

A simple Java banking system with both GUI (Swing) and Console mode.
It uses MySQL as the database backend and supports:

- Create Account
- Deposit
- Withdraw
- Check Balance
- Console App Mode
- Swing GUI Mode

Project Structure:
project-root/
 bank_app/
   BankAppAllInOne.java
   mysql-connector-j-9.5.0.jar
 bank_db.sql
 README.txt

Requirements:
- Java JDK (17 or later)
- MySQL Server (8 or 9)
- MySQL Connector/J
- VS Code

Database Setup:
Run bank_db.sql in MySQL Workbench or VS Code.

Java DB Config:
DB_URL = jdbc:mysql://localhost:3306/bank_db
USER = bank_user
PASS = Bank@123

Compile:
javac -cp ".;bank_app\mysql-connector-j-9.5.0.jar" bank_app\BankAppAllInOne.java

Run:
java -cp ".;bank_app\mysql-connector-j-9.5.0.jar" bank_app.BankAppAllInOne
