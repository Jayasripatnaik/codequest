package com.codequest.dto;

import jakarta.validation.constraints.NotBlank;

public class SubmitCodeRequest {

    @NotBlank
    private String code;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}
