package com.sougata.auth_service.service;

import com.sougata.auth_service.configuration.AppConfiguration;
import com.sougata.auth_service.repository.UserRepository;
import com.sougata.auth_service.util.CacheUtil;
import com.sougata.auth_service.util.MappingUtil;
import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.UserIdType;
import com.sougata.form_engine.constant.cache.AuthCacheNames;
import com.sougata.form_engine.dto.user.UserSummariesDto;
import com.sougata.form_engine.dto.user.UserSummaryDto;
import com.sougata.form_engine.exception.UserNotFoundException;
import com.sougata.form_engine.projection.UserProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class UserService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final UserRepository userRepository;
    private final AppConfiguration appConfiguration;
    private final CommonService commonService;

    public UserSummaryDto getUserSummary(String id, UserIdType userIdType) {

        String userSummaryDbLoadLockName = DistributedLockNames.userSummaryDbLoad(id, userIdType);
        String userSummaryCacheKey = CacheUtil.buildKey(AuthCacheNames.USER_SUMMARY, userIdType.name() + "=" + id);

        var cachedUserSummary = (UserSummaryDto) redisTemplate.opsForValue().get(userSummaryCacheKey);

        if (cachedUserSummary != null) {
            return cachedUserSummary;
        }

        UserSummaryDto userSummary = null;

        switch (userIdType) {
            case ID -> userSummary = commonService.cacheInFlightWrapper(
                    userSummaryDbLoadLockName,
                    userSummaryCacheKey,
                    () -> {
                        var userProjection = userRepository.findUserById(UUID.fromString(id));
                        return CompletableFuture.completedFuture(
                                userProjection == null ? null : MappingUtil.userProjectionToSummaryDto(userProjection)
                        );
                    }
            );
            case EMAIL -> userSummary = commonService.cacheInFlightWrapper(
                    userSummaryDbLoadLockName,
                    userSummaryCacheKey,
                    () -> {
                        var userProjection = userRepository.findUserByEmail(id);
                        return CompletableFuture.completedFuture(
                                userProjection == null ? null : MappingUtil.userProjectionToSummaryDto(userProjection)
                        );
                    }
            );
            case GOOGLE_ID -> userSummary = commonService.cacheInFlightWrapper(
                    userSummaryDbLoadLockName,
                    userSummaryCacheKey,
                    () -> {
                        var userProjection = userRepository.findUserByGoogleId(id);
                        return CompletableFuture.completedFuture(
                                userProjection == null ? null : MappingUtil.userProjectionToSummaryDto(userProjection)
                        );
                    }
            );
        }

        if (userSummary == null) {
            throw new UserNotFoundException(
                    String.format("User not found with %s: %s", userIdType.name(), id)
            );
        }

        return userSummary;
    }

    @SuppressWarnings("unchecked")
    public UserSummariesDto getUserSummaries(List<String> ids, UserIdType userIdType) {

        var userIdCacheKeys = ids
                .stream()
                .map(id -> CacheUtil.buildKey(
                        AuthCacheNames.USER_SUMMARY,
                        userIdType.name() + "=" + id
                )).toList();

        var cachedUserSummaries = redisTemplate
                .opsForValue()
                .multiGet(userIdCacheKeys)
                .stream()
                .map(obj -> (UserSummaryDto) obj)
                .toList();

        var dbUserIds = new ArrayList<String>();

        for (int i = 0; i < ids.size(); i++) {
            if (cachedUserSummaries.get(i) == null) {
                dbUserIds.add(ids.get(i));
            }
        }

        List<UserProjection> dbUserSummaries;

        switch (userIdType) {
            case ID ->
                    dbUserSummaries = userRepository.findUsersByIdIn(dbUserIds.stream().map(UUID::fromString).toList());
            case EMAIL -> dbUserSummaries = userRepository.findUsersByEmailIn(dbUserIds);
            case GOOGLE_ID -> dbUserSummaries = userRepository.findUsersByGoogleIdIn(dbUserIds);
            default -> dbUserSummaries = List.of();
        }

        var keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        var valueSerializer = (RedisSerializer<Object>) redisTemplate.getValueSerializer();

        redisTemplate.executePipelined((RedisCallback<?>) connection -> {

            dbUserSummaries.forEach(userSummaryProjection -> {
                byte[] keyUserId = keySerializer.serialize(CacheUtil.buildKey(AuthCacheNames.USER_SUMMARY, UserIdType.ID.name() + "=" + userSummaryProjection.getId()));
                byte[] keyEmail = keySerializer.serialize(CacheUtil.buildKey(AuthCacheNames.USER_SUMMARY, UserIdType.EMAIL.name() + "=" + userSummaryProjection.getEmail()));
                byte[] keyGoogleId = keySerializer.serialize(CacheUtil.buildKey(AuthCacheNames.USER_SUMMARY, UserIdType.GOOGLE_ID.name() + "=" + userSummaryProjection.getGoogleId()));

                byte[] value = valueSerializer.serialize(
                        MappingUtil.userProjectionToSummaryDto(userSummaryProjection)
                );

                connection.stringCommands().set(
                        keyUserId,
                        value,
                        Expiration.seconds(appConfiguration.getCacheDefaultTtlMinutes() * 60),
                        RedisStringCommands.SetOption.UPSERT
                );

                connection.stringCommands().set(
                        keyEmail,
                        value,
                        Expiration.seconds(appConfiguration.getCacheDefaultTtlMinutes() * 60),
                        RedisStringCommands.SetOption.UPSERT
                );

                connection.stringCommands().set(
                        keyGoogleId,
                        value,
                        Expiration.seconds(appConfiguration.getCacheDefaultTtlMinutes() * 60),
                        RedisStringCommands.SetOption.UPSERT
                );
            });

            return null;
        });

        var userSummariesMap = new HashMap<String, UserSummaryDto>();

        cachedUserSummaries.stream().filter(Objects::nonNull).forEach(dto -> {
                    String mapKey = null;

                    switch (userIdType) {
                        case ID -> mapKey = dto.getUserId().toString();
                        case EMAIL -> mapKey = dto.getEmail();
                        case GOOGLE_ID -> mapKey = dto.getGoogleId();
                    }

                    userSummariesMap.put(mapKey, dto);
                }
        );
        dbUserSummaries.forEach(proj -> {
                    String mapKey = null;

                    switch (userIdType) {
                        case ID -> mapKey = proj.getId().toString();
                        case EMAIL -> mapKey = proj.getEmail();
                        case GOOGLE_ID -> mapKey = proj.getGoogleId();
                    }

                    userSummariesMap.put(
                            mapKey, MappingUtil.userProjectionToSummaryDto(proj)
                    );
                }
        );

        var result = ids.stream().map(userSummariesMap::get).toList();

        return new UserSummariesDto(result);
    }
}
