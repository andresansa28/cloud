package com.backend.entity.storico;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "statistica_squadra_storica",
    uniqueConstraints = @UniqueConstraint(columnNames = {"league_id", "season", "squadra_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatisticaSquadraStorica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "league_id", nullable = false)
    private Integer leagueId;

    @Column(nullable = false)
    private Integer season;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id", nullable = false)
    private SquadraStorica squadra;

    private String forma;

    
    private Integer giocateCasa;
    private Integer giocateTrasferta;
    private Integer giocateTotali;

    private Integer vittorieCasa;
    private Integer vittorieTrasferta;
    private Integer vittorieTotali;

    private Integer pareggiCasa;
    private Integer pareggiTrasferta;
    private Integer pareggiTotali;

    private Integer sconfitteCasa;
    private Integer sconfitteTrasferta;
    private Integer sconfitteTotali;

    private Integer golFattiCasa;
    private Integer golFattiTrasferta;
    private Integer golFattiTotali;

    private Integer golSubitiCasa;
    private Integer golSubitiTrasferta;
    private Integer golSubitiTotali;

    private Integer cleanSheetTotali;
    private Integer senzaSegnareTotali;

    //riferimenti ai minuti dei gol, sercono per il grafico
    private Integer golFatti0_15;
    private Integer golFatti16_30;
    private Integer golFatti31_45;
    private Integer golFatti46_60;
    private Integer golFatti61_75;
    private Integer golFatti76_90;

    
    private Integer golSubiti0_15;
    private Integer golSubiti16_30;
    private Integer golSubiti31_45;
    private Integer golSubiti46_60;
    private Integer golSubiti61_75;
    private Integer golSubiti76_90;

    @OneToMany(mappedBy = "statisticaSquadra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ModuloSquadraStorica> moduli = new ArrayList<>();

    public void addModulo(ModuloSquadraStorica modulo) {
        moduli.add(modulo);
        modulo.setStatisticaSquadra(this);
    }
}