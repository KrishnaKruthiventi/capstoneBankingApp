Welcome to the banking app

Project-Title: "Simple Banking App"

Description: My app will help us to create account, deposit, withdraw, transfer, check balance, generate statements, closing account.
			 It will also throw exceptions accordingly helping customers why the requested operation is not done.
			 
Structure:  simple-banking-app/
			├── src/
			│ ├── main/
			│ │ ├── java/
			│ │ │ └── com/bank/
			│ │ │ ├── model/
			│ │ │ │ ├── Account.java - Account details 
			│ │ │ │ ├── AccountType.java - Which type of account customer wants to create
			│ │ │ │ ├── Customer.java - Customer details
			│ │ │ │ └── Transaction.java - Transaction details
			│ │ │ │ └── TransactionType.java - Which type of transaction customer is making
			│ │ │ ├── exception/
			│ │ │ │ ├── AccountNotFoundException.java - Exception thrown when Account is not found
			│ │ │ │ ├── DuplicateAccountException.java - Exception thrown when duplicate account is found
			│ │ │ │ ├── InsufficientFundsException.java - Exception thrown when balance < amount withdrawing/transferring
			│ │ │ │ └── InvalidAmountException.java - Exception thrown when invalid amount is being credited/withdrawing/transferred
			│ │ │ ├── service/
			│ │ │ │ ├── AccountService.java - Create/retrieve/delete accounts
			│ │ │ │ ├── BankStatementService.java - Generates statements by date/type
			│ │ │ │ ├── CustomerService.java - Manages customers
			│ │ │ │ └── TransactionService.java - deposit, withdraw, transfer
			│ │ │ ├── repository/
			│ │ │ │ ├── AccountRepository.java -  In-memory HashMap for accounts
			│ │ │ │ └── TransactionRepository.java - ArrayList for transaction history
			│ │ │ └── App.java (Main Class)
			│ │ └── resources/
			│ └── test/
			│ 	└── java/
			│ 		└── com/bank/
			│ 		├── service/
			│ 		│ 	├── AccountServiceTest.java
			│ 		│ 	├── BankStatementServiceTest.java
			│ 		│ 	└── TransactionServiceTest.java
			│ 		└── repository/
			│ 			└── AccountRepositoryTest.java
			├── pom.xml 
			└── README.md

How to run: It is a testng based project for each test class I have written a testng.xml file which will execute all my test methods and 
			shows whether the functionalities of each method  is working well or not.
			
			Apart from this there is a App.java file with which we can verify manually the application process of the file.
			To understand the project better and to save time I am giving some inputs to check with the App.java file
			
			Let us create 2 accounts 
			Select an option
			Choice: 1
			Enter Your Name: Ramesh
			Enter Your PhoneNumber: 9966332255
			Enter Your EmailId: ramesh@gmail.com
			Enter Customer ID: 1
			Enter Account Number: 123
			Enter Account Type (SAVINGS/CURRENT): SAVINGS
			Enter your account opening date in yyyy-mm-dd hh:mm: 2025-01-01 12:00
			
			Select an option
			Choice: 1
			Enter Your Name: Suresh
			Enter Your PhoneNumber: 9632587412
			Enter Your EmailId: suresh@gmail.com
			Enter Customer ID: 2
			Enter Account Number: 234
			Enter Account Type (SAVINGS/CURRENT): SAVINGS
			Enter your account opening date in yyyy-mm-dd hh:mm: 2025-01-02 11:00
			
			Select an option
			Choice: 2
			Enter Account Number: 123
			Enter amount: 10000
			Enter your deposit date in yyyy-mm-dd hh:mm: 2025-01-01 12:00
			
			Select an option
			Choice: 2
			Enter Account Number: 234
			Enter amount: 5000
			Enter your deposit date in yyyy-mm-dd hh:mm: 2025-01-02 11:00
			
			Select an option
			Choice: 3
			Enter Account Number: 123
			Enter amount: 1000
			Enter your withdraw date in yyyy-mm-dd hh:mm: 2025-01-02 12:00
			
			Select an option
			Choice: 3
			Enter Account Number: 234
			Enter amount: 500
			Enter your withdraw date in yyyy-mm-dd hh:mm: 2025-01-03 12:12
			
			Select an option
			Choice: 4
			Enter From Account Number: 123
			Enter To Account Number: 234
			Enter Transfer Amount: 5000
			Enter your transfer date in yyyy-mm-dd hh:mm: 2025-01-03 15:17
			
			Select an option
			Choice: 6
			Enter Account Number: 123
			Enter from date in yyyy-mm-dd hh:mm: 2025-01-01 12:00
			Enter to date in yyyy-mm-dd hh:mm: 2025-01-03 15:17
			Do you want all transactions in your time frame or specific(ALL/SPECIFIC): ALL
			
			Select an option
			Choice: 6
			Enter Account Number: 123
			Enter from date in yyyy-mm-dd hh:mm: 2025-01-01 12:00
			Enter to date in yyyy-mm-dd hh:mm: 2025-01-03 15:17
			Do you want all transactions in your time frame or specific(ALL/SPECIFIC): SPECIFIC
			Which transaction statement you want(DEPOSIT/WITHDRAWAL/TRANSFER: TRANSFER
			
Test Suite Features:
					Tests written manually for all core operations (deposit, withdraw, transfer, account creation, balance inquiry)
					
					Exception testing for business rules
					
					Data-driven tests using @DataProvider for edge scenarios (zero, negative amounts)
					
					State-based testing to confirm correct balance and transaction updates after each operation

					Precision assertions for BigDecimal calculations (used Assert.assertEquals with delta 0.0)

					Setup logic with @BeforeMethod and best-practice test grouping

					Test dependencies and ordered execution using dependsOnMethods and priority

					Clean, descriptive naming for all test methods