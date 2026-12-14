package com.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.backend.entity.dto.RigaClassificaDto;
import com.backend.service.DatiStoriciService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class ProvaStorico {
    
    private final DatiStoriciService service;

    @GetMapping("/prova")
    public List<RigaClassificaDto> prova(@RequestParam Integer league, @RequestParam Integer season){
        return service.getClassificaStorica(league, season);
    }

}

