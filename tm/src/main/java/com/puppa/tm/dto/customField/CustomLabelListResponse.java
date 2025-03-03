package com.puppa.tm.dto.customField;

import com.puppa.tm.entity.customField.Item;
import com.puppa.tm.entity.customField.Label;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class CustomLabelListResponse {
    private String label;
    private Long id;
    private List<CustomItemResponse> items;

    public CustomLabelListResponse(final Label label, final List<Item> itemsUnderLabel) {
        List <Item> itemsList = new ArrayList<>();
        this.label = label.getName();
        this.id = label.getId();

        itemsUnderLabel.forEach(item -> {
            if (item.getLabel().getId().equals(label.getId())) {
                itemsList.add(item);
            }
        });

        this.items = itemsList.stream().map(CustomItemResponse::new).collect(Collectors.toList());
    }
}
