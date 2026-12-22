package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "listings")
public class EquipmentItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String assetName;

    @Column(nullable = false, length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private LendingDeskProfile owner;

    @ElementCollection
    @CollectionTable(name = "listings_tags", joinColumns = @JoinColumn(name = "listing_id"))
    @Column(name = "tag", nullable = false, length = 64)
    private Set<String> tags = new LinkedHashSet<>();

    public Long getId() { return id; }
    public String getAssetName() { return assetName; }
    public void setAssetName(String value) { assetName = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
    public LendingDeskProfile getOwner() { return owner; }
    public void setOwner(LendingDeskProfile value) { owner = value; }
    public Set<String> getTags() { return tags; }

    public void setTags(Set<String> values) {
        tags.clear();
        tags.addAll(values);
    }
}
