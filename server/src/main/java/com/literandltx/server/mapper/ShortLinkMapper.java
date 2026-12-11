package com.literandltx.server.mapper;

import com.literandltx.server.dto.ShortLinkResponseDto;
import com.literandltx.server.dto.StatsResponseDto;
import com.literandltx.server.model.ShortLink;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
public class ShortLinkMapper {

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public ShortLinkResponseDto toResponse(ShortLink link, String shortUrl) {
        ShortLinkResponseDto response = new ShortLinkResponseDto();

        response.setShortCode(link.getShortCode());
        response.setShortUrl(shortUrl);

        return response;
    }

    public ShortLinkResponseDto toResponse(ShortLink link) {
        if (link == null) {
            return null;
        }

        String shortUrl = UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment(link.getShortCode())
                .toUriString();

        return toResponse(link, shortUrl);
    }

    public StatsResponseDto toStatsResponse(ShortLink shortLink) {
        if (shortLink == null) {
            return null;
        }

        StatsResponseDto responseDto = new StatsResponseDto();

        responseDto.setShortCode(shortLink.getShortCode());
        responseDto.setClickCount(shortLink.getClickCount());
        responseDto.setCreatedAt(shortLink.getCreatedAt().toString());
        responseDto.setExpiresAt(shortLink.getExpiresAt().toString());

        return responseDto;
    }
}
