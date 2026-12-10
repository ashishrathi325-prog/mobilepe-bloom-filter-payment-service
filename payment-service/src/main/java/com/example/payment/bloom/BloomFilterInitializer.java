package com.example.payment.bloom;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.payment.repository.PaymentRepository;
@Component
public class BloomFilterInitializer  implements CommandLineRunner{
	private final PaymentRepository repository;
    private final BloomFilter bloomFilter;

    public BloomFilterInitializer(
            PaymentRepository repository,
            BloomFilter bloomFilter) {
        this.repository = repository;
        this.bloomFilter = bloomFilter;
    }

    @Override
    public void run(String... args) {
        repository.findAll().forEach(payment ->
            bloomFilter.add(payment.getTransactionId())
        );

        System.out.println("Bloom Filter initialized successfully!");
    }

}
