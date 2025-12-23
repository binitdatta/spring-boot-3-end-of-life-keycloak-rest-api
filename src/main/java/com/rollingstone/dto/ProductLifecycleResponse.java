package com.rollingstone.dto;


import java.time.LocalDate;
import java.util.List;

public record ProductLifecycleResponse(
        String product,
        VersionLine active,
        List<VersionLine> lastInactive,
        String source
) {
    public record VersionLine(
            String releaseLine,
            LocalDate releaseDate,
            LocalDate supportEndDate,
            Long activeSupportDays,
            String latestPatch,
            LocalDate latestPatchDate
    ) {}
}
