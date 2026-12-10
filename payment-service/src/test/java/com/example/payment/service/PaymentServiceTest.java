package com.example.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.payment.bloom.BloomFilter;
import com.example.payment.entity.Payment;
import com.example.payment.exceptioin.DuplicateTransactionException;
import com.example.payment.exceptioin.PaymentNotFoundException;
import com.example.payment.repository.PaymentRepository;
@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {
	@Mock
	private PaymentRepository repo;
	@Mock
	private BloomFilter bloomFilter;
	@InjectMocks
	private PaymentService service;
	
	private Payment payment;
	@BeforeEach
	void setUp() {
		payment =new Payment();
		payment.setTransactionId("TXN1001");
		payment.setSender("Ashish");
		payment.setReceiver("Harsh");
		payment.setAmount(new BigDecimal("500"));
		
		
	}
	@Test
	void shouldRejectDuplicateTransaction() {

	    Payment p = payment;

	    when(bloomFilter.mightContain("TXN1001"))
	            .thenReturn(true);

	    when(repo.existsByTransactionId("TXN1001"))
	            .thenReturn(true);

	    assertThrows(
	        DuplicateTransactionException.class,
	        () -> service.createPayment(p)
	    );

	    verify(repo).existsByTransactionId("TXN1001");
	    verify(repo, never()).saveAndFlush(any());
	}

@Test
void shouldRejectDuplicateTaansaction() {

    when(bloomFilter.mightContain("TXN1001"))
            .thenReturn(true);

    when(repo.existsByTransactionId("TXN1001"))
            .thenReturn(true);

    assertThrows(
        DuplicateTransactionException.class,
        () -> service.createPayment(payment)
    );

    verify(repo).existsByTransactionId("TXN1001");
    verify(repo, never()).saveAndFlush(any());
}

	@Test
	void shouldRejectInvalidAmount() {
		payment.setAmount(BigDecimal.ZERO);
		assertThrows(
				IllegalArgumentException.class,
				()->service.createPayment(payment));
	}
	@Test
	void shouldGetPaymentSuccessfully() {
		when(repo.findByTransactionId("TXN1001"))
		.thenReturn(Optional.of(payment));
		
		Payment result=service.getPyament("TXN1001");
		assertEquals("TXN1001",result.getTransactionId());
	}
	@Test
	void shouldThrowExceptionWhenPaymentNotFound() {
		when(repo.findByTransactionId("TXN9999"))
		.thenReturn(Optional.empty());
		assertThrows(
				PaymentNotFoundException.class,()->service.getPyament("TXN9999"));
		
	}
	@Test
	void shouldRejectEmptyTransactionId() {
		Payment p = payment;
		p.setTransactionId("");
		
		assertThrows(IllegalArgumentException.class,()->service.createPayment(p));
		
	}
	@Test
	void shouldRejectMissingSender() {
		Payment p= payment;
		p.setSender(null);
		assertThrows(IllegalArgumentException.class,()->service.createPayment(p));
	}
	@Test
	void shouldRejectNegativeAmount() {
		Payment p=payment;
		p.setAmount(new BigDecimal("-100"));
		assertThrows(IllegalArgumentException.class,()->service.createPayment(p));
	}
	

}
