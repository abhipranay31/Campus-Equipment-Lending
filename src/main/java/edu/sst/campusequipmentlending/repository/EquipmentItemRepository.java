package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {
    Page<EquipmentItem> findByOwner_Id(Long ownerId, Pageable pageable);

    @Query(value = "select distinct e from EquipmentItem e join e.tags t where lower(t) = lower(:tag)",
           countQuery = "select count(distinct e.id) from EquipmentItem e join e.tags t where lower(t) = lower(:tag)")
    Page<EquipmentItem> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
