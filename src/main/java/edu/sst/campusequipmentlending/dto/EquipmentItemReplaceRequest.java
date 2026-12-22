package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record EquipmentItemReplaceRequest(
        @NotBlank @Size(max = 120) String assetName,
        @NotBlank @Size(max = 2000) String description,
        @NotNull @Positive Long ownerId,
        @NotNull @Size(min = 1, max = 50) Set<@NotBlank @Size(max = 64) String> tags) {}
