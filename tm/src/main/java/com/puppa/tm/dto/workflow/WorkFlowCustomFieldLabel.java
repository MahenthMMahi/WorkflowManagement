package com.puppa.tm.dto.workflow;

import lombok.Data;

import java.util.List;

@Data
public class WorkFlowCustomFieldLabel {
    private String label;
    private List<String> items;
}
