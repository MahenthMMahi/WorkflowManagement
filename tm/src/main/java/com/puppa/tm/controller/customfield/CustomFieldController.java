package com.puppa.tm.controller.customfield;


import com.puppa.tm.dto.customField.CustomFieldItemCreateRequest;
import com.puppa.tm.dto.customField.CustomFieldLabelCreateRequest;
import com.puppa.tm.dto.customField.CustomLabelListResponse;
import com.puppa.tm.entity.customField.FieldType;
import com.puppa.tm.entity.customField.Item;
import com.puppa.tm.entity.customField.Label;
import com.puppa.tm.service.customField.CustomFieldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/custom-fields/")
public class CustomFieldController {

    @Autowired
    private CustomFieldService service;

    @PostMapping("/field-type/{name}")
    public FieldType createFieldType(@PathVariable String name) {
        return service.createFieldType(name);
    }

    @GetMapping("/field-types")
    public List<FieldType> getAllFieldTypes() {
        return service.getAllFieldTypes();
    }

    @GetMapping("/items/{companyId}")
    public Map<String, List<CustomLabelListResponse>> getItems(@PathVariable Long companyId) {
        return service.getItemsByCompany(companyId);
    }
}
