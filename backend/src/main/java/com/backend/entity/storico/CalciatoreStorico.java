package com.backend.entity.storico;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "calciatore_storico")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CalciatoreStorico {

    //id api football
    @Id
    private Integer id;

    private String nome;

    private Integer eta;

    private String nazionalita;

    private String photo;
}