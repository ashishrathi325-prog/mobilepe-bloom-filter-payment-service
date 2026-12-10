package com.example.payment;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import com.example.payment.bloom.BloomFilter;

public class BloomFilterTest {
	@Test
	void testAddAndMightContain() {
		BloomFilter bloomFilter=new BloomFilter(1000,3);
		bloomFilter.add("TXN10001");
		assertTrue(bloomFilter.mightContain("TXN10001"));
	}
	@Test
	void shouldReturnFalseWhenValueIsNotAdded() {
		BloomFilter filter=new BloomFilter(1000,3);
		boolean result =  filter.mightContain("TXN20001");
		assertFalse(result);
		
	}
	@Test
	void shouldHandleMultipleTransaction() {
		BloomFilter filter=new BloomFilter(1000,3);
		filter.add("TXN10001");
		filter.add("TXN10002");
		filter.add("TXN10003");
		
		assertTrue(filter.mightContain("TXN10001"));
		assertTrue(filter.mightContain("TXN10002"));
		assertTrue(filter.mightContain("TXN10003"));
	}
	@Test
	void shouldHandleDuplicateInsertion() {
		BloomFilter filter=new BloomFilter(1000,3);
		filter.add("TXN10001");
		filter.add("TXN10001");
		assertTrue(filter.mightContain("TXN10001"));
		
	}
	@Test
	void shouldThrowExceptionForNullValue() {
		BloomFilter filter=new BloomFilter(1000,3);
		assertThrows(IllegalArgumentException.class,
				()->filter.add(null) );
	}
	
	@Test
	void shouldThrowExceptionForEmptyvalue()
	{	
		BloomFilter filter=new BloomFilter(1000,3);
		assertThrows(IllegalArgumentException.class,
				()->filter.add(""));
	}
	@Test
	void shouldThrowExceptionWhenCheckingNullValue() {
		BloomFilter filter=new BloomFilter(1000,3);
		assertThrows(IllegalArgumentException.class,
				()->filter.mightContain(null));
	}
	@Test
	void shouldThrowExceptionWhenCheckingEmptyValue() {
		BloomFilter filter=new BloomFilter(1000,3);
		assertThrows(
				IllegalArgumentException.class,
				()->filter.mightContain(""));
	}
	@Test
	void shouldDemonstrateFalsePositive()
	{
		//only 1 bit and 1 hash fun
		BloomFilter filter=new BloomFilter(1,1);
		filter.add("TXN10001");
		//this transaction was never Added
		boolean result=filter.mightContain("TXN20001");
		assertTrue(result);
	}
	@Test
	void shouldHandleConcurrentInsertions()throws Exception{
		BloomFilter filter=new BloomFilter(10000,3);
		int totalTransactions=1000;
		int numberOfThreads=10;
		ExecutorService executor=Executors.newFixedThreadPool(numberOfThreads);
		
		List<Future<?>>futures=new ArrayList<>();
		try {
			for(int i=0;i<totalTransactions;i++) {
				final int id=i;
				Future<?>future=executor.submit(()->filter.add("TXN"+id)
						);
				futures.add(future);
				
			}
			
			for(Future<?>future:futures) {
				future.get();
			}
			
			for(int i=0;i<totalTransactions;i++) {
				assertTrue(filter.mightContain("TXN"+i));
			}
			
		} finally {
			executor.shutdown();
		}
		assertTrue(
				executor.awaitTermination(10,TimeUnit.SECONDS));
	}
	
	
	
	
}
