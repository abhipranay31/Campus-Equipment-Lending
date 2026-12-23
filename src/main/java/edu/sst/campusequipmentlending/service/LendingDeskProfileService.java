package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.*;
import edu.sst.campusequipmentlending.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import edu.sst.campusequipmentlending.exception.*;
import org.springframework.data.domain.Page;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class LendingDeskProfileService {
    private final LendingDeskProfileRepository repository;

    public LendingDeskProfileService(LendingDeskProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        LendingDeskProfile entity = new LendingDeskProfile();
        entity.setDeskName(request.deskName().strip());
        entity.setEquipmentSummary(request.equipmentSummary().strip());
        entity.setTags(Tags.normalize(request.tags()));
        setEmail(entity, request.email());
        return save(entity);
    }

    public LendingDeskProfilePageResponse findAll(int page, int size) {
        return response(repository.findAll(Paging.of(page, size)));
    }

    public LendingDeskProfileResponse findById(Long id) {
        return response(require(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile entity = require(id);
        entity.setDeskName(request.deskName().strip());
        entity.setEquipmentSummary(request.equipmentSummary().strip());
        entity.setTags(Tags.normalize(request.tags()));
        setEmail(entity, request.email());
        return save(entity);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile entity = require(id);
        if (request.deskName() != null) entity.setDeskName(request.deskName().strip());
        if (request.equipmentSummary() != null) entity.setEquipmentSummary(request.equipmentSummary().strip());
        if (request.tags() != null) entity.setTags(Tags.normalize(request.tags()));
        if (request.email() != null) setEmail(entity, request.email());
        return save(entity);
    }

    public LendingDeskProfilePageResponse searchByTag(String tag, int page, int size) {
        return response(repository.findDistinctByTag(Paging.tag(tag), Paging.of(page, size)));
    }

    private LendingDeskProfile require(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new LendingDeskProfileNotFoundException("LendingDeskProfile " + id + " not found"));
    }

    private void setEmail(LendingDeskProfile entity, String input) {
        String email = input.strip().toLowerCase(Locale.ROOT);
        repository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(entity.getId()))
                .ifPresent(other -> { throw new DuplicateLendingDeskProfileEmailException("Contact email already registered"); });
        entity.setEmail(email);
    }

    private LendingDeskProfileResponse save(LendingDeskProfile entity) {
        try {
            LendingDeskProfile saved = repository.save(entity);
            repository.flush();
            return response(saved);
        } catch (DataIntegrityViolationException ex) {
            // Concurrent requests can both pass the initial email lookup.
            throw new DuplicateLendingDeskProfileEmailException("Contact email already registered");
        }
    }

    private LendingDeskProfileResponse response(LendingDeskProfile entity) {
        return new LendingDeskProfileResponse(entity.getId(), entity.getDeskName(),
                entity.getEquipmentSummary(), entity.getEmail(), new TreeSet<>(entity.getTags()));
    }

    private LendingDeskProfilePageResponse response(Page<LendingDeskProfile> result) {
        return new LendingDeskProfilePageResponse(result.map(this::response).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages(), result.getTotalElements() == 0 || result.isFirst(),
                result.isLast());
    }
}
