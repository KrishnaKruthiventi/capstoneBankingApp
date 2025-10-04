package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import exception.AccountNotFoundException;
import exception.DuplicateAccountException;
import model.Account;
import model.AccountType;
import model.Transaction;
import model.TransactionType;
import repository.AccountRepository;
import repository.TransactionRepository;

public class BankStatementServiceTest {
	
	private BankStatementService bankStatementService;
	private AccountService accountService;
	private AccountRepository accountRepository;
	private TransactionRepository transactionRepository;
	private Account account1;
	private Account account2;
	
	@BeforeMethod(alwaysRun = true)
	public void setUp() throws DuplicateAccountException {
		accountRepository = new AccountRepository();
		accountService = new AccountService();
		transactionRepository = new TransactionRepository();
		bankStatementService = new BankStatementService();
		
		account1 = new Account("Acc1", "Cus1", AccountType.SAVINGS, LocalDateTime.now().minusDays(5));
		account1.setBalance(new BigDecimal("1000"));
		account2 = new Account("Acc2", "Cus2", AccountType.SAVINGS, LocalDateTime.now().minusDays(5));
		account2.setBalance(new BigDecimal("500"));
		accountService.saveAccount(accountRepository, account1);
		accountService.saveAccount(accountRepository, account2);
		
		transactionRepository.save(new Transaction("tran1", "Acc1", TransactionType.DEPOSIT, new BigDecimal(500), LocalDateTime.now().minusDays(4)));
		transactionRepository.save(new Transaction("tran2", "Acc1", TransactionType.DEPOSIT, new BigDecimal(50), LocalDateTime.now().minusDays(3)));
		transactionRepository.save(new Transaction("tran3", "Acc2", TransactionType.WITHDRAWAL, new BigDecimal(100), LocalDateTime.now().minusDays(2)));
		transactionRepository.save(new Transaction("tran4", "Acc1", TransactionType.TRANSFER, new BigDecimal(500), LocalDateTime.now().minusDays(2)));
		transactionRepository.save(new Transaction("tran5", "Acc2", TransactionType.DEPOSIT, new BigDecimal(500), LocalDateTime.now().minusDays(2)));
	}
	
	@Test(groups = "statements")
	public void testGetTransactionWithInRange() throws AccountNotFoundException {
		LocalDateTime from = LocalDateTime.now().minusDays(5);
		LocalDateTime to = LocalDateTime.now();
		
		List<Transaction> acc1transactions = bankStatementService.getTransactions(transactionRepository, accountRepository, "Acc1", from, to);
		List<Transaction> acc2transactions = bankStatementService.getTransactions(transactionRepository, accountRepository, "Acc2", from, to);
		Assert.assertEquals(acc1transactions.size(), 3);
		Assert.assertEquals(acc2transactions.size(), 2);
	}
	
	@Test(expectedExceptions = AccountNotFoundException.class, groups = "statements")
	public void testGetTransactionsAccountNotFound() throws AccountNotFoundException {
		LocalDateTime from = LocalDateTime.now().minusDays(5);
		LocalDateTime to = LocalDateTime.now();
		
		List<Transaction> acc1transactions = bankStatementService.getTransactions(transactionRepository, accountRepository, "Acc", from, to);
	}
	
	@Test(groups = "statements")
	public void getTransactionsByType() throws AccountNotFoundException {
		LocalDateTime from = LocalDateTime.now().minusDays(5);
		LocalDateTime to = LocalDateTime.now();
		
		List<Transaction> acc1Deposits = bankStatementService.getTransactionsByType(transactionRepository, accountRepository, account1.getAccountNumber(), from, to, TransactionType.DEPOSIT);
		List<Transaction> acc2Deposits = bankStatementService.getTransactionsByType(transactionRepository, accountRepository, account2.getAccountNumber(), from, to, TransactionType.DEPOSIT);
		List<Transaction> acc2Withdrawals = bankStatementService.getTransactionsByType(transactionRepository, accountRepository, account2.getAccountNumber(), from, to, TransactionType.WITHDRAWAL);
		List<Transaction> acc1Transfers = bankStatementService.getTransactionsByType(transactionRepository, accountRepository, account1.getAccountNumber(), from, to, TransactionType.TRANSFER);
		
		Assert.assertEquals(acc1Deposits.size(), 2);
		Assert.assertEquals(acc1Transfers.size(), 1);
		Assert.assertEquals(acc2Deposits.size(), 1);
		Assert.assertEquals(acc2Withdrawals.size(), 1);
		
	}
}
