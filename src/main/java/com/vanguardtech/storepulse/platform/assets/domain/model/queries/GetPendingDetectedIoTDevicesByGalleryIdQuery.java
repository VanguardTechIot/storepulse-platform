package com.vanguardtech.storepulse.platform.assets.domain.model.queries;

/** Looks up the detected nodes of a gallery that wait for the administrator. */
public record GetPendingDetectedIoTDevicesByGalleryIdQuery(Long galleryId) {
}
