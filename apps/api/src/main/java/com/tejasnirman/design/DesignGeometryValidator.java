package com.tejasnirman.design;

import com.tejasnirman.shared.ApiFieldError;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;

import java.util.*;
import java.util.stream.Collectors;

public final class DesignGeometryValidator {
    private DesignGeometryValidator() {}

    public static void validateOrThrow(DesignDtos.SaveDesignPayload payload) {
        List<ApiFieldError> errors = new ArrayList<>();

        if (payload.plotWidthMm() <= 0 || payload.plotDepthMm() <= 0) {
            errors.add(new ApiFieldError("plotDimensions", "Plot width and depth must be positive millimetres"));
        }
        if (payload.floors() == null || payload.floors().isEmpty()) {
            errors.add(new ApiFieldError("floors", "Design must contain at least one floor"));
        } else {
            List<DesignDtos.FloorDto> sorted = payload.floors().stream()
                    .sorted(Comparator.comparingInt(DesignDtos.FloorDto::levelIndex))
                    .toList();
            for (int i = 0; i < sorted.size(); i++) {
                DesignDtos.FloorDto f = sorted.get(i);
                if (f.floorToFloorHeightMm() < 2000 || f.slabThicknessMm() <= 0) {
                    errors.add(new ApiFieldError("floors." + f.id(),
                            f.name() + ": floor-to-floor height must be >= 2000 mm and slab thickness > 0 mm"));
                }
                if (i > 0) {
                    DesignDtos.FloorDto prev = sorted.get(i - 1);
                    int minElev = prev.elevationMm() + prev.floorToFloorHeightMm();
                    if (f.elevationMm() < minElev) {
                        errors.add(new ApiFieldError("floors." + f.id(),
                                f.name() + " elevation (" + f.elevationMm() + " mm) overlaps " + prev.name()));
                    }
                }
            }
        }

        Set<String> floorIds = payload.floors().stream().map(DesignDtos.FloorDto::id).collect(Collectors.toSet());
        Set<String> layerKeys = payload.layers().stream().map(DesignDtos.LayerDto::layerKey).collect(Collectors.toSet());
        Map<String, DesignDtos.ComponentDto> componentMap = payload.components().stream()
                .collect(Collectors.toMap(DesignDtos.ComponentDto::id, c -> c, (a, b) -> a));

        for (DesignDtos.RoomDto r : payload.rooms()) {
            if (!floorIds.contains(r.floorId())) {
                errors.add(new ApiFieldError("rooms." + r.id(), "Room references missing floor: " + r.floorId()));
            }
            if (r.widthMm() <= 0 || r.depthMm() <= 0) {
                errors.add(new ApiFieldError("rooms." + r.id(), "Room width and depth must be > 0 mm"));
            }
        }

        for (DesignDtos.ComponentDto c : payload.components()) {
            var dim = c.dimensionsMm();
            if (dim.width() <= 0 || dim.height() <= 0 || dim.depth() <= 0
                    || dim.width() > 100_000 || dim.height() > 50_000 || dim.depth() > 100_000) {
                errors.add(new ApiFieldError("components." + c.id(),
                        c.name() + ": dimensions must be positive and within bounds (mm)"));
            }
            if (!floorIds.contains(c.floorId())) {
                errors.add(new ApiFieldError("components." + c.id(),
                        c.name() + " references missing floor: " + c.floorId()));
            }
            if (!layerKeys.contains(c.layerKey())) {
                errors.add(new ApiFieldError("components." + c.id(),
                        c.name() + " references missing layer: " + c.layerKey()));
            }

            if ("DOOR".equals(c.componentType()) || "WINDOW".equals(c.componentType())) {
                var con = c.constraints();
                if (con == null || con.hostWallId() == null || con.hostWallId().isBlank()) {
                    errors.add(new ApiFieldError("components." + c.id(),
                            c.name() + " must be attached to a host wall"));
                    continue;
                }
                DesignDtos.ComponentDto host = componentMap.get(con.hostWallId());
                if (host == null || (!"WALL".equals(host.componentType()) && !"PARTITION_WALL".equals(host.componentType()))) {
                    errors.add(new ApiFieldError("components." + c.id(),
                            c.name() + " references invalid host wall: " + con.hostWallId()));
                    continue;
                }
                if (!host.floorId().equals(c.floorId())) {
                    errors.add(new ApiFieldError("components." + c.id(),
                            c.name() + " must be on the same floor as its host wall"));
                }
                int offset = con.offsetAlongWallMm() != null ? con.offsetAlongWallMm() : 0;
                int sill = con.sillHeightMm() != null ? con.sillHeightMm() : 0;
                if (offset < 0 || offset + dim.width() > host.dimensionsMm().width()) {
                    errors.add(new ApiFieldError("components." + c.id(),
                            c.name() + " exceeds host wall width (" + host.dimensionsMm().width() + " mm)"));
                }
                if (sill < 0 || sill + dim.height() > host.dimensionsMm().height()) {
                    errors.add(new ApiFieldError("components." + c.id(),
                            c.name() + " exceeds host wall height (" + host.dimensionsMm().height() + " mm)"));
                }
            }
        }

        if (!errors.isEmpty()) {
            throw new DomainException(
                    ErrorCode.VALIDATION_FAILED,
                    "Invalid parametric geometry: " + errors.get(0).message(),
                    errors
            );
        }
    }
}
