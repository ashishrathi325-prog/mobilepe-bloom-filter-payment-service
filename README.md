# MobilePe – Bloom Filter Based Payment Processing System

## 1. Project Overview

This project implements a Bloom Filter based payment processing system using Java and Spring Boot.

A Bloom Filter is used to quickly check whether a transaction ID might already exist before querying the MySQL database.

MySQL remains the final source of truth for duplicate transaction prevention.

## 2. Technology Stack

- Java 21
- Spring Boot
- Spring Data JPA
- MySQL
- Maven
- JUnit 5
- Mockito

## 3. Bloom Filter Working

A Bloom Filter is a space-efficient probabilistic data structure.

It provides two possible results:

- **True:** The transaction ID might exist.
- **False:** The transaction ID definitely does not exist.

A false positive is possible, but a correctly maintained Bloom Filter does not produce false negatives.

If the Bloom Filter returns true, the application verifies the transaction ID in MySQL.

## 4. Mathematical Calculations

### Given Values

- Expected number of elements (n) = 1,000,000
- Desired False Positive Probability (p) = 1% = 0.01

### A. Calculate Bit Array Size (m)

Formula:

m = -(n × ln(p)) / (ln 2)²

Substitute the values:

m = -(1,000,000 × ln(0.01)) / (ln 2)²

m = -(1,000,000 × -4.60517) / (0.693147)²

m = 9,585,058.38

Therefore:

**Required Bit Array Size = 9,585,059 bits**

### B. Calculate Number of Hash Functions (k)

Formula:

k = (m / n) × ln 2

Substitute the values:

k = (9,585,059 / 1,000,000) × 0.693147

k = 6.64

Rounding to the nearest integer:

**Number of Hash Functions = 7**

### C. Calculate Memory Requirement

Formula:

Memory = m / 8

Memory = 9,585,059 / 8

Memory = 1,198,132.375 bytes

Approximately:

**Memory Required = 1.14 MiB**

This is the estimated bit-array memory, excluding JVM object overhead.

### D. Calculate False Positive Probability

Formula:

p = (1 - e^(-kn/m))^k

Substitute:

p = (1 - e^(-(7 × 1,000,000)/9,585,059))^7

p ≈ 0.01004

p ≈ 1.004%

Therefore:

**False Positive Probability ≈ 1%**

## 5. Current Application Configuration

The current development configuration uses:

- Bit Array Size = 100,000
- Number of Hash Functions = 7

For the mathematical example above, which assumes 1 million elements and approximately 1% false-positive probability, the recommended configuration is:

- Bit Array Size = 9,585,059
- Number of Hash Functions = 7

The configuration should be adjusted according to the expected number of transactions.

## 6. API Endpoints

Base URL:

`http://localhost:9090`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payments` | Create a payment |
| GET | `/api/payments/{transactionId}` | Get payment details |
| GET | `/api/payments/bloom-filter/check/{transactionId}` | Check transaction ID in Bloom Filter |

### Sample POST Request

```json
{
  "transactionId": "TXN1001",
  "sender": "Ashish",
  "receiver": "Rahul",
  "amount": 500
}
```

## 7. Database Configuration

The application uses MySQL database `payment_db`.

Database credentials should be configured through local environment variables.

Do not commit actual database passwords to GitHub.

## 8. How to Run the Project

1. Install Java and MySQL.
2. Create a database named `payment_db`.
3. Configure local database credentials.
4. Open the project in Spring Tool Suite.
5. Run the Spring Boot application.

Run tests using:

```bash
mvn test
```

## 9. Time and Space Complexity

Let k represent the number of hash functions.

- Add operation: O(k)
- Search operation: O(k)
- Space complexity: O(m) bits

## 10. Thread Safety and Duplicate Prevention

- Bloom Filter operations are synchronized.
- MySQL unique constraint prevents duplicate transaction IDs.
- Database verification is performed when the Bloom Filter indicates that an ID might exist.
- Transaction IDs are added to the Bloom Filter after successful database persistence.
- 

## 11. Limitations and Future Improvements

- The current Bloom Filter is stored in application memory.
- Multiple application instances require a shared or consistently synchronized Bloom Filter.
- Redis-based distributed Bloom Filter support can be added in the future.
- Production database migrations should be managed using tools such as Flyway.
12. Hashing Strategy

The Bloom Filter uses a double hashing technique to generate multiple hash indexes from two independent hash calculations.

Hash Function 1

The first hash function uses Java's built-in "String.hashCode()" method.

int hash1 = value.hashCode();

Hash Function 2

The second hash function uses the FNV-1a hashing algorithm.

It generates another hash value from the transaction ID.

Combined Hash Calculation

The two hash values are combined to generate multiple indexes:

long combinedHash = hash1 + (long) i * hash2;

The final index is calculated using:

int index = (int) Math.floorMod(combinedHash, bitArraySize);

Why Double Hashing?

- Reduces the need to implement multiple independent hash functions.
- Generates multiple indexes efficiently.
- "Math.floorMod()" ensures that the resulting index is non-negative.
- Helps distribute transaction IDs across the bit array.

The same hashing strategy is used during both insertion and lookup to ensure consistent indexes.

---

13. Time and Space Complexity Analysis

Let:

- "m" = Size of the bit array.
- "k" = Number of hash functions.
- "n" = Number of inserted transaction IDs.

Operation| Time Complexity
Add transaction ID| O(k)
Check transaction ID| O(k)
Calculate hash indexes| O(k)
Store Bloom Filter| O(m) bits

Explanation

Insertion – O(k):

For every transaction ID, the application calculates "k" hash indexes and sets the corresponding bits in the BitSet.

Lookup – O(k):

The application calculates the same "k" indexes and checks whether all corresponding bits are set.

Space Complexity – O(m):

The Bloom Filter uses a bit array of size "m", instead of storing complete transaction IDs.

Therefore, its space requirement is approximately "m" bits, excluding object and JVM overhead.

---

14. Thread Safety

The Bloom Filter implementation uses Java's "synchronized" keyword for its main operations.

public synchronized void add(String value) {
    // Set calculated bit positions
}

public synchronized boolean mightContain(String value) {
    // Check calculated bit positions
}

Why Is Thread Safety Important?

In a payment processing system, multiple users may create or check transactions at the same time.

Without synchronization, concurrent operations could interfere with updates to the shared BitSet.

Our Approach

- The "add()" method is synchronized.
- The "mightContain()" method is synchronized.
- Only one thread can execute either synchronized method on the same Bloom Filter instance at a time.
- Database unique constraints provide the final protection against duplicate transaction IDs.

Note: Synchronization protects access to the in-memory Bloom Filter within a single JVM. It does not synchronize separate application instances.

---

15. Distributed System Design

Current Architecture

The current application uses a single Spring Boot instance with a local in-memory Bloom Filter and MySQL database.

Request flow:

1. Client sends a payment request.
2. Spring Boot receives the request.
3. Bloom Filter checks the transaction ID.
4. If the result is true, MySQL verifies whether the transaction ID already exists.
5. If the result is false, the initial duplicate lookup can be skipped.
6. MySQL saves the payment.
7. After successful persistence, the transaction ID is added to the Bloom Filter.
8. The API returns the response.

Future Distributed Architecture

For a production environment with multiple Spring Boot instances, a shared Bloom Filter can be used.

Proposed components:

- API Gateway – Routes incoming requests.
- Multiple Spring Boot instances – Process payment requests.
- Redis – Stores a shared Bloom Filter.
- MySQL – Stores payment records and enforces transaction ID uniqueness.
- Message Queue – Can distribute transaction-created events to update caches or filters.

Distributed Request Flow

1. Client sends a request through the API Gateway.
2. API Gateway routes it to a Spring Boot instance.
3. The instance checks the shared Redis Bloom Filter.
4. If the ID might exist, MySQL verifies it.
5. MySQL's unique constraint prevents duplicate transactions.
6. After a successful database commit, the Bloom Filter is updated.
7. Other instances can use the shared filter.

Important Distributed System Considerations

- The Bloom Filter should be shared or consistently updated across instances.
- Updates should happen after successful database commits.
- A failed or delayed filter update must not cause duplicate payments.
- MySQL unique constraints remain the final source of truth.
- Redis availability and consistency should be considered.
- Message queues or an outbox pattern can help reliably propagate successful transaction events.

Conclusion: A distributed Bloom Filter improves scalability and reduces unnecessary database lookups, while MySQL ensures payment data correctness.
## Author

**Ashish Rathi**
