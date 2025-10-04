package service;

import java.util.HashMap;
import java.util.Map;

import exception.AccountNotFoundException;
import model.Account;
import model.Customer;
import repository.AccountRepository;

public class CustomerService {
	
	private Account account;
	private Map<Customer, Account> customers = new HashMap<>();
	
	public void addCustomer(AccountRepository accountRepo, Customer customer) {
		String customerId = customer.getCustomerId();
		account = accountRepo.findAccountByCustomerId(customerId);
		customers.put(customer, account);
	}
	
	public void removeCustomer(AccountRepository accountRepo, AccountService accountService, String customerId) throws AccountNotFoundException {
		account = accountRepo.findAccountByCustomerId(customerId);
		if(account == null) throw new AccountNotFoundException("There is no account exists with this customer id.");
		boolean isDeleted = accountService.deleteAccount(accountRepo, account.getAccountNumber());
		for(Customer customer: customers.keySet()) {
			if(customer.getCustomerId().equals(customerId)) {
				if(isDeleted) customers.remove(customer);
				break;
			}
		}
	}
	
	public Map<Customer, Account> getCustomersList() {
		return customers;
	}
}
