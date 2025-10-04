package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Account {
	
	private String accountNumber;
    private String customerId;
    private BigDecimal balance;
    private AccountType accountType;
    private LocalDateTime dateOpened;

    public Account(String accountNumber, String customerId, AccountType accountType, LocalDateTime dateOpened) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = BigDecimal.ZERO;
        this.accountType = accountType;
        this.dateOpened = dateOpened;
    }

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public AccountType getAccountType() {
		return accountType;
	}

	public void setAccountType(AccountType accountType) {
		this.accountType = accountType;
	}

	public LocalDateTime getDateOpened() {
		return dateOpened;
	}

	public void setDateOpened(LocalDateTime dateOpened) {
		this.dateOpened = dateOpened;
	}
    
    
}
