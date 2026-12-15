package com.backend.entity.dto;

public record CompetizioneDto(
    Integer id,
    String name,
    String code,
    String type,
    String emblem,
    AreaDto area
) {}