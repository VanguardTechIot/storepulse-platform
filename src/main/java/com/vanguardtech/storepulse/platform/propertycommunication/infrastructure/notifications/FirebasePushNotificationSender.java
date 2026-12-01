package com.vanguardtech.storepulse.platform.propertycommunication.infrastructure.notifications;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.Notification;
import com.vanguardtech.storepulse.platform.propertycommunication.application.internal.outboundservices.PushNotificationSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@ConditionalOnExpression("!'${storepulse.firebase.credentials-path:}'.isBlank()")
public class FirebasePushNotificationSender implements PushNotificationSender {

    private static final String FIREBASE_APP_NAME = "storepulse";
    private static final Set<MessagingErrorCode> REJECTED_TOKEN_ERRORS =
            Set.of(MessagingErrorCode.UNREGISTERED, MessagingErrorCode.INVALID_ARGUMENT);

    private final String credentialsPath;
    private FirebaseMessaging messaging;

    public FirebasePushNotificationSender(@Value("${storepulse.firebase.credentials-path}") String credentialsPath) {
        this.credentialsPath = credentialsPath;
    }

    @Override
    public List<String> send(List<String> tokens, String title, String body, Map<String, String> data) {
        if (tokens.isEmpty()) return List.of();
        var message = MulticastMessage.builder()
                .addAllTokens(tokens)
                .setNotification(Notification.builder().setTitle(title).setBody(body).build())
                .setAndroidConfig(AndroidConfig.builder().setPriority(AndroidConfig.Priority.HIGH).build())
                .putAllData(data)
                .build();
        try {
            var responses = messaging().sendEachForMulticast(message).getResponses();
            var rejected = new ArrayList<String>();
            for (var index = 0; index < responses.size(); index++) {
                var exception = responses.get(index).getException();
                if (exception != null && REJECTED_TOKEN_ERRORS.contains(exception.getMessagingErrorCode()))
                    rejected.add(tokens.get(index));
            }
            return rejected;
        } catch (FirebaseMessagingException | IOException exception) {
            throw new IllegalStateException("The push notification could not be delivered", exception);
        }
    }

    private synchronized FirebaseMessaging messaging() throws IOException {
        if (messaging != null) return messaging;
        var firebaseApp = FirebaseApp.getApps().stream()
                .filter(app -> app.getName().equals(FIREBASE_APP_NAME))
                .findFirst()
                .orElse(null);
        if (firebaseApp == null) {
            try (var credentials = new FileInputStream(credentialsPath)) {
                var options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(credentials))
                        .build();
                firebaseApp = FirebaseApp.initializeApp(options, FIREBASE_APP_NAME);
            }
        }
        messaging = FirebaseMessaging.getInstance(firebaseApp);
        return messaging;
    }
}
