package com.vanguardtech.storepulse.platform.assets.domain.services;

import com.vanguardtech.storepulse.platform.assets.domain.model.aggregates.DetectedIoTDevice;
import com.vanguardtech.storepulse.platform.assets.domain.model.queries.GetPendingDetectedIoTDevicesByGalleryIdQuery;

import java.util.List;

public interface DetectedIoTDeviceQueryService {

    /** @return the pending detections of the gallery, the most recently detected first */
    List<DetectedIoTDevice> handle(GetPendingDetectedIoTDevicesByGalleryIdQuery query);
}
