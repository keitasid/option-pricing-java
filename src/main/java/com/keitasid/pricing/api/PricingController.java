/*
 * PricingController.java — Spring Boot REST controller
 *
 * Exposes the pricing models as a JSON HTTP API.
 * Endpoints: /api/v1/price/black-scholes, /api/v1/price/binomial,
 *            /api/v1/price/monte-carlo, /api/v1/price/greeks
 *
 * This is the JVM-idiomatic equivalent of the C# console app in
 * sidiki-keita/option-pricing-models-suite — same algorithms, REST surface.
 */

package com.keitasid.pricing.api;

import com.keitasid.pricing.models.BlackScholes;
import com.keitasid.pricing.models.BlackScholes.OptionType;
import com.keitasid.pricing.models.BinomialTree;
import com.keitasid.pricing.models.MonteCarlo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/v1/price")
@CrossOrigin(origins = "*")
public class PricingController {

    private final BlackScholes blackScholes;
    private final BinomialTree binomialTree;
    private final MonteCarlo monteCarlo;

    public PricingController(BlackScholes blackScholes,
                             BinomialTree binomialTree,
                             MonteCarlo monteCarlo) {
        this.blackScholes = blackScholes;
        this.binomialTree = binomialTree;
        this.monteCarlo = monteCarlo;
    }

    /** Black-Scholes closed-form price + Greeks. */
    @GetMapping("/black-scholes")
    public ResponseEntity<BlackScholes.OptionPrice> blackScholes(
            @RequestParam double spot,
            @RequestParam double strike,
            @RequestParam double rate,
            @RequestParam(defaultValue = "0.0") double dividendYield,
            @RequestParam double volatility,
            @RequestParam double timeToMaturity,
            @RequestParam @NotNull OptionType type) {
        var result = blackScholes.price(spot, strike, rate, dividendYield,
                volatility, timeToMaturity, type);
        return ResponseEntity.ok(result);
    }

    /** Binomial tree (European or American). */
    @GetMapping("/binomial")
    public ResponseEntity<Double> binomial(
            @RequestParam double spot,
            @RequestParam double strike,
            @RequestParam double rate,
            @RequestParam(defaultValue = "0.0") double dividendYield,
            @RequestParam double volatility,
            @RequestParam double timeToMaturity,
            @RequestParam @NotNull OptionType type,
            @RequestParam(defaultValue = "500") int steps,
            @RequestParam(defaultValue = "false") boolean american) {
        double price = american
                ? binomialTree.priceAmerican(spot, strike, rate, dividendYield,
                        volatility, timeToMaturity, type, steps)
                : binomialTree.priceEuropean(spot, strike, rate, dividendYield,
                        volatility, timeToMaturity, type, steps);
        return ResponseEntity.ok(price);
    }

    /** Monte Carlo European with antithetic variates. */
    @GetMapping("/monte-carlo")
    public ResponseEntity<MonteCarlo.Result> monteCarlo(
            @RequestParam double spot,
            @RequestParam double strike,
            @RequestParam double rate,
            @RequestParam(defaultValue = "0.0") double dividendYield,
            @RequestParam double volatility,
            @RequestParam double timeToMaturity,
            @RequestParam @NotNull OptionType type,
            @RequestParam(defaultValue = "100000") int numPaths,
            @RequestParam(defaultValue = "42") long seed) {
        var result = monteCarlo.priceEuropean(spot, strike, rate, dividendYield,
                volatility, timeToMaturity, type, numPaths, seed);
        return ResponseEntity.ok(result);
    }
}
