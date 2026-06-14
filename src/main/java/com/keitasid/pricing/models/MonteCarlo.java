/*
 * MonteCarlo.java — Monte Carlo European option pricer
 *
 * Java port of the C# Monte Carlo implementation. Uses antithetic
 * variates for variance reduction. Same RNG seed strategy for
 * reproducibility (deterministic across runs).
 */

package com.keitasid.pricing.models;

import org.springframework.stereotype.Service;

import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

import static com.keitasid.pricing.models.BlackScholes.OptionType;

/**
 * Monte Carlo European option pricer with antithetic variates.
 *
 * Math (GBM under risk-neutral measure, continuous dividend yield q):
 *   S_T = S_0 * exp((r - q - 0.5*sigma^2)*T + sigma*sqrt(T)*Z),  Z ~ N(0,1)
 *   Call = exp(-rT) * E[max(S_T - K, 0)]
 *
 * Antithetic variance reduction: for each Z, also use -Z, average the
 * two payoffs. Standard error drops ~sqrt(2)x for the same path count.
 */
@Service
public class MonteCarlo {

    public Result priceEuropean(double spot, double strike, double rate,
                                double dividendYield, double volatility,
                                double timeToMaturity, OptionType type,
                                int numPaths, long seed) {
        if (numPaths < 1) throw new IllegalArgumentException("numPaths must be >= 1");

        RandomGenerator rng = RandomGeneratorFactory.of("L64X128MixRandom")
                .create(seed);

        double dt = timeToMaturity;
        double drift = (rate - dividendYield - 0.5 * volatility * volatility) * dt;
        double diffusion = volatility * Math.sqrt(dt);
        double discount = Math.exp(-rate * dt);

        double sumPayoff = 0.0;
        double sumPayoffSq = 0.0;

        for (int i = 0; i < numPaths; i++) {
            double z = rng.nextGaussian();
            double stUp = spot * Math.exp(drift + diffusion * z);
            double stDown = spot * Math.exp(drift - diffusion * z);

            double payoffUp = payoff(stUp, strike, type);
            double payoffDown = payoff(stDown, strike, type);
            double payoffAvg = 0.5 * (payoffUp + payoffDown);

            sumPayoff += payoffAvg;
            sumPayoffSq += payoffAvg * payoffAvg;
        }

        double mean = sumPayoff / numPaths;
        double price = discount * mean;
        double variance = (sumPayoffSq / numPaths - mean * mean) / numPaths;
        double stdError = discount * Math.sqrt(variance);
        double ci95Low = price - 1.96 * stdError;
        double ci95High = price + 1.96 * stdError;

        return new Result(price, stdError, ci95Low, ci95High, numPaths);
    }

    private double payoff(double spot, double strike, OptionType type) {
        return type == OptionType.CALL
                ? Math.max(spot - strike, 0.0)
                : Math.max(strike - spot, 0.0);
    }

    public record Result(double price, double stdError,
                         double ci95Low, double ci95High, int paths) { }
}
