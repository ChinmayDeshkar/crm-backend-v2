package com.deshkar.code.controller;

import com.deshkar.code.service.CodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/codes")
public class CodeController {

    @Autowired
    CodeService codeService;

    @GetMapping("/getCodesByType/{codeType}")
    public List<String> getCodesByType(@PathVariable String codeType) {
        return codeService.getCodesByType(codeType);
    }
}
