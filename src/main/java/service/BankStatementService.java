package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import exception.AccountNotFoundException;
import model.Account;
import model.Transaction;
import model.TransactionType;
import repository.AccountRepository;
import repository.TransactionRepository;

public class BankStatementService {

	private Account account;
	
	public List<Transaction> getTransactions(TransactionRepository transactionRepository, AccountRepository accountRepository, 
			String accountNum, LocalDateTime fromDate, LocalDateTime toDate) throws AccountNotFoundException{
		account = accountRepository.findAccount(accountNum);
		if(account == null) throw new AccountNotFoundException("Unable to retrieve statements for this account as there is no such account in our bank");
		
		List<Transaction> customerTransactions = new ArrayList<>();
		List<Transaction> allTransactions = transactionRepository.getTransactions();
		
		for(Transaction transaction: allTransactions) {
			if(transaction.getAccountNumber().equals(accountNum)) {
				LocalDateTime time = transaction.getTimestamp();
				if(!time.isBefore(fromDate) && !time.isAfter(toDate)) {
					customerTransactions.add(transaction);
				}
			}
		}
		
		return customerTransactions;	
	}
	
	public List<Transaction> getTransactionsByType(TransactionRepository transactionRepository, AccountRepository accountRepository, String accountNum, LocalDateTime fromDate, LocalDateTime toDate, TransactionType type) throws AccountNotFoundException{
		account = accountRepository.findAccount(accountNum);
		if(account == null) throw new AccountNotFoundException("Unable to retrieve statements for this account as there is no such account in our bank");
		
		List<Transaction> customerTransactions = new ArrayList<>();
		List<Transaction> allTransactions = transactionRepository.getTransactions();
		
		for(Transaction transaction: allTransactions) {
			if(transaction.getAccountNumber().equals(accountNum)) {
				LocalDateTime time = transaction.getTimestamp();
				if(!time.isBefore(fromDate) && !time.isAfter(toDate) && transaction.getType().equals(type)) {
					customerTransactions.add(transaction);
				}
			}
		}
		
		return customerTransactions;
		
	}
}
