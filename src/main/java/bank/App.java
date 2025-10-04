package bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import exception.AccountNotFoundException;
import exception.DuplicateAccountException;
import exception.InsufficientFundsException;
import exception.InvalidAmountException;
import model.Account;
import model.AccountType;
import model.Customer;
import model.Transaction;
import model.TransactionType;
import repository.AccountRepository;
import repository.TransactionRepository;
import service.AccountService;
import service.BankStatementService;
import service.CustomerService;
import service.TransactionService;

public class App {

	private static AccountRepository accountRepository = new AccountRepository();
	private static TransactionRepository transactionRepository = new TransactionRepository();
	private static AccountService accountService = new AccountService();
	private static TransactionService transactionService = new TransactionService();
	private static BankStatementService bankStatementService = new BankStatementService();
	private static CustomerService customerService = new CustomerService();
	private static Scanner scanner = new Scanner(System.in);

	public static void main(String[] args) throws InvalidAmountException, AccountNotFoundException,
			DuplicateAccountException, InsufficientFundsException {

		System.out.println("\nWelcome to the banking app");
		boolean exit = false;

		while (!exit) {
			printMenu();
			int choice = scanner.nextInt();
			scanner.nextLine();
			switch (choice) {
			case 1:
				createAccount();
				break;
			case 2:
				deposit();
				break;
			case 3:
				withdraw();
				break;
			case 4:
				transfer();
				break;
			case 5:
				checkBalance();
				break;
			case 6:
				getStatement();
				break;
			case 7:
				closeAccount();
				break;
			case 8:
				exit = true;
				System.err.println("Thank you for banking with us. Please visit again.");
				break;
			default:
				System.err.println("Invalid choice! Try entering between 1 to 8 :)");
			}
		}
	}

	private static void closeAccount() throws AccountNotFoundException{
		try {
			System.out.print("Do you want to close your account(y/n)? ");
			String ans = scanner.nextLine();
			if(ans.equals("n")) return;
			System.out.print("Please enter your customerId ");
			String customerId = scanner.nextLine();
			System.out.print("Are you sure to delete the account(y/n)? ");
			ans = scanner.nextLine();
			if(ans.equals("n")) return;
			customerService.removeCustomer(accountRepository, accountService, customerId);
		} catch (AccountNotFoundException e) {
			System.err.println("Account Not Found: " + e.getMessage());
		}
	}

	private static void getStatement() throws AccountNotFoundException {
		try {
			System.out.print("Enter Account Number: ");
			String accountNum = scanner.nextLine();
			System.out.print("Enter from date in yyyy-mm-dd hh:mm: ");
			String customerFromDate = scanner.nextLine();
			System.out.print("Enter to date in yyyy-mm-dd hh:mm: ");
			String customerToDate = scanner.nextLine();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			LocalDateTime fromDateTime = null;
			LocalDateTime toDateTime = null;

			try {
				fromDateTime = LocalDateTime.parse(customerFromDate, formatter);
				toDateTime = LocalDateTime.parse(customerToDate, formatter);
			} catch (DateTimeParseException e) {
				System.err.println("Invalid format. Please use yyyy-MM-dd HH:mm");
			}
			System.out.println("Do you want all transactions in your time frame or specific(ALL/SPECIFIC): ");
			String type = scanner.nextLine().toUpperCase();
			if (type.toUpperCase().equals("ALL")) {
				List<Transaction> transactions = bankStatementService.getTransactions(transactionRepository,
						accountRepository, accountNum, fromDateTime, toDateTime);
				for (Transaction transaction : transactions) {
					System.err.println(transaction.getTransactionId() + "\t" + transaction.getAccountNumber() + "\t"
							+ transaction.getAmount() + "\t" + transaction.getTimestamp() + "\t"
							+ transaction.getType());
				}
			} else if(type.toUpperCase().equals("SPECIFIC")){
				System.out.println("Which transaction statement you want(DEPOSIT/WITHDRAWAL/TRANSFER: ");
				String specificType = scanner.nextLine().toUpperCase();
				TransactionType transactionType = TransactionType.valueOf(specificType);
				List<Transaction> transactions = bankStatementService.getTransactionsByType(transactionRepository, accountRepository,
						accountNum, fromDateTime, toDateTime, transactionType);
				for (Transaction transaction : transactions) {
					System.err.println(transaction.getTransactionId() + "\t" + transaction.getAccountNumber() + "\t"
							+ transaction.getAmount() + "\t" + transaction.getTimestamp() + "\t"
							+ transaction.getType());
				}
			}
		} catch (AccountNotFoundException e) {
			System.err.println("Account Not Found: " + e.getMessage());
		} catch (IllegalArgumentException e) {
			System.err
					.println("Invalid account type. Please enter DEPOSIT or WITHDRAW or TRANSFER.");
		} 
	}

	private static void checkBalance() throws AccountNotFoundException {
		try {
			System.out.print("Enter Account Number: ");
			String accountNum = scanner.nextLine();
			BigDecimal balance = accountService.getBalance(accountRepository, accountNum);
			System.err.println("Current Balance: " + balance);
		} catch (AccountNotFoundException e) {
			System.err.println("Account Not Found: " + e.getMessage());
		}
	}

	private static void transfer() throws InvalidAmountException, AccountNotFoundException, DuplicateAccountException,
			InsufficientFundsException {
		try {
			System.out.print("Enter From Account Number: ");
			String fromAcc = scanner.nextLine();
			System.out.print("Enter To Account Number: ");
			String toAcc = scanner.nextLine();
			System.out.println("Enter Transfer Amount: ");
			BigDecimal amount = new BigDecimal(scanner.nextLine());
			System.out.print("Enter your transfer date in yyyy-mm-dd hh:mm: ");
			String customerTransferDate = scanner.nextLine();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			LocalDateTime dateTime = null;

			try {
				dateTime = LocalDateTime.parse(customerTransferDate, formatter);
			} catch (DateTimeParseException e) {
				System.err.println("Invalid format. Please use yyyy-MM-dd HH:mm");
			}

			transactionService.transfer(accountRepository, transactionRepository, fromAcc, toAcc, amount, dateTime);
			System.err.println("Your Transfer was successful :)");
		} catch (InvalidAmountException e) {
			System.err.println("Invalid Amount: " + e.getMessage());
		} catch (AccountNotFoundException e) {
			System.err.println("Account Not Found: " + e.getMessage());
		} catch (DuplicateAccountException e) {
			System.err.println("Duplicate Account: " + e.getMessage());
		} catch (InsufficientFundsException e) {
			System.err.println("Insufficient Funds: " + e.getMessage());
		}

	}

	private static void withdraw() throws InvalidAmountException, AccountNotFoundException, InsufficientFundsException {
		try {
			System.out.print("Enter Account Number: ");
			String accountNum = scanner.nextLine();
			System.out.print("Enter amount: ");
			BigDecimal amount = new BigDecimal(scanner.nextLine());
			System.out.print("Enter your withdraw date in yyyy-mm-dd hh:mm: ");
			String customerWithdrawDate = scanner.nextLine();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			LocalDateTime dateTime = null;

			try {
				dateTime = LocalDateTime.parse(customerWithdrawDate, formatter);
			} catch (DateTimeParseException e) {
				System.err.println("Invalid format. Please use yyyy-MM-dd HH:mm");
			}

			transactionService.withdraw(accountRepository, transactionRepository, accountNum, amount, dateTime);
			System.err.println("Your have withdrawn " + amount + " from your bank:)");
		} catch (InvalidAmountException e) {
			System.err.println("Invalid Amount: " + e.getMessage());
		} catch (AccountNotFoundException e) {
			System.err.println("Account Not Found: " + e.getMessage());
		} catch (InsufficientFundsException e) {
			System.err.println("Insufficient Funds: " + e.getMessage());
		}
	}

	private static void deposit() throws InvalidAmountException, AccountNotFoundException {
		try {
			System.out.print("Enter Account Number: ");
			String accountNum = scanner.nextLine();
			System.out.print("Enter amount: ");
			BigDecimal amount = new BigDecimal(scanner.nextLine());
			System.out.print("Enter your deposit date in yyyy-mm-dd hh:mm: ");
			String customerDepositDate = scanner.nextLine();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			LocalDateTime dateTime = null;

			try {
				dateTime = LocalDateTime.parse(customerDepositDate, formatter);
			} catch (DateTimeParseException e) {
				System.err.println("Invalid format. Please use yyyy-MM-dd HH:mm");
			}

			transactionService.deposit(accountRepository, transactionRepository, accountNum, amount, dateTime);
			System.err.println("Your Deposit was successful :)");
		} catch (InvalidAmountException e) {
			System.err.println("Invalid Amount: " + e.getMessage());
		} catch (AccountNotFoundException e) {
			System.err.println("Account Not Found: " + e.getMessage());
		}

	}

	private static void createAccount() throws DuplicateAccountException {
		try {
			System.out.print("Enter Your Name: ");
			String customerName = scanner.nextLine();
			System.out.print("Enter Your PhoneNumber: ");
			String customerPhnNum = scanner.nextLine();
			System.out.print("Enter Your EmailId: ");
			String customerEmailId = scanner.nextLine();
			System.out.print("Enter Customer ID: ");
			String customerId = scanner.nextLine();
			System.out.print("Enter Account Number: ");
			String accountNum = scanner.nextLine();
			System.out.print("Enter Account Type (SAVINGS/CURRENT): ");
			String type = scanner.nextLine().toUpperCase();
			AccountType accountType = AccountType.valueOf(type);
			System.out.print("Enter your account opening date in yyyy-mm-dd hh:mm: ");
			String customerOpenDate = scanner.nextLine();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			LocalDateTime dateTime = null;

			try {
				dateTime = LocalDateTime.parse(customerOpenDate, formatter);
			} catch (DateTimeParseException e) {
				System.err.println("Invalid format. Please use yyyy-MM-dd HH:mm");
			}

			Account newAccount = new Account(accountNum, customerId, accountType, dateTime);
			Customer newCustomer = new Customer(customerId, customerName, customerEmailId, customerPhnNum);
			accountService.saveAccount(accountRepository, newAccount);
			customerService.addCustomer(accountRepository, newCustomer);
			System.err.println("Your account was successfully created. Thank you for banking with us :)");
		} catch (DuplicateAccountException e) {
			System.err.println("Duplicate Account: " + e.getMessage());
		} catch (IllegalArgumentException e) {
			System.err.println("Invalid account type. Please enter SAVINGS or CURRENT.");
		}

	}

	private static void printMenu() {
		System.out.println("\nSelect an option");
		System.out.println("1. Create Account");
		System.out.println("2. Deposit");
		System.out.println("3. Withdraw");
		System.out.println("4. Transfer");
		System.out.println("5. Check Balance");
		System.out.println("6. Get Statement");
		System.out.println("7. Delete Account");
		System.out.println("8. Exit");
		System.out.print("Choice: ");
	}

}
