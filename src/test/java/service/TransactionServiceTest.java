package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import exception.AccountNotFoundException;
import exception.DuplicateAccountException;
import exception.InsufficientFundsException;
import exception.InvalidAmountException;
import model.Account;
import model.AccountType;
import repository.AccountRepository;
import repository.TransactionRepository;

public class TransactionServiceTest {
	
	private TransactionService transactionService;
	private AccountService accountService;
	private AccountRepository accountRepository;
	private TransactionRepository transactionRepository;
	private Account account1;
	private Account account2;
	private Account account3;
	
	@BeforeMethod(alwaysRun = true)
	public void setUp() throws DuplicateAccountException {
		transactionService = new TransactionService();
		accountRepository = new AccountRepository();
		accountService = new AccountService();
		transactionRepository = new TransactionRepository();
		
		account1 = new Account("Acc1", "Cus1", AccountType.SAVINGS, LocalDateTime.now());
		account2 = new Account("Acc2", "Cus2", AccountType.SAVINGS, LocalDateTime.now());
		
		account1.setBalance(new BigDecimal("1000"));
		account2.setBalance(new BigDecimal("1500"));
		
		accountService.saveAccount(accountRepository, account1);
		accountService.saveAccount(accountRepository, account2);
	}
	
	@DataProvider(name = "depositAmounts")
	public Object[][] depositData(){
		return new Object[][] {
			{new BigDecimal("500.00")},
			{new BigDecimal("0.0")},
			{new BigDecimal("-100.0")}
		};
	}
	
	@Test(dataProvider = "depositAmounts", groups = "transaction")
	public void testDeposit(BigDecimal amount) throws InvalidAmountException, AccountNotFoundException {
		try{
			transactionService.deposit(accountRepository, transactionRepository, account1.getAccountNumber(), amount, LocalDateTime.now());
			BigDecimal actualBalance = accountService.getBalance(accountRepository, account1.getAccountNumber());
			BigDecimal expectedBalance = account1.getBalance();
			Assert.assertTrue(actualBalance.compareTo(expectedBalance) == 0, "BigDecimal values are not equal");

		} catch(InvalidAmountException e) {
			System.out.println("Getting Invalid Amount Exception for the amount: " + amount);
		}
	}
	
	@DataProvider(name = "withdrawalAmounts")
	public Object[][] withdrawalData(){
		return new Object[][] {
			{new BigDecimal("200.0")},
			{new BigDecimal("0")},
			{new BigDecimal("-200.0")}
		};
	}
	
	@Test(dataProvider = "withdrawalAmounts", dependsOnMethods = "testDeposit", groups = "transaction")
	public void testWithdrawal(BigDecimal amount) throws InvalidAmountException, AccountNotFoundException, InsufficientFundsException {
		try{
			transactionService.withdraw(accountRepository, transactionRepository, account1.getAccountNumber(), amount, LocalDateTime.now());
			BigDecimal actualBalance = accountService.getBalance(accountRepository, account1.getAccountNumber());
			BigDecimal expectedBalance = account1.getBalance();
			Assert.assertTrue(actualBalance.compareTo(expectedBalance) == 0, "BigDecimal values are not equal");
		} catch(InvalidAmountException e) {
			System.out.println("Getting Invalid Amount Exception for the amount: " + amount);
		}
	}
	
	@Test(groups = "transaction")
	public void testTransferSuccess() throws InvalidAmountException, AccountNotFoundException, DuplicateAccountException, InsufficientFundsException {
		BigDecimal transferAmount = new BigDecimal("500");
		transactionService.transfer(accountRepository, transactionRepository, account1.getAccountNumber(), account2.getAccountNumber(), transferAmount, LocalDateTime.now());
		
		BigDecimal actualAcc1Balance = accountService.getBalance(accountRepository, account1.getAccountNumber());
		BigDecimal actualAcc2Balance = accountService.getBalance(accountRepository, account2.getAccountNumber());
		BigDecimal expectedAcc1Balance = new BigDecimal("500");
		BigDecimal expectedAcc2Balance = new BigDecimal("2000");
		
		
		Assert.assertTrue(actualAcc1Balance.compareTo(expectedAcc1Balance) == 0, "BigDecimal values are not equal");
		Assert.assertTrue(actualAcc2Balance.compareTo(expectedAcc2Balance) == 0, "BigDecimal values are not equal");
	}
	
	@Test(expectedExceptions = InsufficientFundsException.class, groups = "transaction")
	public void testTransferInsufficientFunds() throws InvalidAmountException, AccountNotFoundException, DuplicateAccountException, InsufficientFundsException {
		BigDecimal amount = new BigDecimal("1500");
		transactionService.transfer(accountRepository, transactionRepository, account1.getAccountNumber(), account2.getAccountNumber(), amount, LocalDateTime.now());
	}
	
	@Test(enabled = false, groups = "transaction")
	public void testDepositSkipped() throws InvalidAmountException, AccountNotFoundException {
		try{
			BigDecimal amount = new BigDecimal("100.0");
			transactionService.deposit(accountRepository, transactionRepository, account3.getAccountNumber(), amount, LocalDateTime.now());
		} catch(AccountNotFoundException e) {
			System.out.println("Account 3 is not instantiated for deposit to happen");
		}
	}
	
	@Test(enabled = false, dependsOnMethods = "testDepositSkipped", groups = "transaction")
	public void testWithdrawalSkipped() throws InvalidAmountException, AccountNotFoundException, InsufficientFundsException {
		try{
			BigDecimal amount = new BigDecimal("50.0");
			transactionService.withdraw(accountRepository, transactionRepository, account3.getAccountNumber(), amount, LocalDateTime.now());
		} catch(AccountNotFoundException e) {
			System.out.println("Account 3 is not instantiated for withdrawal to happen");
		}
	}
}
