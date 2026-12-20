package com.sougata.form_service.service.common;

import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.cache.CommonCacheNames;
import com.sougata.form_service.configuration.AppConfiguration;
import com.sougata.form_service.model.FileType;
import com.sougata.form_service.repository.FileTypeRepository;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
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

        var cachedResult = redisTemplate.opsForValue().get(cacheKey);

        if (cachedResult != null) {
            return (T) cachedResult;
        }

        var lock = redissonClient.getLock(lockName);

        inFlightMap.compute(lockName, (lockNameMapKey, futureMap) -> {

            var newFutureMap = futureMap == null ? new ConcurrentHashMap<String, CompletableFuture<?>>() : futureMap;

            newFutureMap.computeIfAbsent(cacheKey, key -> {

                lock.lock();

                var cachedResultAgain = (T) redisTemplate.opsForValue().get(cacheKey);

                if (cachedResultAgain != null) {
                    return CompletableFuture.completedFuture(cachedResultAgain);
                }

                return dbLoaderFn.get();
            });

            return newFutureMap;
        });

        var future = inFlightMap.get(lockName).get(cacheKey);

        try {

            var dbResult = (T) future.join();

            if (dbResult != null) {
                redisTemplate.opsForValue().set(
                        cacheKey,
                        dbResult,
                        Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
                );
            }

            return dbResult;

        } finally {

            inFlightMap.get(lockName).remove(cacheKey, future);

            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public FileType getFileTypeByCategory(String category) {

        Supplier<CompletableFuture<FileType>> dbLoaderFn = () ->
                CompletableFuture.completedFuture(fileTypeRepository.findByCategory(category));

        return cacheInFlightWrapper(
                DistributedLockNames.fileTypeDbLoad(category),
                CacheUtil.buildKey(CommonCacheNames.FILE_TYPE, category),
                dbLoaderFn
        );
    }

}
