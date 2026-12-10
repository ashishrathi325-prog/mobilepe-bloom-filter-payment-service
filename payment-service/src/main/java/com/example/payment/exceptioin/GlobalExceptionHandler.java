package com.example.payment.exceptioin;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(DuplicateTransactionException.class)
	public ResponseEntity<String>handleDuplicate(
			DuplicateTransactionException ex){
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(ex.getMessage());
	}
	@ExceptionHandler(PaymentNotFoundException.class)
	public ResponseEntity<String>handleNotFound(
			PaymentNotFoundException ex){
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(ex.getMessage());
	}
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String>handleInvalid(
			IllegalArgumentException ex){
		return ResponseEntity.badRequest()
				.body(ex.getMessage());
	}
}
