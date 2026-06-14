/*
 * BinomialTree.java — Cox-Ross-Rubinstein binomial tree pricer
 *
 * Java port of the C# Binomial Tree implementation in
 * sidiki-keita/option-pricing-models-suite. Same CRR backward-induction
 * algorithm, JVM idiomatic, no external quant libs.
 */

package com.keitasid.pricing.models;

import org.springframework.stereotype.Service;

import static com.keitasid.pricing.models.BlackScholes.OptionType;

/**
 * Cox-Ross-Rubinstein binomial tree for European &amp; American options.
 *
 * Builds a recombining tree of N steps backward from maturity, then
 * back-induces the option value. For American options, applies the
 * early-exercise check at each node.
 *
 * Math:
 *   u = exp(sigma * sqrt(dt)),  d = 1/u
 *   p = (exp((r - q) * dt) - d) / (u - d)
 *   V_N(i) = max(S_N(i) - K, 0) for calls
 *   V_j(i) = exp(-r * dt) * (p * V_{j+1}(i) + (1-p) * V_{j+1}(i+1))
 *   American: V_j(i) = max(intrinsic, European value)
 */
@Service
public class BinomialTree {

    private final BlackScholes blackScholes = new BlackScholes();

    public double priceEuropean(double spot, double strike, double rate,
                                double dividendYield, double volatility,
                                double timeToMaturity, OptionType type, int steps) {
        return priceTree(spot, strike, rate, dividendYield, volatility,
                timeToMaturity, type, steps, false);
    }

    public double priceAmerican(double spot, double strike, double rate,
                                double dividendYield, double volatility,
                                double timeToMaturity, OptionType type, int steps) {
        return priceTree(spot, strike, rate, dividendYield, volatility,
                timeToMaturity, type, steps, true);
    }

    private double priceTree(double spot, double strike, double rate,
                             double dividendYield, double volatility,
                             double timeToMaturity, OptionType type,
                             int steps, boolean american) {
        if (steps < 1) throw new IllegalArgumentException("steps must be >= 1");
        if (steps > 5000) throw new IllegalArgumentException("steps must be <= 5000 (perf guard)");

        double dt = timeToMaturity / steps;
        double u = Math.exp(volatility * Math.sqrt(dt));
        double d = 1.0 / u;
        double a = Math.exp((rate - dividendYield) * dt);
        double p = (a - d) / (u - d);
        double discount = Math.exp(-rate * dt);

        double[] values = new double[steps + 1];
        for (int i = 0; i <= steps; i++) {
            double st = spot * Math.pow(u, steps - i) * Math.pow(d, i);
            values[i] = intrinsic(st, strike, type);
        }

        for (int j = steps - 1; j >= 0; j--) {
            for (int i = 0; i <= j; i++) {
                double continuation = discount * (p * values[i] + (1.0 - p) * values[i + 1]);
                if (american) {
                    double st = spot * Math.pow(u, j - i) * Math.pow(d, i);
                    values[i] = Math.max(continuation, intrinsic(st, strike, type));
                } else {
                    values[i] = continuation;
                }
            }
        }
        return values[0];
    }

    private double intrinsic(double spot, double strike, OptionType type) {
        return type == OptionType.CALL
                ? Math.max(spot - strike, 0.0)
                : Math.max(strike - spot, 0.0);
    }
}
