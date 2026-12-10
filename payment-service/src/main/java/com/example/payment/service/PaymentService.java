package com.example.payment.service;

import java.math.BigDecimal;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.payment.bloom.BloomFilter;
import com.example.payment.entity.Payment;
import com.example.payment.exceptioin.DuplicateTransactionException;
import com.example.payment.exceptioin.PaymentNotFoundException;
import com.example.payment.repository.PaymentRepository;


@Service
public class PaymentService {
	
	private final BloomFilter bloomFilter;

private PaymentRepository repo;

public PaymentService(PaymentRepository repo,BloomFilter bloomFilter) {
	
	this.repo = repo;
	this.bloomFilter=bloomFilter;
}
@Transactional
public Payment createPayment(Payment payment) {
	
	if(payment.getTransactionId()==null||payment.getTransactionId().isBlank()) {
		throw new IllegalArgumentException("Transaction Id cannot be empty");
		
	}
	
	if(payment.getSender()==null||payment.getSender().isBlank()||
			payment.getReceiver()==null||
			payment.getSender().isBlank()) {
		throw new IllegalArgumentException("sender and receiver are required");
	}
	
	if(payment.getAmount()==null||payment.getAmount().compareTo(BigDecimal.ZERO)<=0) {
		throw new IllegalArgumentException("Amount must be grater than zero");
	}
	String transactionId =payment.getTransactionId();
	if(bloomFilter.mightContain(transactionId)) {
		if(repo.existsByTransactionId(transactionId)) {
			throw new DuplicateTransactionException(
					"Transaction ID already exists");
		}
	}
	payment.setStatus("SUCCESS");
	
	try {
		Payment saved = repo.saveAndFlush(payment);
		bloomFilter.add(transactionId);
		return saved;
	}catch(DataIntegrityViolationException ex) {
		throw new DuplicateTransactionException("Transaction Id already exists");
	}
}
@Transactional(readOnly=true)
public Payment getPyament(String transactionId) {
	return repo.findByTransactionId(transactionId).orElseThrow(()->new PaymentNotFoundException("Payment not found: "+transactionId));
}

}
 