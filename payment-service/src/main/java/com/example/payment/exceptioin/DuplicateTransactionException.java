package com.example.payment.exceptioin;

public class DuplicateTransactionException  extends RuntimeException{
	public DuplicateTransactionException(String message) {
		super(message);
		
	}
	

}
