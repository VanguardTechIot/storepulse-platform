package com.vanguardtech.storepulse.platform.propertycommunication.infrastructure.notifications;

import com.vanguardtech.storepulse.platform.propertycommunication.application.internal.outboundservices.NotificationDispatcher;
import com.vanguardtech.storepulse.platform.propertycommunication.application.internal.outboundservices.PushNotificationSender;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.aggregates.PushDevice;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.aggregates.TenantNotification;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.valueobjects.NotificationChannel;
import com.vanguardtech.storepulse.platform.propertycommunication.infrastructure.persistence.jpa.repositories.PushDeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class InAppNotificationDispatcher implements NotificationDispatcher {

    private static final Logger log = LoggerFactory.getLogger(InAppNotificationDispatcher.class);

    private final PushDeviceRepository pushDeviceRepository;
    private final PushNotificationSender pushNotificationSender;

    public InAppNotificationDispatcher(PushDeviceRepository pushDeviceRepository,
                                       PushNotificationSender pushNotificationSender) {
        this.pushDeviceRepository = pushDeviceRepository;
        this.pushNotificationSender = pushNotificationSender;
    }

    @Override
    public boolean dispatch(TenantNotification notification) {
        if (notification.getChannel() != NotificationChannel.IN_APP)
            log.info("Notification {} for tenant {} queued on channel {}", notification.getId(),
                    notification.getTenantId(), notification.getChannel());
        push(notification);
        return true;
    }

    private void push(TenantNotification notification) {
        var tokens = pushDeviceRepository.findByUserId(notification.getTenantId()).stream()
                .map(PushDevice::getToken)
                .toList();
        if (tokens.isEmpty()) return;
        try {
            var rejected = pushNotificationSender.send(tokens, notification.getTitle(), notification.getBody(),
                    dataOf(notification));
            if (!rejected.isEmpty())
                pushDeviceRepository.deleteByTokenIn(rejected);
        } catch (IllegalStateException exception) {
            log.warn("Notification {} could not be pushed to tenant {}", notification.getId(),
                    notification.getTenantId(), exception);
        }
    }

    private Map<String, String> dataOf(TenantNotification notification) {
        var data = new HashMap<String, String>();
        data.put("notificationId", String.valueOf(notification.getId()));
        data.put("type", notification.getType().name());
        if (notification.getReferenceId() != null)
            data.put("referenceId", String.valueOf(notification.getReferenceId()));
        return data;
    }
}
