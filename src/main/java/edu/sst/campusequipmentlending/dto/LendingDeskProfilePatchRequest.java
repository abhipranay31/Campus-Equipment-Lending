package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record LendingDeskProfilePatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 120) String deskName,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String equipmentSummary,
        @Email @Size(min = 3, max = 254) String email,
        @Size(min = 1, max = 50) Set<@NotBlank @Size(max = 64) String> tags) {}
