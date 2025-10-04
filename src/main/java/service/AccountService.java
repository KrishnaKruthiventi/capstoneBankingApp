package service;

import java.math.BigDecimal;

import exception.AccountNotFoundException;
import exception.DuplicateAccountException;
import model.Account;
import repository.AccountRepository;

public class AccountService {
	
	public void saveAccount(AccountRepository accountRepository, Account account) throws DuplicateAccountException {
		if(accountRepository.findAccount(account.getAccountNumber()) != null) {
			throw new DuplicateAccountException("There is already a account with this account number.");
		}
		
		accountRepository.save(account);
	}
	
	public Account getAccount(AccountRepository accountRepository, String accountNum) throws AccountNotFoundException {
		Account account = accountRepository.findAccount(accountNum);
		if(account == null) {
			throw new AccountNotFoundException("There is no such account created.");
		}
		return account;
	}
	
	public boolean deleteAccount(AccountRepository accountRepository, String accountNum) throws AccountNotFoundException {
		Account account = accountRepository.findAccount(accountNum);
		if(account == null) {
			throw new AccountNotFoundException("There is no account exists with this account number.");
		}
		
		boolean isDeleted;
		BigDecimal balance = account.getBalance();
		if(balance.compareTo(BigDecimal.ZERO) < 0) {
			System.err.println("There were pending charges in your account. Kindly clear those and then raise a request for deletion.");
			isDeleted = false;
		}
		else {
			accountRepository.deleteAccount(accountNum);
			System.err.println("Your account was successfully deleted.\n Thank You :)");
			isDeleted = true;
		}
		
		return isDeleted;
	}
	
	public BigDecimal getBalance(AccountRepository accountRepository, String accountNum) throws AccountNotFoundException {
		return getAccount(accountRepository, accountNum).getBalance();
	}
}
