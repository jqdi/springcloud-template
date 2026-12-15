package com.company.system.messagedriven.rocketmq.consumer;

import com.company.framework.messagedriven.constants.BroadcastConstants;
import com.company.framework.messagedriven.constants.HeaderConstants;
import com.company.framework.messagedriven.rocketmq.RocketMQAutoConfiguration;
import com.company.framework.messagedriven.rocketmq.utils.ConsumerUtils;
import com.company.system.messagedriven.strategy.StrategyConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.Map;

@Component
@RocketMQMessageListener(
		topic = BroadcastConstants.USER_LOGIN.EXCHANGE,
		consumerGroup = BroadcastConstants.USER_LOGIN.LOGIN_RECORD_QUEUE
)
@Slf4j
@Conditional(RocketMQAutoConfiguration.RocketMQCondition.class)
public class SysUserLoginRecordConsumer implements RocketMQListener<MessageExt> {
	@Override
	public void onMessage(MessageExt messageExt) {
		Map<String, String> properties = messageExt.getProperties();
		String jsonStrMsg = new String(messageExt.getBody(), Charset.forName("UTF-8"));

		properties.put(HeaderConstants.HEADER_STRATEGY_NAME, StrategyConstants.LOGINRECORD_STRATEGY);
		ConsumerUtils.handleByStrategy(jsonStrMsg, properties);
	}
}
