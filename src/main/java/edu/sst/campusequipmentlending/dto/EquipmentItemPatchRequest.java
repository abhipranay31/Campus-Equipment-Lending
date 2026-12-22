package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record EquipmentItemPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 120) String assetName,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String description,
        @Positive Long ownerId,
        @Size(min = 1, max = 50) Set<@NotBlank @Size(max = 64) String> tags) {}
