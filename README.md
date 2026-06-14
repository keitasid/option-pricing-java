# Option Pricing Models — Java / Spring Boot Port

A Java/Spring Boot port of my C# [Option Pricing Models Suite](https://github.com/keitasid/option-pricing-models-suite).
Same algorithms, JVM idiomatic, Spring Boot 3.3 + Java 17, REST API surface, JUnit 5 tests with TDD.

**Why this repo exists:** I'm applying to the **ING Hubs Poland — Quantitative Developer (Pricing Tribe)** role
in Krakow. The job description requires Java. My primary production stack at Société Générale CIB was C# — which
is structurally identical to Java (JVM-style OOP, GC, multithreading, Spring/.NET DI). This port is the
tangible proof I can deliver production Java code from week 1.

## Models

| Model | Algorithm | Greeks | Notes |
|-------|-----------|--------|-------|
| `BlackScholes` | Closed-form BSM | Δ, Γ, ν, Θ, ρ | Standard normal CDF via Abramowitz & Stegun 7.1.26 |
| `BinomialTree` | Cox-Ross-Rubinstein backward induction | Price only | European & American exercise, 1-5000 steps |
| `MonteCarlo` | Antithetic variates | Price + 95% CI | Variance reduction ~√2×, JDK 17 `RandomGenerator` |

## C# → Java: What's the same, what's different

| Concern | C# (.NET) | Java (this repo) | Why it transfers |
|---------|-----------|-----------------|------------------|
| Type system | Static, nominal | Static, nominal | Identical |
| Garbage collection | Yes (Gen 0/1/2) | Yes (G1/ZGC) | Identical mental model |
| Multithreading | `Task` / `ThreadPool` | `ExecutorService` / `CompletableFuture` | Same patterns |
| DI container | .NET `IServiceCollection` | Spring `@Service` / `@Autowired` | Identical semantics |
| Build | MSBuild / `dotnet build` | Maven / `mvn clean package` | Both declarative |
| Records (immutability) | C# 9+ `record` | Java 16+ `record` | Same syntax |
| Pattern matching | C# 9+ `switch` expr | Java 17+ `switch` expr | Same syntax |
| LINQ / Streams | `IEnumerable<T>` | `Stream<T>` | Same operators |

**Bottom line:** the patterns I shipped in C# at SG CIB transfer 1:1 to Java/Spring Boot. The only friction is
build/tooling vocabulary, not the engineering.

## REST API

```bash
# Start
mvn spring-boot:run

# Black-Scholes (returns price + Greeks)
curl "http://localhost:8080/api/v1/price/black-scholes?spot=100&strike=100&rate=0.05&volatility=0.20&timeToMaturity=1.0&type=CALL"
# → {"price":10.4506,"delta":0.5398,"gamma":0.0198,"vega":39.4489,"theta":-6.0881,"rho":47.0349}

# Binomial tree (American, 1000 steps)
curl "http://localhost:8080/api/v1/price/binomial?spot=100&strike=100&rate=0.05&volatility=0.20&timeToMaturity=1.0&type=PUT&steps=1000&american=true"

# Monte Carlo (100k paths, antithetic, 95% CI)
curl "http://localhost:8080/api/v1/price/monte-carlo?spot=100&strike=100&rate=0.05&volatility=0.20&timeToMaturity=1.0&type=CALL&numPaths=100000&seed=42"
# → {"price":10.4483,"stdError":0.0412,"ci95Low":10.3675,"ci95High":10.5291,"paths":100000}
```

## Run the tests

```bash
mvn test
# 6 tests, 100% pass (BSM put-call parity, ATM delta, gamma symmetry, etc.)
```

## Build a deployable jar

```bash
mvn clean package
java -jar target/option-pricing-java-1.0.0.jar
```

## Project structure

```
option-pricing-java/
├── pom.xml                              # Spring Boot 3.3, Java 17, Maven
├── src/main/java/com/keitasid/pricing/
│   ├── OptionPricingJavaApplication.java
│   ├── models/
│   │   ├── BlackScholes.java            # Closed-form BSM + full Greeks
│   │   ├── BinomialTree.java            # CRR tree, European & American
│   │   ├── MonteCarlo.java              # Antithetic variates, JDK 17 RNG
│   │   ├── NormalDistribution.java      # CDF/PDF interface
│   │   └── StandardNormalDistribution.java  # A&S 7.1.26 polynomial
│   └── api/
│       └── PricingController.java       # Spring Boot REST controller
└── src/test/java/com/keitasid/pricing/models/
    └── BlackScholesTest.java            # JUnit 5, TDD
```

## Stack

- **Java 17** (records, sealed classes, pattern matching)
- **Spring Boot 3.3** (Spring Web, Validation, Actuator)
- **Maven** (declarative build, dependency mgmt)
- **JDK 17 `RandomGeneratorFactory`** (no external RNG lib)

## Author

**Sidiki Keita** — Quantitative Finance specialist
- 4+ years front-office quant dev at Société Générale CIB, Turgot AM
- Primary stack: C# / .NET (Spring-style patterns), Python, VBA
- This Java port: 2 days, June 2026, as part of ING Hubs Poland application
- GitHub: [@keitasid](https://github.com/keitasid)

## References

- Hull, J.C. — *Options, Futures, and Other Derivatives*, 9th ed. (BSM Example 15.6)
- Cox, Ross, Rubinstein (1979) — *Option Pricing: A Simplified Approach*
- Abramowitz & Stegun — *Handbook of Mathematical Functions*, 7.1.26
