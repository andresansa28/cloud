package com.backend.entity.storico;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@Entity
@Table(name = "squadra_storica")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SquadraStorica {

    //id di api football
    @Id
    private Integer id;

    private String nome;

    private String logo;
    
}