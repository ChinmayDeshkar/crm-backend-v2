package com.deshkar.code.service;

import com.deshkar.code.dto.Code;

import java.util.List;

public interface CodeService {

    Code getCode(Long codeId);
    Code getCode(String code, String CodeType);
    List<String> getCodesByType(String codeType);
}
