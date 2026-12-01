package com.vanguardtech.storepulse.platform.propertycommunication.infrastructure.notifications;

import com.vanguardtech.storepulse.platform.propertycommunication.application.internal.outboundservices.PushNotificationSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@ConditionalOnExpression("'${storepulse.firebase.credentials-path:}'.isBlank()")
public class LoggingPushNotificationSender implements PushNotificationSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingPushNotificationSender.class);

    @Override
    public List<String> send(List<String> tokens, String title, String body, Map<String, String> data) {
        LOGGER.info("Push notification \"{}\" for {} devices: {}", title, tokens.size(), body);
        return List.of();
    }
}
