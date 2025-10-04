package repository;

import java.time.LocalDateTime;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import exception.DuplicateAccountException;
import model.Account;
import model.AccountType;

public class AccountRepositoryTest {
	
	private AccountRepository accountRepository;
	
	@BeforeMethod(alwaysRun = true)
	public void setUp() {
		accountRepository = new AccountRepository();
	}
	
	@Test(groups = "repository")
	public void testSaveAndFindAccount() throws DuplicateAccountException {
		Account acc = new Account("Acc1", "Cus1", AccountType.SAVINGS, LocalDateTime.now());
		accountRepository.save(acc);
		Account found = accountRepository.findAccount(acc.getAccountNumber());
		Assert.assertNotNull(found);
		Assert.assertEquals(found.getCustomerId(), "Cus1");
	}
	
	@Test(expectedExceptions = DuplicateAccountException.class, groups = "repository")
	public void testSaveDuplicateAccount() throws DuplicateAccountException {
		Account acc = new Account("Acc2", "Cus2", AccountType.SAVINGS, LocalDateTime.now());
		accountRepository.save(acc);
		accountRepository.save(acc);
	}
	
	@Test(groups = "repository")
	public void testFindAccountByCustomerId() throws DuplicateAccountException {
		Account acc1 = new Account("Acc3", "Cus3", AccountType.SAVINGS, LocalDateTime.now());
		accountRepository.save(acc1);
		
		Account found = accountRepository.findAccountByCustomerId("Cus3");
		Assert.assertNotNull(found);
		Assert.assertEquals(found.getAccountNumber(), "Acc3");
	}
	
	@Test(groups = "repository")
	public void testFindAccountByCustomerIdNotFound() {
		Account found = accountRepository.findAccountByCustomerId("Cus5");
		Assert.assertNull(found);
	}
	
	@Test(groups = "repository")
	public void testDeleteAccount() throws DuplicateAccountException {
		Account acc = new Account("Acc5", "Cus5", AccountType.SAVINGS, LocalDateTime.now());
		accountRepository.save(acc);
		accountRepository.deleteAccount(acc.getAccountNumber());
		
		Account found = accountRepository.findAccount(acc.getAccountNumber());
		Assert.assertNull(found);
	}
}
