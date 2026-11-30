package com.vanguardtech.storepulse.platform.assets.application.internal.queryservices;

import com.vanguardtech.storepulse.platform.assets.domain.model.aggregates.DetectedIoTDevice;
import com.vanguardtech.storepulse.platform.assets.domain.model.queries.GetPendingDetectedIoTDevicesByGalleryIdQuery;
import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.DetectionStatus;
import com.vanguardtech.storepulse.platform.assets.domain.services.DetectedIoTDeviceQueryService;
import com.vanguardtech.storepulse.platform.assets.infrastructure.persistence.jpa.repositories.DetectedIoTDeviceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DetectedIoTDeviceQueryServiceImpl implements DetectedIoTDeviceQueryService {

    private final DetectedIoTDeviceRepository detectedIoTDeviceRepository;

    public DetectedIoTDeviceQueryServiceImpl(DetectedIoTDeviceRepository detectedIoTDeviceRepository) {
        this.detectedIoTDeviceRepository = detectedIoTDeviceRepository;
    }

    @Override
    public List<DetectedIoTDevice> handle(GetPendingDetectedIoTDevicesByGalleryIdQuery query) {
        return detectedIoTDeviceRepository.findByGalleryIdAndStatusOrderByLastDetectedAtDesc(
                query.galleryId(), DetectionStatus.PENDING);
    }
}
