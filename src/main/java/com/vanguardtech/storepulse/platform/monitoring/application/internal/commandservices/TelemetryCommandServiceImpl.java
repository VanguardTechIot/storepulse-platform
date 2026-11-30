package com.vanguardtech.storepulse.platform.monitoring.application.internal.commandservices;

import com.vanguardtech.storepulse.platform.monitoring.application.internal.outboundservices.acl.ExternalIamService;
import com.vanguardtech.storepulse.platform.monitoring.application.internal.outboundservices.acl.ExternalPropertyManagementService;
import com.vanguardtech.storepulse.platform.monitoring.application.internal.outboundservices.acl.ExternalResourceAssetService;
import com.vanguardtech.storepulse.platform.monitoring.application.internal.outboundservices.acl.ExternalSafetyService;
import com.vanguardtech.storepulse.platform.monitoring.domain.model.aggregates.Consumption;
import com.vanguardtech.storepulse.platform.monitoring.domain.model.aggregates.Telemetry;
import com.vanguardtech.storepulse.platform.monitoring.domain.model.commands.RegisterTelemetryCommand;
import com.vanguardtech.storepulse.platform.monitoring.domain.model.entities.Measurement;
import com.vanguardtech.storepulse.platform.monitoring.domain.model.valueobjects.MeasurementValue;
import com.vanguardtech.storepulse.platform.monitoring.domain.model.valueobjects.TelemetryRegistration;
import com.vanguardtech.storepulse.platform.monitoring.domain.services.TelemetryCommandService;
import com.vanguardtech.storepulse.platform.monitoring.infrastructure.persistence.jpa.repositories.ConsumptionRepository;
import com.vanguardtech.storepulse.platform.monitoring.infrastructure.persistence.jpa.repositories.TelemetryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TelemetryCommandServiceImpl implements TelemetryCommandService {

    private final TelemetryRepository telemetryRepository;
    private final ConsumptionRepository consumptionRepository;
    private final ExternalResourceAssetService externalResourceAssetService;
    private final ExternalSafetyService externalSafetyService;
    private final ExternalIamService externalIamService;
    private final ExternalPropertyManagementService externalPropertyManagementService;

    public TelemetryCommandServiceImpl(TelemetryRepository telemetryRepository,
                                       ConsumptionRepository consumptionRepository,
                                       ExternalResourceAssetService externalResourceAssetService,
                                       ExternalSafetyService externalSafetyService,
                                       ExternalIamService externalIamService,
                                       ExternalPropertyManagementService externalPropertyManagementService) {
        this.telemetryRepository = telemetryRepository;
        this.consumptionRepository = consumptionRepository;
        this.externalResourceAssetService = externalResourceAssetService;
        this.externalSafetyService = externalSafetyService;
        this.externalIamService = externalIamService;
        this.externalPropertyManagementService = externalPropertyManagementService;
    }

    @Override
    @Transactional
    public TelemetryRegistration handle(RegisterTelemetryCommand command) {
        if (!externalResourceAssetService.isDeviceActive(command.deviceId()))
            throw new IllegalArgumentException("IoT device " + command.deviceId() + " does not exist or is not active");
        if (!isInGalleryOfEdgeGateway(command.deviceId()))
            throw new IllegalArgumentException("IoT device " + command.deviceId() + " is not installed in the gallery of the edge gateway");
        var telemetry = new Telemetry(command.deviceId(), command.receivedAt());
        command.measurements().forEach(measurement -> telemetry.addMeasurement(
                measurement.type(), new MeasurementValue(measurement.value()), measurement.recordedAt()));
        var saved = telemetryRepository.save(telemetry);
        externalResourceAssetService.recordDeviceReport(
                command.deviceId(), saved.getReceivedAt(), command.supplyVoltage(), command.bufferedEvents());
        externalResourceAssetService.fetchResourceIdByDeviceId(command.deviceId())
                .ifPresent(resourceId -> accumulateConsumption(resourceId, saved));
        return new TelemetryRegistration(saved, externalSafetyService.evaluate(saved));
    }

    /** An edge gateway only sends telemetry of the devices of its own gallery; users are not restricted here. */
    private boolean isInGalleryOfEdgeGateway(Long deviceId) {
        return externalIamService.fetchAuthenticatedEdgeGatewayGalleryId()
                .map(galleryId -> externalResourceAssetService.fetchResourceIdByDeviceId(deviceId)
                        .filter(externalPropertyManagementService.fetchResourceIdsByGalleryId(galleryId)::contains)
                        .isPresent())
                .orElse(true);
    }

    private void accumulateConsumption(Long resourceId, Telemetry telemetry) {
        telemetry.getMeasurements().stream()
                .filter(measurement -> measurement.getType().isConsumption())
                .forEach(measurement -> addToPeriod(resourceId, measurement));
    }

    private void addToPeriod(Long resourceId, Measurement measurement) {
        var period = Consumption.periodOf(measurement.getRecordedAt());
        var consumption = consumptionRepository
                .findByResourceIdAndMeasurementTypeAndPeriodStart(resourceId, measurement.getType(), Consumption.startOf(period))
                .orElseGet(() -> new Consumption(resourceId, measurement.getType(), period));
        consumption.addReading(measurement.getValue().value());
        consumptionRepository.save(consumption);
    }
}
