# Simplified Stock Market

A Java REST API implementing a simplified stock market.
Specification:
- 'Wallet' stores the user's stock.
- 'Bank' stores available stocks and is the only liquidity provider.
- 'Audit log' stores only successful 'buy'/'sell' operations performed on wallets.
- The stock price is fixed and equal to '1'; the application does not model money or account balances.
- There is no order book; every operation is executed immediately.

## Stack
- Java 21
- Spring Boot 3.5.14
- PostgreSQL 16
- Flyway
- JDBC + SQL transactions
- JUnit 5, Mockito, Testcontainers
- Docker Compose: PostgreSQL + 2 application instances + Nginx as a gateway

## Quick Start

Linux/macOS:

```bash
./scripts/run.sh 8080
```

Windows PowerShell:
```powershell
./scripts/run.ps1 -Port 8080
```

After startup, the API will be available at:

```text
http://localhost:8080
```

The port is configurable. Example for port `9090`:

```bash
./scripts/run.sh 9090
```

The platform architecture can be forced with the second parameter if required by the environment:

```bash
./scripts/run.sh 8080 linux/amd64
./scripts/run.sh 8080 linux/arm64
```

PowerShell:

```powershell
./scripts/run.ps1 -Port 8080 -Platform linux/amd64
./scripts/run.ps1 -Port 8080 -Platform linux/arm64
```

Stop the environment:

```bash
docker compose down
```

Fully reset the database state:

```bash
docker compose down -v
```

## Running Tests

Locally, if Maven and Docker are installed:

```bash
mvn test
```

Without a local Maven installation, using a Maven container and the local Docker socket:

```bash
docker run --rm -v /var/run/docker.sock:/var/run/docker.sock -v "$PWD":/workspace -w /workspace maven:3.9.9-eclipse-temurin-21 mvn test
```

Integration tests use Testcontainers and start PostgreSQL in a container.


## Endpoints

### 1. Buy or Sell One Stock

```http
POST /wallets/{wallet_id}/stocks/{stock_name}
Content-Type: application/json

{"type":"buy"}
```

or:

```json
{"type":"sell"}
```

Rules:

- `buy`: decreases the bank stock quantity by `1` and increases the wallet stock quantity by `1`.
- `sell`: decreases the wallet stock quantity by `1` and increases the bank stock quantity by `1`.
- Unsupported stock: `404`.
- No stock available in the bank during `buy`: `400`.
- No stock available in the wallet during `sell`: `400`.
- Successful operation: `200`.
- A wallet is created automatically during a successful operation.

### 2. Get Wallet

```http
GET /wallets/{wallet_id}
```

Example response:

```json
{
  "id": "wallet1",
  "stocks": [
    {
      "name": "stock1",
      "quantity": 99
    },
    {
      "name": "stock2",
      "quantity": 1
    }
  ]
}
```

### 3. Get Quantity of a Specific Stock in a Wallet

```http
GET /wallets/{wallet_id}/stocks/{stock_name}
```

Example response:

```text
99
```

### 4. Get Bank Stock State

```http
GET /stocks
```

Example response:

```json
{
  "stocks": [
    {
      "name": "stock1",
      "quantity": 99
    },
    {
      "name": "stock2",
      "quantity": 1
    }
  ]
}
```

### 5. Set Bank Stock State

```http
POST /stocks
Content-Type: application/json

{
  "stocks": [
    {
      "name": "stock1",
      "quantity": 99
    },
    {
      "name": "stock2",
      "quantity": 1
    }
  ]
}
```

A successful operation returns `200`.

### 6. Audit Log

```http
GET /log
```

Example response:

```json
{
  "log": [
    {
      "type": "buy",
      "wallet_id": "wallet1",
      "stock_name": "stock1"
    },
    {
      "type": "sell",
      "wallet_id": "wallet1",
      "stock_name": "stock1"
    }
  ]
}
```

### 7. Chaos Endpoint

```http
POST /chaos
```

This endpoint kills the application instance that handled the request.