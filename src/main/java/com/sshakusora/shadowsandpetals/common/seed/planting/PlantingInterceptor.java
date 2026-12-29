package com.sshakusora.shadowsandpetals.common.seed.planting;

import java.util.Objects;

/**
 * Rule evaluated before a seed plants its crop.
 *
 * <p>An interceptor can short-circuit with {@link PlantingResult#ALLOW} or
 * {@link PlantingResult#DENY}, or delegate to the remaining rules by calling
 * {@code chain.proceed(context)}.</p>
 */
@FunctionalInterface
public interface PlantingInterceptor {
    PlantingResult intercept(PlantingContext context, PlantingChain chain);

    /**
     * Runs this rule first and {@code next} when this rule delegates to the chain.
     */
    default PlantingInterceptor andThen(PlantingInterceptor next) {
        Objects.requireNonNull(next, "next");
        return (context, chain) ->
                intercept(context, nextContext -> next.intercept(nextContext, chain));
    }
}
