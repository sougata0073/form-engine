package com.sougata.form_response_service.service;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public interface CommonService {

    <T> T cacheInFlightWrapper(
            String lockName,
            String cacheKey,
            Supplier<CompletableFuture<T>> dbLoaderFn
    );

}
