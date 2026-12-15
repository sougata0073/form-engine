package com.sougata.form_service.service.common;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public interface CommonService {

    <T> T cacheInFlightWrapper(
            String lockName,
            String cacheKey,
            Supplier<CompletableFuture<T>> dbLoaderFn
    );

}
