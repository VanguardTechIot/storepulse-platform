package com.vanguardtech.storepulse.platform.propertycommunication.application.internal.outboundservices;

import java.util.List;
import java.util.Map;

public interface PushNotificationSender {
    List<String> send(List<String> tokens, String title, String body, Map<String, String> data);
}
