package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {
    Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);

    @Query(value = "select distinct e from LendingDeskProfile e join e.tags t where lower(t) = lower(:tag)",
           countQuery = "select count(distinct e.id) from LendingDeskProfile e join e.tags t where lower(t) = lower(:tag)")
    Page<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
