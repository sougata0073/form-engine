package com.sougata.auth_service.service;

import com.sougata.auth_service.config.AppConfiguration;
import com.sougata.form_engine.dto.user.UserSummaryDto;
import com.sougata.auth_service.repository.UserRepository;
import com.sougata.auth_service.util.CacheUtil;
import com.sougata.form_engine.constant.cache.CommonCacheNames;
import com.sougata.form_engine.dto.user.UserSummariesDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final UserRepository userRepository;
    private final AppConfiguration appConfiguration;

    public UserSummaryDto getUserSummary(UUID userId) {
        return userRepository.findUserSummaryById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
    }

    @SuppressWarnings("unchecked")
    public UserSummariesDto getUserSummaries(List<UUID> userIds) {
        var userIdCacheKeys = userIds
                .stream()
                .map(id -> CacheUtil.buildKey(CommonCacheNames.AUTH_SERVICE_PREFIX, id))
                .toList();

        var cachedUserSummaries = redisTemplate
                .opsForValue()
                .multiGet(userIdCacheKeys)
                .stream()
                .map(obj -> (UserSummaryDto) obj)
                .toList();

        var dbUserIds = new ArrayList<UUID>();

        for (int i = 0; i < userIds.size(); i++) {
            if (cachedUserSummaries.get(i) == null) {
                dbUserIds.add(userIds.get(i));
            }
        }

        var dbUserSummaries = userRepository.findUserSummaries(dbUserIds);

        var keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        var valueSerializer = (RedisSerializer<Object>) redisTemplate.getValueSerializer();

        redisTemplate.executePipelined((RedisCallback<?>) connection -> {

            dbUserSummaries.forEach(userSummary -> {
                byte[] key = keySerializer.serialize(CacheUtil.buildKey(CommonCacheNames.AUTH_SERVICE_PREFIX, userSummary.getUserId()));
                byte[] value = valueSerializer.serialize(userSummary);

                connection.stringCommands().set(
                        key,
                        value,
                        Expiration.seconds(appConfiguration.getCacheDefaultTtlMinutes() * 60),
                        RedisStringCommands.SetOption.UPSERT
                );
            });

            return null;
        });

        var userSummariesMap = new HashMap<UUID, UserSummaryDto>();

        cachedUserSummaries.stream().filter(Objects::nonNull).forEach(dto -> userSummariesMap.put(dto.getUserId(), dto));
        dbUserSummaries.forEach(dto -> userSummariesMap.put(dto.getUserId(), dto));

        var result = userIds.stream().map(userSummariesMap::get).toList();

        return new UserSummariesDto(result);
    }
}
