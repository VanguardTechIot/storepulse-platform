package com.vanguardtech.storepulse.platform.iam.application.internal.eventhandlers;

import com.vanguardtech.storepulse.platform.iam.domain.model.commands.RegisterEdgeGatewayCommand;
import com.vanguardtech.storepulse.platform.iam.domain.model.valueobjects.EdgeApiKey;
import com.vanguardtech.storepulse.platform.iam.domain.services.EdgeGatewayCommandService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Registers on start the edge gateway configured in {@code storepulse.iam.edge-bootstrap.*}, so
 * the gallery needs no manual step to connect its edge gateway.
 */
@Slf4j
@Service("iamApplicationReadyEventHandler")
public class ApplicationReadyEventHandler {

    private static final String EDGE_GATEWAY_NAME = "Edge gateway";

    private final EdgeGatewayCommandService edgeGatewayCommandService;
    private final String apiKey;
    private final String administratorEmail;

    public ApplicationReadyEventHandler(EdgeGatewayCommandService edgeGatewayCommandService,
                                        @Value("${storepulse.iam.edge-bootstrap.key:}") String apiKey,
                                        @Value("${storepulse.iam.edge-bootstrap.administrator-email:}") String administratorEmail) {
        this.edgeGatewayCommandService = edgeGatewayCommandService;
        this.apiKey = apiKey;
        this.administratorEmail = administratorEmail;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void on() {
        if (apiKey.isBlank() || administratorEmail.isBlank()) return;
        edgeGatewayCommandService.handle(new RegisterEdgeGatewayCommand(EDGE_GATEWAY_NAME, administratorEmail, new EdgeApiKey(apiKey)))
                .ifPresentOrElse(
                        edgeGateway -> log.info("Edge gateway {} linked to gallery {}", edgeGateway.getId(), edgeGateway.getGalleryId()),
                        () -> log.warn("Edge gateway not registered: {} is not an administrator with a gallery", administratorEmail));
    }
}
