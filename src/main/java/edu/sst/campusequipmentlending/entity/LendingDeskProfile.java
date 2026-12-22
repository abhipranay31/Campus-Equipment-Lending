package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "profiles")
public class LendingDeskProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String deskName;

    @Column(nullable = false, length = 2000)
    private String equipmentSummary;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @ElementCollection
    @CollectionTable(name = "profiles_tags", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "tag", nullable = false, length = 64)
    private Set<String> tags = new LinkedHashSet<>();

    public Long getId() { return id; }
    public String getDeskName() { return deskName; }
    public void setDeskName(String value) { deskName = value; }
    public String getEquipmentSummary() { return equipmentSummary; }
    public void setEquipmentSummary(String value) { equipmentSummary = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }
    public Set<String> getTags() { return tags; }

    public void setTags(Set<String> values) {
        tags.clear();
        tags.addAll(values);
    }
}
