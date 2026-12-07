package com.greenmove.api.dto;

import lombok.Data;

@Data
public class LoginResponseDTO extends MessageResponseDTO {
    private String jwt;
}
