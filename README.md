Personal Finance Dashboard

A simple and intuitive desktop application built with Java Swing for tracking personal income and expenses. It provides a visual dashboard, including a dynamic table of transactions and a pie chart breakdown of spending by category, to help users easily monitor their financial health.

🌟 Key Features

Transaction Tracking: Easily add new transactions, marking them as either Income or Expense.

Categorization: Transactions are categorized (e.g., Salary, Gym, Food, Tickets) for detailed tracking.

Real-time Dashboard: Displays a summary of total income, total expenses, and the current balance.

Visual Analysis: Features a dynamic Pie Chart to visualize the distribution of expenses and income by category. * Data Table: All transactions are displayed in a clear, sortable table format.

🛠️ Technologies Used

Language: Java

GUI Toolkit: Swing

Build Tool: Maven or Gradle (Assumed)

🚀 Getting Started

Follow these instructions to get a copy of the project up and running on your local machine.

Prerequisites

You need to have the Java Development Kit (JDK) installed on your system.

Java JDK (version 8 or newer is recommended)

Installation and Setup

Clone the Repository:

git clone [https://github.com/yourusername/personal-finance-dashboard.git](https://github.com/avirizzz/JAVA-FINANCE.git)
cd personal-finance-dashboard


Compile and Build:
If you are using a build tool like Maven (assuming standard Java project structure):

# For Maven
mvn clean install


If you are compiling manually:

javac -cp <path_to_libraries> src/main/java/com/yourpackage/FinanceApp.java


Run the Application:
You can execute the compiled JAR file:

java -jar target/personal-finance-dashboard-1.0-SNAPSHOT.jar


(Note: Replace target/personal-finance-dashboard-1.0-SNAPSHOT.jar with your actual compiled JAR file path.)

💡 Usage

Enter Details: Use the input fields at the top of the window.

Amount: Enter the numerical value of the transaction.

Category: Select or type the relevant category (e.g., Salary, Food, Rent).

Type: Select Income or Expense from the dropdown.

Add Transaction: Click the Add Transaction button. The new entry will immediately appear in the table and update the pie chart and summary balances.

Monitor Dashboard:

The table on the left shows the Type, Category, and Amount of all recorded transactions.

The legend on the right of the pie chart provides the total accumulated amount for each category.

The bottom summary shows Total Income, Total Expense, and Balanc
