/*
 * StandardNormalDistribution.java — N(0,1) CDF and PDF
 *
 * Abramowitz &amp; Stegun 26.2.17 approximation (max error ~7.5e-8).
 * No external dependency — pure JDK 17.
 */

package com.keitasid.pricing.models;

import org.springframework.stereotype.Service;

/** Standard normal CDF/PDF via A&amp;S polynomial approximation. */
@Service
public class StandardNormalDistribution implements NormalDistribution {

    private static final double A1 =  0.254829592;
    private static final double A2 = -0.284496736;
    private static final double A3 =  1.421413741;
    private static final double A4 = -1.453152027;
    private static final double A5 =  1.061405429;
    private static final double P  =  0.3275911;
    private static final double INV_SQRT_2 = 0.7071067811865475;

    @Override
    public double cdf(double x) {
        // Save the sign of x
        int sign = x < 0 ? -1 : 1;
        double absX = Math.abs(x) / Math.sqrt(2.0);

        // A&amp;S 7.1.26
        double t = 1.0 / (1.0 + P * absX);
        double y = 1.0 - (((((A5 * t + A4) * t) + A3) * t + A2) * t + A1) * t * Math.exp(-absX * absX);

        return 0.5 * (1.0 + sign * y);
    }

    @Override
    public double pdf(double x) {
        return Math.exp(-0.5 * x * x) / Math.sqrt(2.0 * Math.PI);
    }
}
