package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record LendingDeskProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String deskName,
        @NotBlank @Size(min = 5, max = 1000) String equipmentSummary,
        @NotBlank @Email @Size(min = 1, max = 254) String email,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tags) {
    public LendingDeskProfileReplaceRequest {
        deskName = RequestText.trim(deskName);
        equipmentSummary = RequestText.trim(equipmentSummary);
        email = RequestText.trim(email);
        tags = RequestText.trimTags(tags);
    }
}
