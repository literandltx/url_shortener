package com.literandltx.server.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class StatsResponseDto {
    private String shortCode;
    private Long clickCount;
    private String createdAt;
    private String expiresAt;
}
