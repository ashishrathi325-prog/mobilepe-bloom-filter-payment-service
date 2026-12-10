package com.example.payment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.payment.bloom.BloomFilter;
import com.example.payment.entity.Payment;
import com.example.payment.service.PaymentService;
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
	private final BloomFilter bloomFilter;
	private final PaymentService service;
	public PaymentController(PaymentService service,BloomFilter bloomFilter) {
		this.service=service;
		this.bloomFilter=bloomFilter;
	}
	@PostMapping
	public ResponseEntity<Payment>createPayment(@RequestBody Payment payment){
		Payment saved=service.createPayment(payment);
		return new ResponseEntity<>(saved,HttpStatus.CREATED);
	}
	@GetMapping("/{transactionId}")
	public ResponseEntity<Payment>getPayment(@PathVariable String transactionId){
		return ResponseEntity.ok(service.getPyament(transactionId));
		
	}
	@GetMapping("/bloom-filter/check/{transactionId}")
	public ResponseEntity<Boolean> checkTransaction(
	        @PathVariable String transactionId) {

	    return ResponseEntity.ok(
	        bloomFilter.mightContain(transactionId)
	    );
	}

}
