package com.inkblogdb.ddd.presentation.api.v1.story;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record MainStoryResponse(
    String id,
    String name,
    int chapter,
    int episode,
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    LocalDateTime readAt
) {

}
