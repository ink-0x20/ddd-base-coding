package com.inkblogdb.ddd.presentation.api.v1.song;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record SongResponse(
    String id,
    String name,
    int easyLevel,
    int normalLevel,
    int hardLevel,
    int expertLevel,
    int unlockType,
    String unlockTargetId,
    int unlockQuantity,
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    LocalDateTime releaseDateTime,
    Integer unlockStatus,
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    LocalDateTime unlockedAt
) {

}
