# Quant Pricing Engine — Java / Spring Boot

> **Quantitative Software Engineering flagship project** — a Java 17 / Spring Boot implementation of core option-pricing models exposed through a REST API, with automated tests and a deployable application artifact.

[GitHub](https://github.com/keitasid/option-pricing-java) · [Author](https://github.com/keitasid)

## Executive Overview

This project demonstrates how quantitative finance models can be turned into **reusable, testable software services**.

It ports a C# quantitative pricing suite to an idiomatic Java/Spring Boot architecture and exposes pricing functionality through REST endpoints.

### What this project demonstrates

- **Quantitative finance**: Black-Scholes, binomial trees and Monte Carlo pricing.
- **Numerical methods**: antithetic variance reduction and confidence intervals.
- **Software engineering**: Java 17, Spring Boot, Maven and layered project structure.
- **API engineering**: REST endpoints for quantitative calculations.
- **Testing**: JUnit 5 tests covering core pricing properties.
- **Cross-language engineering**: transfer of production-oriented C#/.NET patterns into Java/Spring Boot.

## Architecture

```text
                REST CLIENT
                     │
                     ▼
          ┌─────────────────────┐
          │ Spring Boot API     │
          │ PricingController   │
          └──────────┬──────────┘
                     │
          ┌──────────┼──────────┐
          ▼          ▼          ▼
     Black-Scholes  Binomial  Monte Carlo
          │          │          │
          └──────────┼──────────┘
                     ▼
             Price / Greeks /
             CI / Diagnostics
                     │
                     ▼
                JUnit 5 Tests
```

## Models

| Model | Algorithm | Outputs |
|---|---|---|
| `BlackScholes` | Closed-form BSM | Price + Δ, Γ, ν, Θ, ρ |
| `BinomialTree` | Cox-Ross-Rubinstein | European/American price |
| `MonteCarlo` | Antithetic variates | Price + 95% confidence interval |

## REST API

Start the application:

```bash
mvn spring-boot:run
```

Example Black-Scholes request:

```bash
curl "http://localhost:8080/api/v1/price/black-scholes?spot=100&strike=100&rate=0.05&volatility=0.20&timeToMaturity=1.0&type=CALL"
```

Example Monte Carlo request:

```bash
curl "http://localhost:8080/api/v1/price/monte-carlo?spot=100&strike=100&rate=0.05&volatility=0.20&timeToMaturity=1.0&type=CALL&numPaths=100000&seed=42"
```

## Testing

```bash
mvn test
```

The test suite covers key quantitative properties such as Black-Scholes put-call parity, ATM delta and gamma symmetry.

## Build

```bash
mvn clean package
java -jar target/option-pricing-java-1.0.0.jar
```

## C# → Java Engineering Transfer

The project deliberately demonstrates transferability from a C#/.NET production environment to Java/Spring Boot:

| Concern | C# / .NET | Java / Spring Boot |
|---|---|---|
| Type system | Static / nominal | Static / nominal |
| Memory management | GC | GC |
| Concurrency | `Task` / `ThreadPool` | `ExecutorService` / `CompletableFuture` |
| Dependency injection | `IServiceCollection` | Spring DI |
| Build | MSBuild | Maven |
| Immutable data | `record` | `record` |
| Collection processing | LINQ | Streams |

The goal is not language familiarity for its own sake: it is to demonstrate that **quantitative algorithms, API design, testing and engineering patterns transfer across enterprise stacks**.

## Project Structure

```text
option-pricing-java/
├── pom.xml
├── src/main/java/com/keitasid/pricing/
│   ├── OptionPricingJavaApplication.java
│   ├── models/
│   │   ├── BlackScholes.java
│   │   ├── BinomialTree.java
│   │   ├── MonteCarlo.java
│   │   ├── NormalDistribution.java
│   │   └── StandardNormalDistribution.java
│   └── api/
│       └── PricingController.java
└── src/test/java/com/keitasid/pricing/models/
    └── BlackScholesTest.java
```

## Stack

- **Java 17**
- **Spring Boot 3.3**
- **Maven**
- **Spring Web / Validation / Actuator**
- **JUnit 5**

## Why this project matters professionally

This repository is the **software-engineering pillar** of the Quantitative AI portfolio:

**Quantitative Finance × Numerical Methods × API Engineering × Testing × Enterprise Software**

It complements the AI-heavy repositories by demonstrating that the underlying quantitative models can also be engineered as maintainable software components.

## Author

**Sidiki Keita** — Quantitative AI Engineer / Quantitative Finance specialist

- Primary production stack: C#/.NET, Python, VBA
- Quantitative finance: derivatives pricing, risk and systematic trading
- AI/ML: neural pricing, volatility calibration, multi-agent/LLM systems

## References

- Hull, J.C. — *Options, Futures, and Other Derivatives*
- Cox, Ross, Rubinstein (1979) — *Option Pricing: A Simplified Approach*
- Abramowitz & Stegun — *Handbook of Mathematical Functions*
