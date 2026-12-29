package com.sshakusora.shadowsandpetals.common.seed.planting;

import java.util.List;
import java.util.Objects;

/**
 * Ordered continuation of planting interceptors.
 *
 * <p>Calling {@link #proceed(PlantingContext)} invokes the next interceptor. Reaching
 * the end of the chain allows planting.</p>
 */
@FunctionalInterface
public interface PlantingChain {
    PlantingResult proceed(PlantingContext context);

    static PlantingChain of(List<PlantingInterceptor> interceptors) {
        Objects.requireNonNull(interceptors, "interceptors");
        return at(List.copyOf(interceptors), 0);
    }

    static PlantingChain of(PlantingInterceptor... interceptors) {
        Objects.requireNonNull(interceptors, "interceptors");
        return of(List.of(interceptors));
    }

    private static PlantingChain at(List<PlantingInterceptor> interceptors, int index) {
        if (index >= interceptors.size()) {
            return context -> PlantingResult.ALLOW;
        }
        PlantingChain next = at(interceptors, index + 1);
        return context -> interceptors.get(index).intercept(context, next);
    }
}
