package com.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.backend.entity.dto.RigaClassificaDto;
import com.backend.service.DatiStoriciService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor
@RequestMapping("/api/storico") 
public class StoricoController {
    
    private final DatiStoriciService service;

    @GetMapping("/classifica")
    public List<RigaClassificaDto> getClassifica(@RequestParam Integer league, @RequestParam Integer season){
        return service.getClassificaStorica(league, season);
    }

}

