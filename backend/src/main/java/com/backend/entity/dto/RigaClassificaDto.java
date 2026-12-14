package com.backend.entity.dto;

public record RigaClassificaDto(
    Integer posizione,
    Integer squadraId,
    String squadraNome,
    String squadraLogo,
    Integer partiteGiocate,
    Integer vittorie,
    Integer pareggi,
    Integer sconfitte,
    Integer golFatti,
    Integer golSubiti,
    Integer differenzaReti,
    Integer punti,
    String forma
) {}