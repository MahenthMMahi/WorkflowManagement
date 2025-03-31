package com.puppa.tm.dto.workflow;

import lombok.Data;

import java.util.List;

@Data
public class CustomFieldResponse {
    private String label;
    private String fieldType;
    private List<String> items;
}

