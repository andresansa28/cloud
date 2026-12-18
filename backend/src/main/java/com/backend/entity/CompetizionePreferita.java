package com.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "competizione_preferita",
        uniqueConstraints = @UniqueConstraint(columnNames = {"utente_id", "competition_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompetizionePreferita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utente_id", nullable = false)
    private Utente utente;

    @Column(name = "competition_id", nullable = false)
    private Integer competitionId;

    @Column(nullable = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = true)
    private String emblem;
}
