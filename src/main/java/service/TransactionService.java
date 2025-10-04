package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import exception.AccountNotFoundException;
import exception.DuplicateAccountException;
import exception.InsufficientFundsException;
import exception.InvalidAmountException;
import model.Account;
import model.Transaction;
import model.TransactionType;
import repository.AccountRepository;
import repository.TransactionRepository;

public class TransactionService {
	
	public void deposit(AccountRepository accountRepository, TransactionRepository transactionRepository, String accountNum, BigDecimal amount, LocalDateTime depositDate) 
			throws InvalidAmountException, AccountNotFoundException {
		
		if(amount.compareTo(BigDecimal.ZERO) <= 0) throw new InvalidAmountException("Minimum deposit amount should be 1 rupee.");
		
		Account account = accountRepository.findAccount(accountNum);
		if(account == null) throw new AccountNotFoundException("There is no such account in our bank to deposit.");
		BigDecimal balance = account.getBalance();
		BigDecimal newBalance = balance.add(amount);
		account.setBalance(newBalance);
		transactionRepository.save(new Transaction(UUID.randomUUID().toString(), accountNum, TransactionType.DEPOSIT, amount, depositDate));
	}
	
	public void withdraw(AccountRepository accountRepository, TransactionRepository transactionRepository, String accountNum, BigDecimal amount, LocalDateTime withdrawDate) 
			throws InvalidAmountException, AccountNotFoundException, InsufficientFundsException {
		
		if(amount.compareTo(BigDecimal.ZERO) <= 0) throw new InvalidAmountException("Minimum withdrawal amount should be 1 rupee");
		
		Account account = accountRepository.findAccount(accountNum);
		if(account == null) throw new AccountNotFoundException("There is no such account in our bank to withdraw.");
		BigDecimal balance = account.getBalance();
		if(balance.compareTo(amount) < 0) throw new InsufficientFundsException("Withdrawing amount is more than your bank balance");
		
		BigDecimal newBalance = balance.subtract(amount);
		account.setBalance(newBalance);
		transactionRepository.save(new Transaction(UUID.randomUUID().toString(), accountNum, TransactionType.WITHDRAWAL, amount, withdrawDate));
	}
	
	public void transfer(AccountRepository accountRepository, TransactionRepository transactionRepository, String fromAccNum, String toAccNum, BigDecimal amount, LocalDateTime transferDate) 
			throws InvalidAmountException, AccountNotFoundException, DuplicateAccountException, InsufficientFundsException {
		if(amount.compareTo(BigDecimal.ZERO) <= 0) throw new InvalidAmountException("Minimum amount to transfer is 1 rupee");
		
		Account fromAcc = accountRepository.findAccount(fromAccNum);
		Account toAcc = accountRepository.findAccount(toAccNum);
		if(fromAcc == null) throw new AccountNotFoundException("Unable to find the account from where money needs to be transferred");
		if(toAcc == null) throw new AccountNotFoundException("Unable to find the account to which money needs to be deposited");
		if(fromAcc == toAcc) throw new DuplicateAccountException("Money transfer cannot be done in the same accounts");
		
		BigDecimal fromAccBalance = fromAcc.getBalance();
		BigDecimal toAccBalance = toAcc.getBalance();
		if(fromAccBalance.compareTo(amount) < 0) {
			throw new InsufficientFundsException("Cannot transfer the suggested amount as funds in " + fromAccNum + " is less");
		}
		BigDecimal newFromBalance = fromAccBalance.subtract(amount);
		BigDecimal newToBalance = toAccBalance.add(amount);
		fromAcc.setBalance(newFromBalance);
		toAcc.setBalance(newToBalance);
		
		transactionRepository.save(new Transaction(UUID.randomUUID().toString(), fromAccNum, TransactionType.TRANSFER, amount, transferDate));
		transactionRepository.save(new Transaction(UUID.randomUUID().toString(), toAccNum, TransactionType.DEPOSIT, amount, transferDate));
	}
}
