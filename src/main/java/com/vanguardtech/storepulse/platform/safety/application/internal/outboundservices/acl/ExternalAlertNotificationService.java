package com.vanguardtech.storepulse.platform.safety.application.internal.outboundservices.acl;

import com.vanguardtech.storepulse.platform.assets.interfaces.acl.AssetsContextFacade;
import com.vanguardtech.storepulse.platform.iam.interfaces.acl.IamContextFacade;
import com.vanguardtech.storepulse.platform.propertycommunication.interfaces.acl.PropertyCommunicationContextFacade;
import com.vanguardtech.storepulse.platform.propertymanagement.interfaces.acl.CommercialUnitSummary;
import com.vanguardtech.storepulse.platform.propertymanagement.interfaces.acl.PropertyManagementContextFacade;
import com.vanguardtech.storepulse.platform.safety.domain.model.aggregates.Alert;
import com.vanguardtech.storepulse.platform.safety.domain.model.valueobjects.SensorType;
import com.vanguardtech.storepulse.platform.shared.application.outboundservices.EmailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class ExternalAlertNotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExternalAlertNotificationService.class);
    private static final ZoneId ZONE = ZoneId.of("America/Lima");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final String EMERGENCY_ALERT = "EMERGENCY_ALERT";
    private static final String UNIT_WITHOUT_TENANT = "El local no tiene un inquilino asignado.";

    private final AssetsContextFacade assetsContextFacade;
    private final PropertyManagementContextFacade propertyManagementContextFacade;
    private final PropertyCommunicationContextFacade propertyCommunicationContextFacade;
    private final IamContextFacade iamContextFacade;
    private final EmailSender emailSender;

    public ExternalAlertNotificationService(AssetsContextFacade assetsContextFacade,
                                            PropertyManagementContextFacade propertyManagementContextFacade,
                                            PropertyCommunicationContextFacade propertyCommunicationContextFacade,
                                            IamContextFacade iamContextFacade,
                                            EmailSender emailSender) {
        this.assetsContextFacade = assetsContextFacade;
        this.propertyManagementContextFacade = propertyManagementContextFacade;
        this.propertyCommunicationContextFacade = propertyCommunicationContextFacade;
        this.iamContextFacade = iamContextFacade;
        this.emailSender = emailSender;
    }

    public void notifyAlert(Alert alert) {
        assetsContextFacade.fetchResourceIdByIoTDeviceId(alert.getDeviceId())
                .flatMap(propertyManagementContextFacade::fetchUnitByResourceId)
                .ifPresent(unit -> notifyUnitOf(unit, alert));
    }

    private void notifyUnitOf(CommercialUnitSummary unit, Alert alert) {
        var administratorId = propertyManagementContextFacade.fetchAdministratorIdByGalleryId(unit.galleryId());
        if (administratorId.isEmpty()) return;
        var tenantId = propertyCommunicationContextFacade.fetchActiveTenantIdByUnitId(unit.id());
        tenantId.ifPresent(id -> propertyCommunicationContextFacade.notifyTenant(id, unit.id(), administratorId.get(),
                typeOf(alert.getSensorType()), titleOf(alert.getSensorType()), bodyOf(unit, alert), alert.getId()));
        if (typeOf(alert.getSensorType()).equals(EMERGENCY_ALERT))
            notifyAdministratorOf(administratorId.get(), unit, alert, tenantId.isEmpty());
    }

    private void notifyAdministratorOf(Long administratorId, CommercialUnitSummary unit, Alert alert,
                                       boolean withoutTenant) {
        var email = iamContextFacade.fetchEmailByUserId(administratorId);
        if (email.isEmpty()) return;
        var text = bodyOf(unit, alert);
        if (unit.store() && withoutTenant) text += "\n\n" + UNIT_WITHOUT_TENANT;
        try {
            emailSender.send(email.get(), titleOf(alert.getSensorType()), text);
        } catch (IllegalStateException exception) {
            LOGGER.warn("The alert {} could not be emailed to the gallery administrator", alert.getId(), exception);
        }
    }

    private String typeOf(SensorType sensorType) {
        return switch (sensorType) {
            case MOTION, SMOKE, TEMPERATURE -> EMERGENCY_ALERT;
            case HUMIDITY, ELECTRICITY, WATER -> "INCIDENT";
        };
    }

    private String titleOf(SensorType sensorType) {
        return switch (sensorType) {
            case MOTION -> "Intrusión detectada";
            case SMOKE -> "Humo detectado";
            case TEMPERATURE -> "Temperatura alta";
            case HUMIDITY -> "Humedad alta";
            case ELECTRICITY -> "Consumo eléctrico elevado";
            case WATER -> "Consumo de agua elevado";
        };
    }

    private String bodyOf(CommercialUnitSummary unit, Alert alert) {
        var detectedAt = alert.getDetectedAt().atZone(ZONE);
        var place = (unit.store() ? "el local " : "el área común ") + unit.code();
        var event = switch (alert.getSensorType()) {
            case MOTION -> "Se detectó movimiento fuera del horario de atención";
            case SMOKE -> "Se detectó humo";
            case TEMPERATURE -> "Se registró una temperatura alta";
            case HUMIDITY -> "Se registró una humedad alta";
            case ELECTRICITY -> "Se registró un consumo eléctrico elevado";
            case WATER -> "Se registró un consumo de agua elevado";
        };
        return "%s en %s el %s a las %s.".formatted(event, place, DATE.format(detectedAt), TIME.format(detectedAt));
    }
}
