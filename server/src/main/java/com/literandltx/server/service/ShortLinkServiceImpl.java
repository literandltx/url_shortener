package com.literandltx.server.service;

import com.literandltx.server.dto.CreateRequestDto;
import com.literandltx.server.dto.ShortLinkResponseDto;
import com.literandltx.server.dto.StatsResponseDto;
import com.literandltx.server.exception.custom.ShortCodeAlreadyExistsException;
import com.literandltx.server.exception.custom.ShortLinkExpiredException;
import com.literandltx.server.mapper.ShortLinkMapper;
import com.literandltx.server.model.ShortLink;
import com.literandltx.server.repository.ShortLinkRepository;
import com.literandltx.server.util.Base62Generator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
@Service
public class ShortLinkServiceImpl implements ShortLinkService {

    private final static int SHORT_CODE_LENGTH = 6;
    private final static int MAX_ATTEMPTS = 10;
    private final static int MAX_PAGE_SIZE = 100;
    private final static Set<String> SORTABLE_FIELDS = Set.of("clickCount", "createdAt");

    private final ShortLinkRepository shortLinkRepository;
    private final ShortLinkMapper shortLinkMapper;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
    public ShortLinkResponseDto create(CreateRequestDto requestDto) {
        String customCode = requestDto.getCustomCode();

        if (customCode != null) {
            return createWithCustomCode(requestDto.getUrl(), customCode);
        }

        return createWithRandomCode(requestDto.getUrl());
    }

    @Override
    @Transactional
    public String redirect(String shortCode) {
        ShortLink shortLink = shortLinkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new EntityNotFoundException("ShortLink with short code " + shortCode + " not found"));

        if (shortLink.getExpiresAt() != null && Instant.now().isAfter(shortLink.getExpiresAt())) {
            throw new ShortLinkExpiredException(shortCode);
        }

        shortLinkRepository.incrementClickCount(shortLink.getId());

        log.info("Redirecting to: {}", shortLink.getOriginalUrl());

        return shortLink.getOriginalUrl();
    }

    @Override
    public StatsResponseDto stats(String shortCode) {
        ShortLink shortLink = shortLinkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new EntityNotFoundException("ShortLink with short code " + shortCode + " not found"));

        log.info("Returning stats for short code {}", shortCode);

        return shortLinkMapper.toStatsResponse(shortLink);
    }

    @Override
    public List<ShortLinkResponseDto> listLinks(Pageable pageable) {
        Pageable safePageable = toSafePageable(pageable);

        log.info("Listing short links, page request: {}", safePageable);

        return shortLinkRepository.findAll(safePageable).stream()
                .map(link -> shortLinkMapper.toResponse(link, buildShortUrl(link.getShortCode())))
                .toList();
    }

    private Pageable toSafePageable(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new IllegalArgumentException("Sort must be one of: clickCount, createdAt");
            }
        }

        return PageRequest.of(
                pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), MAX_PAGE_SIZE),
                pageable.getSort().and(Sort.by("id"))
        );
    }

    private ShortLinkResponseDto createWithCustomCode(String url, String customCode) {
        try {
            ShortLinkResponseDto saved = save(url, customCode);

            log.info("Created short link with custom code {}", customCode);

            return saved;
        } catch (DataIntegrityViolationException ex) {
            if (shortLinkRepository.existsByShortCode(customCode)) {
                throw new ShortCodeAlreadyExistsException(customCode);
            }
            throw ex;
        }
    }

    private ShortLinkResponseDto createWithRandomCode(String url) {
        DataIntegrityViolationException lastFailure = null;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String candidate = Base62Generator.generate(SHORT_CODE_LENGTH);

            try {
                ShortLinkResponseDto saved = save(url, candidate);

                log.info("Created short link with code {}", candidate);

                return saved;
            } catch (DataIntegrityViolationException ex) {
                log.warn("Failed to save short code {} (attempt {})", candidate, attempt);
                lastFailure = ex;
            }
        }

        throw new RuntimeException("Failed to generate unique short code after " + MAX_ATTEMPTS + " attempts", lastFailure);
    }

    private ShortLinkResponseDto save(String url, String shortCode) {
        ShortLink shortLink = new ShortLink();

        shortLink.setOriginalUrl(validateAndNormalizeUrl(url));
        shortLink.setShortCode(shortCode);
        shortLink.setClickCount(0L);

        ShortLink saved = shortLinkRepository.saveAndFlush(shortLink);

        return shortLinkMapper.toResponse(saved, buildShortUrl(shortCode));
    }

    private String validateAndNormalizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalArgumentException("URL must not be blank");
        }

        String trimmed = rawUrl.trim();
        if (trimmed.length() > 2048) {
            throw new IllegalArgumentException("URL must not exceed 2048 characters");
        }

        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid URL format", ex);
        }

        String scheme = uri.getScheme();
        if (!uri.isAbsolute() || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException("URL must use http or https protocol");
        }

        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new IllegalArgumentException("URL must include a valid host");
        }

        return trimmed;
    }

    private String buildShortUrl(String shortCode) {
        return UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment(shortCode)
                .toUriString();
    }

}
