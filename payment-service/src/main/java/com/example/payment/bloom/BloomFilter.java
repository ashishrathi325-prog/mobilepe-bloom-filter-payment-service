package com.example.payment.bloom;
import java.util.*;
public class BloomFilter {
	private final BitSet bitSet;
	private final int bitArraySize;
	private final int numberOfHashFunctions;
	public BloomFilter(int bitArraySize, int numberOfHashFunctions) {
		if(bitArraySize<=0|| numberOfHashFunctions<=0) {
			throw new IllegalArgumentException("Size and hash function must be positive ");
			
		}
		
		this.bitArraySize = bitArraySize;
		this.numberOfHashFunctions = numberOfHashFunctions;
		this.bitSet=new BitSet(bitArraySize);
	}
	public synchronized void add(String value) {
		if(value==null||value.isEmpty()) {
			throw new IllegalArgumentException("Value can not be null or empty");
			
		}
		for(int i=0;i<numberOfHashFunctions;i++) {
			int index=getHashIndex(value,i);
			bitSet.set(index);
		}
	}
	private int getHashIndex(String value,int iteration) {
		int hash1=value.hashCode();
		int hash2=0x811c9dc5;
		for(int i=0;i<value.length();i++) {
			hash2^=value.charAt(i);
			hash2*=0x01000193;
			
		}
		if(hash2==0) {
			hash2=1;
			
		}
		long combinedHash=(long)hash1+(long)iteration*hash2;
		return(int)Math.floorMod(combinedHash,(long)bitArraySize);
	}
	public synchronized boolean mightContain(String value) {
		if(value==null||value.isEmpty()) {
			throw new IllegalArgumentException("value cannot be null or empty");
			
		}
		for(int i=0;i<numberOfHashFunctions;i++) {
			int index=getHashIndex(value,i); 
				if(!bitSet.get(index)) {
					return false;
				}
		}
		return true;
				
	}
	

}
