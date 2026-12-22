package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.*;
import edu.sst.campusequipmentlending.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class EquipmentItemService {
    private final EquipmentItemRepository repository;
    private final LendingDeskProfileRepository owners;

    public EquipmentItemService(EquipmentItemRepository repository, LendingDeskProfileRepository owners) {
        this.repository = repository;
        this.owners = owners;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        EquipmentItem entity = new EquipmentItem();
        entity.setAssetName(request.assetName().strip());
        entity.setDescription(request.description().strip());
        entity.setTags(Tags.normalize(request.tags()));
        entity.setOwner(requireOwner(request.ownerId()));
        return save(entity);
    }

    public List<EquipmentItemResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    public EquipmentItemResponse findById(Long id) {
        return response(require(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem entity = require(id);
        entity.setAssetName(request.assetName().strip());
        entity.setDescription(request.description().strip());
        entity.setTags(Tags.normalize(request.tags()));
        entity.setOwner(requireOwner(request.ownerId()));
        return save(entity);
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem entity = require(id);
        if (request.assetName() != null) entity.setAssetName(request.assetName().strip());
        if (request.description() != null) entity.setDescription(request.description().strip());
        if (request.tags() != null) entity.setTags(Tags.normalize(request.tags()));
        if (request.ownerId() != null) entity.setOwner(requireOwner(request.ownerId()));
        return save(entity);
    }

    public List<EquipmentItemResponse> searchByTag(String tag) {
        if (tag.isBlank()) throw new ResponseStatusException(BAD_REQUEST);
        return repository.findDistinctByTag(tag.strip()).stream().map(this::response).toList();
    }

    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        requireOwner(ownerId);
        return repository.findByOwner_Id(ownerId).stream().map(this::response).toList();
    }

    private EquipmentItem require(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    private LendingDeskProfile requireOwner(Long id) {
        return owners.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    private EquipmentItemResponse save(EquipmentItem entity) {
        return response(repository.save(entity));
    }

    private EquipmentItemResponse response(EquipmentItem entity) {
        return new EquipmentItemResponse(entity.getId(), entity.getAssetName(),
                entity.getDescription(), entity.getOwner().getId(), new TreeSet<>(entity.getTags()));
    }
}
