package com.vanguardtech.storepulse.platform.assets.application.internal.commandservices;

import com.vanguardtech.storepulse.platform.assets.application.internal.outboundservices.acl.ExternalPropertyManagementService;
import com.vanguardtech.storepulse.platform.assets.domain.exceptions.AssetsError;
import com.vanguardtech.storepulse.platform.assets.domain.model.aggregates.Asset;
import com.vanguardtech.storepulse.platform.assets.domain.model.aggregates.DetectedIoTDevice;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RecordIoTDeviceDetectionCommand;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RegisterDetectedIoTDeviceCommand;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RegisterIoTDeviceCommand;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RejectDetectedIoTDeviceCommand;
import com.vanguardtech.storepulse.platform.assets.domain.services.AssetCommandService;
import com.vanguardtech.storepulse.platform.assets.domain.services.DetectedIoTDeviceCommandService;
import com.vanguardtech.storepulse.platform.assets.infrastructure.persistence.jpa.repositories.AssetRepository;
import com.vanguardtech.storepulse.platform.assets.infrastructure.persistence.jpa.repositories.DetectedIoTDeviceRepository;
import com.vanguardtech.storepulse.platform.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class DetectedIoTDeviceCommandServiceImpl implements DetectedIoTDeviceCommandService {

    private final DetectedIoTDeviceRepository detectedIoTDeviceRepository;
    private final AssetRepository assetRepository;
    private final AssetCommandService assetCommandService;
    private final ExternalPropertyManagementService externalPropertyManagementService;

    public DetectedIoTDeviceCommandServiceImpl(DetectedIoTDeviceRepository detectedIoTDeviceRepository,
                                               AssetRepository assetRepository,
                                               AssetCommandService assetCommandService,
                                               ExternalPropertyManagementService externalPropertyManagementService) {
        this.detectedIoTDeviceRepository = detectedIoTDeviceRepository;
        this.assetRepository = assetRepository;
        this.assetCommandService = assetCommandService;
        this.externalPropertyManagementService = externalPropertyManagementService;
    }

    @Override
    public Optional<DetectedIoTDevice> handle(RecordIoTDeviceDetectionCommand command) {
        var serialNumber = command.serialNumber().trim().toUpperCase();
        if (assetRepository.existsByIotDevice_SerialNumber(serialNumber)) return Optional.empty();
        var now = Instant.now();
        var detection = detectedIoTDeviceRepository.findBySerialNumber(serialNumber)
                .map(found -> {
                    found.detectAgain(command.type(), command.galleryId(), now);
                    return found;
                })
                .orElseGet(() -> new DetectedIoTDevice(serialNumber, command.type(), command.galleryId(), now));
        return Optional.of(detectedIoTDeviceRepository.save(detection));
    }

    @Override
    @Transactional
    public Optional<Asset> handle(RegisterDetectedIoTDeviceCommand command) {
        var detection = findOfAdministrator(command.detectedIoTDeviceId(), command.administratorId());
        var type = detection.markRegistered(command.type());
        var asset = assetCommandService.handle(new RegisterIoTDeviceCommand(detection.getSerialNumber(),
                type, command.resourceId(), command.administratorId()));
        detectedIoTDeviceRepository.save(detection);
        return asset;
    }

    @Override
    public Optional<DetectedIoTDevice> handle(RejectDetectedIoTDeviceCommand command) {
        var detection = findOfAdministrator(command.detectedIoTDeviceId(), command.administratorId());
        detection.reject();
        return Optional.of(detectedIoTDeviceRepository.save(detection));
    }

    /** A detection of another gallery is answered as not found. */
    private DetectedIoTDevice findOfAdministrator(Long detectedIoTDeviceId, Long administratorId) {
        var galleryId = externalPropertyManagementService.fetchGalleryIdOfAdministrator(administratorId);
        return detectedIoTDeviceRepository.findById(detectedIoTDeviceId)
                .filter(detection -> galleryId.filter(detection.getGalleryId()::equals).isPresent())
                .orElseThrow(() -> new ResourceNotFoundException(AssetsError.DETECTED_IOT_DEVICE_NOT_FOUND));
    }
}
