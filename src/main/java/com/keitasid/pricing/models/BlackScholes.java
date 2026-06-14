/*
 * BlackScholes.java — European option pricer (Java port)
 *
 * Java port of the C# Black-Scholes implementation in
 * sidiki-keita/option-pricing-models-suite. Same algorithms, JVM idiomatic.
 *
 * Build: mvn clean package
 * Run:   java -jar target/option-pricing-java-1.0.0.jar
 *        (or POST to /api/v1/price/black-scholes)
 *
 * This file is part of the Java ramp-up proof for ING Hubs Poland
 * Quantitative Developer — Pricing Tribe application (June 2026).
 */

package com.keitasid.pricing.models;

import org.springframework.stereotype.Service;

/**
 * Black-Scholes-Merton European option pricer.
 *
 * Closed-form pricing for European calls and puts on a non-dividend-paying
 * underlying. Returns price and full Greeks vector (Delta, Gamma, Vega, Theta, Rho).
 *
 * Math:
 *   d1 = (ln(S/K) + (r + 0.5*sigma^2)*T) / (sigma * sqrt(T))
 *   d2 = d1 - sigma * sqrt(T)
 *   Call = S*N(d1) - K*exp(-rT)*N(d2)
 *   Put  = K*exp(-rT)*N(-d2) - S*N(-d1)
 *
 * Greek formulas follow standard BSM closed-form derivatives.
 */
@Service
public class BlackScholes {

    private final NormalDistribution normal = new StandardNormalDistribution();

    public OptionPrice price(double spot, double strike, double rate,
                             double dividendYield, double volatility,
                             double timeToMaturity, OptionType type) {
        validateInputs(spot, strike, volatility, timeToMaturity);

        double sqrtT = Math.sqrt(timeToMaturity);
        double d1 = (Math.log(spot / strike)
                + (rate - dividendYield + 0.5 * volatility * volatility) * timeToMaturity)
                / (volatility * sqrtT);
        double d2 = d1 - volatility * sqrtT;

        double discount = Math.exp(-rate * timeToMaturity);
        double divDiscount = Math.exp(-dividendYield * timeToMaturity);

        double price;
        double delta;
        double theta;
        double rho;

        if (type == OptionType.CALL) {
            price = spot * divDiscount * normal.cdf(d1) - strike * discount * normal.cdf(d2);
            delta = divDiscount * normal.cdf(d1);
            theta = (-spot * divDiscount * normal.pdf(d1) * volatility / (2.0 * sqrtT)
                    - rate * strike * discount * normal.cdf(d2)
                    + dividendYield * spot * divDiscount * normal.cdf(d1)) / 365.0;
            rho = strike * timeToMaturity * discount * normal.cdf(d2) / 100.0;
        } else {
            price = strike * discount * normal.cdf(-d2) - spot * divDiscount * normal.cdf(-d1);
            delta = -divDiscount * normal.cdf(-d1);
            theta = (-spot * divDiscount * normal.pdf(d1) * volatility / (2.0 * sqrtT)
                    + rate * strike * discount * normal.cdf(-d2)
                    - dividendYield * spot * divDiscount * normal.cdf(-d1)) / 365.0;
            rho = -strike * timeToMaturity * discount * normal.cdf(-d2) / 100.0;
        }

        double gamma = divDiscount * normal.pdf(d1) / (spot * volatility * sqrtT);
        double vega = spot * divDiscount * normal.pdf(d1) * sqrtT / 100.0;

        return new OptionPrice(price, delta, gamma, vega, theta, rho);
    }

    private void validateInputs(double spot, double strike, double volatility, double timeToMaturity) {
        if (spot <= 0.0) throw new IllegalArgumentException("spot must be > 0");
        if (strike <= 0.0) throw new IllegalArgumentException("strike must be > 0");
        if (volatility <= 0.0) throw new IllegalArgumentException("volatility must be > 0");
        if (timeToMaturity <= 0.0) throw new IllegalArgumentException("timeToMaturity must be > 0");
    }

    public enum OptionType { CALL, PUT }

    /** Immutable Greeks vector. */
    public record OptionPrice(double price, double delta, double gamma,
                              double vega, double theta, double rho) { }
}
