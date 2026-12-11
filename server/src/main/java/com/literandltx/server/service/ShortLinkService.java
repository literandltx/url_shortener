package com.literandltx.server.service;

import com.literandltx.server.dto.CreateRequestDto;
import com.literandltx.server.dto.ShortLinkResponseDto;
import com.literandltx.server.dto.StatsResponseDto;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ShortLinkService {

    ShortLinkResponseDto create(CreateRequestDto requestDto);

    String redirect(String shortCode);

    StatsResponseDto stats(String shortCode);

    List<ShortLinkResponseDto> listLinks(Pageable pageable);

}
