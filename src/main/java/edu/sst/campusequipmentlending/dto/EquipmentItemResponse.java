package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public record EquipmentItemResponse(
        Long id,
        String assetName,
        String description,
        Long ownerId,
        Set<String> tags) {}
