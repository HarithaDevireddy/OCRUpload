package com.example.ocr.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ocr.service.PedimentoService;

@RestController
@RequestMapping("/pedimento")
public class PedimentoController {

    @Autowired
    private PedimentoService pedimentoService;

    @GetMapping("/process")
    public Map<String, Object> process() throws Exception {
        // hardcoded sample file
        return pedimentoService.processPedimento("src/main/resources/pedimento items pdf.pdf");
    }
}