/*
 * BlackScholesTest.java — JUnit 5 tests with TDD
 */

package com.keitasid.pricing.models;

import com.keitasid.pricing.models.BlackScholes.OptionPrice;
import com.keitasid.pricing.models.BlackScholes.OptionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlackScholesTest {

    private final BlackScholes pricer = new BlackScholes();

    @Test
    @DisplayName("ATM call: S=K=100, r=5%, sigma=20%, T=1 → price ~10.45")
    void atmCallMatchesReference() {
        OptionPrice result = pricer.price(100, 100, 0.05, 0.0, 0.20, 1.0, OptionType.CALL);
        // Reference value (Hull, 9th ed., Example 15.6): 10.4506
        assertEquals(10.4506, result.price(), 0.01);
    }

    @Test
    @DisplayName("ATM put-call parity: C - P = S*exp(-qT) - K*exp(-rT)")
    void putCallParity() {
        double S = 100, K = 100, r = 0.05, q = 0.02, sigma = 0.25, T = 0.5;
        var call = pricer.price(S, K, r, q, sigma, T, OptionType.CALL);
        var put  = pricer.price(S, K, r, q, sigma, T, OptionType.PUT);
        double parityLhs = call.price() - put.price();
        double parityRhs = S * Math.exp(-q * T) - K * Math.exp(-r * T);
        assertEquals(parityRhs, parityLhs, 0.01);
    }

    @Test
    @DisplayName("Deep OTM call: K = 2*S → price < 0.01")
    void deepOtmCallCheap() {
        var result = pricer.price(100, 200, 0.05, 0.0, 0.20, 1.0, OptionType.CALL);
        assertTrue(result.price() < 0.01);
    }

    @Test
    @DisplayName("Delta of ATM call ≈ 0.5 (with no dividends)")
    void atmCallDeltaHalf() {
        var result = pricer.price(100, 100, 0.05, 0.0, 0.20, 1.0, OptionType.CALL);
        assertEquals(0.5, result.delta(), 0.05);
    }

    @Test
    @DisplayName("Gamma is same for call and put (same S,K,r,q,sigma,T)")
    void gammaIsShared() {
        var call = pricer.price(100, 100, 0.05, 0.02, 0.25, 0.5, OptionType.CALL);
        var put  = pricer.price(100, 100, 0.05, 0.02, 0.25, 0.5, OptionType.PUT);
        assertEquals(call.gamma(), put.gamma(), 1e-10);
    }

    @Test
    @DisplayName("Rejects non-positive spot")
    void rejectsNonPositiveSpot() {
        assertThrows(IllegalArgumentException.class,
                () -> pricer.price(0, 100, 0.05, 0.0, 0.20, 1.0, OptionType.CALL));
    }
}
