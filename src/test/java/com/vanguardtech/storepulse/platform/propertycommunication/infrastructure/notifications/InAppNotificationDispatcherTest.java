package com.vanguardtech.storepulse.platform.propertycommunication.infrastructure.notifications;

import com.vanguardtech.storepulse.platform.propertycommunication.application.internal.outboundservices.PushNotificationSender;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.aggregates.PushDevice;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.aggregates.TenantNotification;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.valueobjects.NotificationChannel;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.valueobjects.NotificationType;
import com.vanguardtech.storepulse.platform.propertycommunication.infrastructure.persistence.jpa.repositories.PushDeviceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InAppNotificationDispatcherTest {

    @Mock
    private PushDeviceRepository pushDeviceRepository;
    @Mock
    private PushNotificationSender pushNotificationSender;

    @InjectMocks
    private InAppNotificationDispatcher dispatcher;

    private TenantNotification smokeAlert() {
        var notification = new TenantNotification(5L, 3L, 7L, NotificationType.EMERGENCY_ALERT, "Humo detectado",
                "Se detectó humo en el local A-05.", NotificationChannel.IN_APP, 12L);
        ReflectionTestUtils.setField(notification, "id", 40L);
        return notification;
    }

    @Test
    void pushesTheNotificationToThePhonesOfTheTenant() {
        when(pushDeviceRepository.findByUserId(5L)).thenReturn(List.of(new PushDevice(5L, "token-a")));
        when(pushNotificationSender.send(anyList(), anyString(), anyString(), anyMap())).thenReturn(List.of());

        assertTrue(dispatcher.dispatch(smokeAlert()));

        verify(pushNotificationSender).send(List.of("token-a"), "Humo detectado", "Se detectó humo en el local A-05.",
                Map.of("notificationId", "40", "type", "EMERGENCY_ALERT", "referenceId", "12"));
        verify(pushDeviceRepository, never()).deleteByTokenIn(any());
    }

    @Test
    void forgetsThePhonesFirebaseRejects() {
        when(pushDeviceRepository.findByUserId(5L))
                .thenReturn(List.of(new PushDevice(5L, "token-a"), new PushDevice(5L, "token-b")));
        when(pushNotificationSender.send(anyList(), anyString(), anyString(), anyMap())).thenReturn(List.of("token-b"));

        dispatcher.dispatch(smokeAlert());

        verify(pushDeviceRepository).deleteByTokenIn(List.of("token-b"));
    }

    @Test
    void keepsTheNotificationDeliveredWhenThePushFails() {
        when(pushDeviceRepository.findByUserId(5L)).thenReturn(List.of(new PushDevice(5L, "token-a")));
        when(pushNotificationSender.send(anyList(), anyString(), anyString(), anyMap()))
                .thenThrow(new IllegalStateException("Firebase unavailable"));

        assertTrue(dispatcher.dispatch(smokeAlert()));
    }

    @Test
    void skipsThePushWhenTheTenantHasNoPhone() {
        when(pushDeviceRepository.findByUserId(5L)).thenReturn(List.of());

        assertTrue(dispatcher.dispatch(smokeAlert()));

        verify(pushNotificationSender, never()).send(anyList(), anyString(), anyString(), anyMap());
    }
}
