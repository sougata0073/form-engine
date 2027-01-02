package com.sougata.form_service.service.common;

import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.cache.CommonCacheNames;
import com.sougata.form_service.configuration.AppConfiguration;
import com.sougata.form_service.model.FileType;
import com.sougata.form_service.repository.FileTypeRepository;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommonServiceImpl implements CommonService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final AppConfiguration appConfiguration;
    private final FileTypeRepository fileTypeRepository;

    private final Map<String, Map<String, CompletableFuture<?>>> inFlightMap = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    @Override
    public <T> T cacheInFlightWrapper(
            String lockName,
            String cacheKey,
            Supplier<CompletableFuture<T>> dbLoaderFn
    ) {

        log.info("Cache In Flight Wrapper called with lockName: {}, cacheKey: {}", lockName, cacheKey);

        var cachedResult = redisTemplate.opsForValue().get(cacheKey);

        if (cachedResult != null) {

            log.info("Returning cached result for key: {}", cacheKey);

            return (T) cachedResult;
        }

        log.info("No cached result found for key: {}, proceeding to load from DB", cacheKey);

        var lock = redissonClient.getLock(lockName);

        inFlightMap.compute(lockName, (lockNameMapKey, futureMap) -> {

            var newFutureMap = futureMap == null ? new ConcurrentHashMap<String, CompletableFuture<?>>() : futureMap;

            newFutureMap.computeIfAbsent(cacheKey, key -> {

                log.info("Acquiring lock for key: {} to load data from DB", cacheKey);

                lock.lock();

                log.info("Lock acquired for key: {}, checking cache again before loading from DB", cacheKey);

                var cachedResultAgain = (T) redisTemplate.opsForValue().get(cacheKey);

                if (cachedResultAgain != null) {

                    log.info("Returning result from cache cached by another thread for key: {}", cacheKey);

                    return CompletableFuture.completedFuture(cachedResultAgain);
                }

                log.info("No cached result found for key: {}, loading from DB", cacheKey);

                var dbResult = dbLoaderFn.get();

                log.info("Data loaded from DB for key: {}", cacheKey);

                return dbResult;
            });

            return newFutureMap;
        });

        var future = inFlightMap.get(lockName).get(cacheKey);

        try {

            log.info("Waiting for DB result for key: {}", cacheKey);

            var dbResult = (T) future.join();

            if (dbResult != null) {
                redisTemplate.opsForValue().set(
                        cacheKey,
                        dbResult,
                        Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
                );
            }

            log.info("Returning DB result for key: {}", cacheKey);

            return dbResult;

        } finally {

            log.info("Removing future from in-flight map for key: {}", cacheKey);

            inFlightMap.get(lockName).remove(cacheKey, future);

            if (lock.isHeldByCurrentThread()) {

                log.info("Removing lock for name: {}", lockName);

                lock.unlock();
            }
        }
    }

    @Override
    public FileType getFileTypeByCategory(String category) {

        Supplier<CompletableFuture<FileType>> dbLoaderFn = () -> {
            log.info("Fetching FileType from DB for category: {}", category);

            var result = fileTypeRepository.findByCategory(category);

            log.info("Fetched FileType from DB for category: {}", category);

            return CompletableFuture.completedFuture(result);
        };

        return cacheInFlightWrapper(
                DistributedLockNames.fileTypeDbLoad(category),
                CacheUtil.buildKey(CommonCacheNames.FILE_TYPE, category),
                dbLoaderFn
        );
    }

}
