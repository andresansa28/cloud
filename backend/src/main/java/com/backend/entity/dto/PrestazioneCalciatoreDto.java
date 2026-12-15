package com.backend.entity.dto;

public record PrestazioneCalciatoreDto(
    Integer calciatoreId,
    String nome,
    Integer eta,
    String nazionalita,
    String photo,
    String posizione,
    Integer presenze,
    Integer minuti,
    Double voto,
    Integer tiriTotali,
    Integer tiriInPorta,
    Integer gol,
    Integer assist,
    Integer passaggiChiave,
    Integer contrasti,
    Integer gialli,
    Integer rossi
) {}
