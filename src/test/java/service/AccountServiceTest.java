package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import exception.AccountNotFoundException;
import exception.DuplicateAccountException;
import model.Account;
import model.AccountType;
import repository.AccountRepository;

public class AccountServiceTest {
	
	private AccountService accountService;
	private AccountRepository accountRepository;
	
	@BeforeMethod(alwaysRun = true)
	public void setUp() {
		accountService = new AccountService();
		accountRepository = new AccountRepository();
	}
	
	@Test(groups = "account")
	public void testSaveAccount() throws DuplicateAccountException {
		Account acc = new Account("Acc1", "Cus1", AccountType.SAVINGS, LocalDateTime.now());
		accountService.saveAccount(accountRepository, acc);
		Assert.assertNotNull(accountRepository.findAccount(acc.getAccountNumber()), "AccountRepository is not null");
	}
	
	@Test(expectedExceptions = DuplicateAccountException.class, groups = "account")
	public void testSaveDuplicateAccount() throws DuplicateAccountException {
		Account acc = new Account("Acc2", "Cus2", AccountType.SAVINGS, LocalDateTime.now());
		accountService.saveAccount(accountRepository, acc);
		accountService.saveAccount(accountRepository, acc);
	}
	
	@Test(groups = "account")
	public void testGetAccount() throws DuplicateAccountException, AccountNotFoundException {
		Account acc = new Account("Acc3", "Cus3", AccountType.SAVINGS, LocalDateTime.now());
		accountService.saveAccount(accountRepository, acc);
		Account oldAcc = accountService.getAccount(accountRepository, acc.getAccountNumber());
		Assert.assertEquals(oldAcc.getCustomerId(), "Cus3");
	}
	
	@Test(expectedExceptions = AccountNotFoundException.class, groups = "account")
	public void testGetAccountNotFound() throws AccountNotFoundException {
		Account acc = new Account("Acc", "Cus", AccountType.SAVINGS, LocalDateTime.now());
		accountService.getAccount(accountRepository, acc.getAccountNumber());
	}
	
	@Test(groups = "account")
	public void testDeleteAccountWithPositiveBalance() throws DuplicateAccountException, AccountNotFoundException {
		Account acc = new Account("Acc4", "Cus4", AccountType.SAVINGS, LocalDateTime.now());
		acc.setBalance(new BigDecimal("1000"));
		accountService.saveAccount(accountRepository, acc);
		boolean deleted = accountService.deleteAccount(accountRepository, acc.getAccountNumber());
		Assert.assertTrue(deleted, "There is pending dues cant be deleted");
		Assert.assertNull(accountRepository.findAccount(acc.getAccountNumber()));
	}
	
	@Test(groups = "account")
	public void testDeleteAccountWithNegativeBalance() throws DuplicateAccountException, AccountNotFoundException {
		Account acc = new Account("Acc5", "Cus5", AccountType.SAVINGS, LocalDateTime.now());
		acc.setBalance(new BigDecimal("-1000"));
		accountService.saveAccount(accountRepository, acc);
		boolean deleted = accountService.deleteAccount(accountRepository, acc.getAccountNumber());
		Assert.assertFalse(deleted, "There is pending dues cant be deleted");
		Assert.assertNotNull(accountRepository.findAccount(acc.getAccountNumber()));
	}
	
	@Test(expectedExceptions = AccountNotFoundException.class, groups = "account")
	public void testDeleteAccountNotFound() throws AccountNotFoundException {
		Account acc = new Account("Acc", "Cus", AccountType.SAVINGS, LocalDateTime.now());
		accountService.deleteAccount(accountRepository, acc.getAccountNumber());
	}
	
	@Test(groups = "account")
	public void testGetBalance() throws DuplicateAccountException, AccountNotFoundException {
		Account acc = new Account("Acc6", "Cus6", AccountType.SAVINGS, LocalDateTime.now());
		acc.setBalance(new BigDecimal("1000"));
		accountService.saveAccount(accountRepository, acc);
		BigDecimal balance = accountService.getBalance(accountRepository, acc.getAccountNumber());
		Assert.assertEquals(balance, new BigDecimal("1000"));
	}
}
