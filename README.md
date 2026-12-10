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

## 11. Limitations and Future Improvements

- The current Bloom Filter is stored in application memory.
- Multiple application instances require a shared or consistently synchronized Bloom Filter.
- Redis-based distributed Bloom Filter support can be added in the future.
- Production database migrations should be managed using tools such as Flyway.

## Author

**Ashish Rathi**
