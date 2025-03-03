package com.puppa.tm.dto.customField;

import com.puppa.tm.entity.customField.Item;
import lombok.Data;

import java.util.List;

@Data
public class CustomItemResponse {
    private String value;
    private Long id;

    public CustomItemResponse(Item item) {
        this.value = item.getValue();
        this.id = item.getId();
    }
}
