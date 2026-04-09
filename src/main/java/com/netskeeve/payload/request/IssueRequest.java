package com.netskeeve.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IssueRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotBlank
    private String category;

    @NotBlank
    private String location;
    
    // image upload will be handled via multipart form data, so we might receive DTO + file, or just receive discrete params.
    // For simplicity, we can do @ModelAttribute or distinct RequestParams in the controller.
}
