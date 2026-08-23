package com.voiceshopping.dto;

import lombok.Data;

@Data
public class CommandRequest {
    private String text;
    private String language; // en, hi, te
}
