package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

public class LendingDeskProfilePatchRequest {
    @Size(min = 2, max = 100)
    private String deskName;

    @Size(min = 5, max = 1000)
    private String equipmentSummary;

    @Email @Size(min = 1, max = 254)
    private String email;

    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;

    public String deskName() { return deskName; }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDeskName(String deskName) {
        this.deskName = RequestText.trim(deskName);
    }

    public String equipmentSummary() { return equipmentSummary; }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = RequestText.trim(equipmentSummary);
    }

    public String email() { return email; }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String email) {
        this.email = RequestText.trim(email);
    }

    public List<String> tags() { return tags; }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTags(List<String> tags) {
        this.tags = RequestText.trimTags(tags);
    }
}
