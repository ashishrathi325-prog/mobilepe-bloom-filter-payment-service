package com.example.payment.bloom;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BloomFilterConfig {
	@Bean
	public BloomFilter bloomFilter() {
		return new BloomFilter(100000,7);
	}

}
