package repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import exception.DuplicateAccountException;
import model.Account;

public class AccountRepository {
	
	private Map<String, Account> accounts = new HashMap<>();

	public void save(Account account) throws DuplicateAccountException {
		
		if(accounts.containsKey(account.getAccountNumber())) {
			throw new DuplicateAccountException("Account already exits in our bank");
		}
		
		accounts.put(account.getAccountNumber(), account);
	}
	
	public Account findAccount(String accountNumber) {
		Account account = accounts.get(accountNumber);
		return account;
	}
	
	public Account findAccountByCustomerId(String customerId) {
		for(String accountNum: accounts.keySet()) {
			Account account = accounts.get(accountNum);
			if(account.getCustomerId().equals(customerId)) return account;
		}
		return null;
	}
	
	public void deleteAccount(String accountNumber) {
		accounts.remove(accountNumber);
	}
}
