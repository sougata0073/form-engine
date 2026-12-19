package com.sougata.form_response_service.messaging.handler;

import com.sougata.form_engine.constant.cache.FormResponseCacheNames;
import com.sougata.form_engine.constant.messaging.CommonMessagingNames;
import com.sougata.form_engine.constant.messaging.MessagingChannelNames;
import com.sougata.form_engine.dto.messaging.FormResponseDeleteMessage;
import com.sougata.form_response_service.repository.FormResponseIndividualRepository;
import com.sougata.form_response_service.service.responseManager.ResponseManagerFactory;
import com.sougata.form_response_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component(MessagingChannelNames.FORM_RESPONSE_DELETED + "_" + CommonMessagingNames.MESSAGE_HANDLER_SUFFIX)
@RequiredArgsConstructor
public class FormResponseDeletedMessageHandler implements MessageListener {

    private final RedissonClient redissonClient;
    private final GenericJacksonJsonRedisSerializer redisSerializer;
    private final ResponseManagerFactory responseManagerFactory;
    private final FormResponseIndividualRepository formResponseIndividualRepository;

    // TODO
    @Override
    @Transactional
    public void onMessage(Message message, byte @Nullable [] pattern) {
        var messageData = redisSerializer.deserialize(message.getBody(), FormResponseDeleteMessage.class);

        var formResponsePage = formResponseIndividualRepository.getFormResponsePageByFormResponseId(
                messageData.getFormId(),
                messageData.getFormResponseId()
        );

        messageData.getResponses().forEach(res -> {
            var manager = responseManagerFactory.get(res.getQuestionType());
            manager.onResponseDelete(res);
        });

        var formResponseCountCacheKey = CacheUtil.buildKey(FormResponseCacheNames.FORM_RESPONSE_COUNT, messageData.getFormId());
        var responseSummariesCacheKey = CacheUtil.buildKey(FormResponseCacheNames.RESPONSE_SUMMARIES, messageData.getFormId());
        var individualFormResponseCacheKey = CacheUtil.buildKey(FormResponseCacheNames.FORM_RESPONSE, "formId=" + messageData.getFormId(), "formResponseId=" + messageData.getFormResponseId());
        var individualFormResponseByPageCacheKey = CacheUtil.buildKey(FormResponseCacheNames.FORM_RESPONSE_BY_PAGE, "formId=" + messageData.getFormId(), "page=" + formResponsePage);

        var redissonKeys = redissonClient.getKeys();

        redissonKeys.delete(
                formResponseCountCacheKey,
                responseSummariesCacheKey,
                individualFormResponseCacheKey,
                individualFormResponseByPageCacheKey
        );

        redissonKeys.deleteByPattern(
                CacheUtil.buildKey(FormResponseCacheNames.RESPONSE_BY_QUESTION, "formId=" + messageData.getFormId()) + "::*"
        );
        redissonKeys.deleteByPattern(
                CacheUtil.buildKey(FormResponseCacheNames.FORM_RESPONSE_SUMMARIES, "formId=" + messageData.getFormId()) + "::*"
        );
        redissonKeys.deleteByPattern(
                CacheUtil.buildKey(FormResponseCacheNames.RESPONSE_SUMMARY, "formId=" + messageData.getFormId()) + "::*"
        );

    }

}
