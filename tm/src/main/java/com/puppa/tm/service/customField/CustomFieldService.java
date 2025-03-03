package com.puppa.tm.service.customField;

import com.puppa.tm.dto.customField.*;
import com.puppa.tm.entity.customField.FieldType;
import com.puppa.tm.entity.customField.Item;
import com.puppa.tm.entity.customField.Label;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.repository.customField.FieldTypeRepository;
import com.puppa.tm.repository.customField.ItemRepository;
import com.puppa.tm.repository.customField.LabelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomFieldService {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private FieldTypeRepository fieldTypeRepository;

    @Autowired
    private LabelRepository labelRepository;

    @Autowired
    private ItemRepository itemRepository;

    public FieldType createFieldType(String name) {
        return fieldTypeRepository.save(new FieldType(null, name));
    }
    public List<FieldType> getAllFieldTypes() {
        return fieldTypeRepository.findAll();
    }

    public Map<String, List<CustomLabelListResponse>> getItemsByCompany(final Long companyId) {
        final List<Item> items = itemRepository.findByCompanyId(companyId);
        // Group items by their FieldType
        final Map<FieldType, List<Item>> itemsByFieldType = items.stream()
                .collect(Collectors.groupingBy(item -> item.getLabel().getFieldType()));
        final Map<String, List<CustomLabelListResponse>> fields = new HashMap<>();

        itemsByFieldType.forEach((fieldType, fieldItems) -> {
            // Group items by their Label
            Map<Label, List<Item>> itemsByLabel = fieldItems.stream()
                    .collect(Collectors.groupingBy(Item::getLabel));

            // Create response list
            List<CustomLabelListResponse> labelList = itemsByLabel.entrySet().stream()
                    .map(entry -> new CustomLabelListResponse(entry.getKey(), entry.getValue()))
                    .toList();

            fields.put(fieldType.getName(), labelList);
        });
        return fields;
    }
}
