package com.backend.entity.dto;

import java.util.List;

public record StatisticaSquadraDto(
    String forma,
    Integer giocateCasa,
    Integer giocateTrasferta,
    Integer giocateTotali,
    Integer vittorieCasa,
    Integer vittorieTrasferta,
    Integer vittorieTotali,
    Integer pareggiCasa,
    Integer pareggiTrasferta,
    Integer pareggiTotali,
    Integer sconfitteCasa,
    Integer sconfitteTrasferta,
    Integer sconfitteTotali,
    Integer cleanSheetTotali,
    Integer senzaSegnareTotali,
    Integer golFattiCasa,
    Integer golFattiTrasferta,
    Integer golFattiTotali,
    Integer golSubitiCasa,
    Integer golSubitiTrasferta,
    Integer golSubitiTotali,
    List<Integer> golFattiPerFascia,
    List<Integer> golSubitiPerFascia,
    List<ModuloSquadraDto> moduli
) {}
