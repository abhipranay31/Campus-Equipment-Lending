package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.*;
import edu.sst.campusequipmentlending.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import edu.sst.campusequipmentlending.exception.*;
import org.springframework.data.domain.Page;
import java.util.*;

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

    public EquipmentItemPageResponse findAll(int page, int size) {
        return response(repository.findAll(Paging.of(page, size)));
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

    public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
        return response(repository.findDistinctByTag(Paging.tag(tag), Paging.of(page, size)));
    }

    public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
        requireOwner(ownerId);
        return response(repository.findByOwner_Id(ownerId, Paging.of(page, size)));
    }

    private EquipmentItem require(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new EquipmentItemNotFoundException("EquipmentItem " + id + " not found"));
    }

    private LendingDeskProfile requireOwner(Long id) {
        return owners.findById(id).orElseThrow(() ->
                new LendingDeskProfileNotFoundException("LendingDeskProfile " + id + " not found"));
    }

    private EquipmentItemResponse save(EquipmentItem entity) {
        return response(repository.save(entity));
    }

    private EquipmentItemResponse response(EquipmentItem entity) {
        return new EquipmentItemResponse(entity.getId(), entity.getAssetName(),
                entity.getDescription(), entity.getOwner().getId(), new TreeSet<>(entity.getTags()));
    }

    private EquipmentItemPageResponse response(Page<EquipmentItem> result) {
        return new EquipmentItemPageResponse(result.map(this::response).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages(), result.getTotalElements() == 0 || result.isFirst(),
                result.isLast());
    }
}
