package com.literandltx.server.controller;

import com.literandltx.server.dto.CreateRequestDto;
import com.literandltx.server.dto.ShortLinkResponseDto;
import com.literandltx.server.dto.StatsResponseDto;
import com.literandltx.server.service.ShortLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RequiredArgsConstructor
@RestController
public class ShortLinkController {

    private final ShortLinkService shortLinkService;

    @PostMapping("/api/links")
    public ResponseEntity<ShortLinkResponseDto> create(
            @RequestBody @Valid CreateRequestDto requestDto
    ) {
        ShortLinkResponseDto created = shortLinkService.create(requestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = shortLinkService.redirect(shortCode);
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @GetMapping("/api/links/{shortCode}/stats")
    public ResponseEntity<StatsResponseDto> stats(@PathVariable String shortCode) {
        StatsResponseDto stats =  shortLinkService.stats(shortCode);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(stats);
    }

    @GetMapping("/api/links")
    public ResponseEntity<List<ShortLinkResponseDto>> linkList(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        List<ShortLinkResponseDto> linkList = shortLinkService.listLinks(pageable);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(linkList);
    }

}
