package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record LendingDeskProfileReplaceRequest(
        @NotBlank @Size(max = 120) String deskName,
        @NotBlank @Size(max = 2000) String equipmentSummary,
        @NotBlank @Email @Size(min = 3, max = 254) String email,
        @NotNull @Size(min = 1, max = 50) Set<@NotBlank @Size(max = 64) String> tags) {}
