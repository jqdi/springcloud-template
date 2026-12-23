package com.company.user.messagedriven.redis.consumer;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.apache.commons.collections.MapUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

import com.company.framework.messagedriven.constants.BroadcastConstants;
import com.company.framework.messagedriven.constants.HeaderConstants;
import com.company.framework.messagedriven.redis.RedisMQAutoConfiguration;
import com.company.framework.messagedriven.redis.utils.ConsumerUtils;
import com.company.framework.util.JsonUtil;
import com.company.user.messagedriven.strategy.StrategyConstants;

@Component
@Conditional(RedisMQAutoConfiguration.RedisMQCondition.class)
public class UnBindOauthConsumer {

    @Bean
    public MessageListener unbindEmailMessageListener() {
        return new MessageListener() {
            @Override
            public void onMessage(Message message, byte[] pattern) {
                String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
                @SuppressWarnings("unchecked")
                Map<String, Object> messageMap = JsonUtil.toEntity(messageBody, Map.class);

                String body = MapUtils.getString(messageMap, "body");
                String strategyName = StrategyConstants.UNBINDEMAIL_STRATEGY;
                String paramsClass = MapUtils.getString(messageMap, HeaderConstants.HEADER_PARAMS_CLASS);
                ConsumerUtils.handleByStrategy(body, strategyName, paramsClass);
            }
        };
    }

    @Bean
    public Object registerBindEmailConsumer(RedisMessageListenerContainer container, MessageListener unbindEmailMessageListener) {
        String channel = BroadcastConstants.UNBIND_OAUTH.EXCHANGE;
        container.addMessageListener(unbindEmailMessageListener, new ChannelTopic(channel));
        return new Object();
    }

    @Bean
    public MessageListener unbindMobileMessageListener() {
        return new MessageListener() {
            @Override
            public void onMessage(Message message, byte[] pattern) {
                String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
                @SuppressWarnings("unchecked")
                Map<String, Object> messageMap = JsonUtil.toEntity(messageBody, Map.class);

                String body = MapUtils.getString(messageMap, "body");
                String strategyName = StrategyConstants.UNBINDMOBILE_STRATEGY;
                String paramsClass = MapUtils.getString(messageMap, HeaderConstants.HEADER_PARAMS_CLASS);
                ConsumerUtils.handleByStrategy(body, strategyName, paramsClass);
            }
        };
    }

    @Bean
    public Object registerBindMobileConsumer(RedisMessageListenerContainer container, MessageListener unbindMobileMessageListener) {
        String channel = BroadcastConstants.UNBIND_OAUTH.EXCHANGE;
        container.addMessageListener(unbindMobileMessageListener, new ChannelTopic(channel));
        return new Object();
    }
}
