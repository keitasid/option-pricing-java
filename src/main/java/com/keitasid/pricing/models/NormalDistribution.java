/* NormalDistribution.java — interface for CDF/PDF */
package com.keitasid.pricing.models;

public interface NormalDistribution {
    double cdf(double x);
    double pdf(double x);
}
