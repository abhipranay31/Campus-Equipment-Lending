package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record EquipmentItemCreateRequest(
        @NotBlank @Size(min = 2, max = 100) String assetName,
        @NotBlank @Size(min = 5, max = 1000) String description,
        @NotNull @Positive Long ownerId,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tags) {
    public EquipmentItemCreateRequest {
        assetName = RequestText.trim(assetName);
        description = RequestText.trim(description);
        tags = RequestText.trimTags(tags);
    }
}
