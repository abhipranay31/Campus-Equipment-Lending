package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

public class EquipmentItemPatchRequest {
    @Size(min = 2, max = 100)
    private String assetName;

    @Size(min = 5, max = 1000)
    private String description;

    @Positive
    private Long ownerId;

    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;

    public String assetName() { return assetName; }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setAssetName(String assetName) {
        this.assetName = RequestText.trim(assetName);
    }

    public String description() { return description; }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String description) {
        this.description = RequestText.trim(description);
    }

    public Long ownerId() { return ownerId; }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> tags() { return tags; }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTags(List<String> tags) {
        this.tags = RequestText.trimTags(tags);
    }
}
