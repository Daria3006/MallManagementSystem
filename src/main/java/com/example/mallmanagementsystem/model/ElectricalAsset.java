package com.example.mallmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "electricalAssets")
public class ElectricalAsset {
    @Id
    @NotBlank(message = "ElectricalAsset ID is required")
    private String id;
    @NotBlank(message = "Floor ID is required")
    @Column(name = "floor_id")
    private String floorId;
    @NotNull(message = "ElectricalAsset Type is required")
    @Enumerated(EnumType.STRING)
    private ElectricalAssetType type;
    @NotNull(message = "ElectricalAsset Status is required")
    @Enumerated(EnumType.STRING)
    private ElectricalAssetStatus status;

    public ElectricalAsset() {
    }

    public ElectricalAsset(String id, String floorId, ElectricalAssetType type, ElectricalAssetStatus status) {
        this.id = id;
        this.floorId = floorId;
        this.type = type;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFloorId() {
        return floorId;
    }

    public void setFloorId(String floorId) {
        this.floorId = floorId;
    }

    public ElectricalAssetType getType() {
        return type;
    }

    public void setType(ElectricalAssetType type) {
        this.type = type;
    }

    public ElectricalAssetStatus getStatus() {
        return status;
    }

    public void setStatus(ElectricalAssetStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ElectricalAsset{" +
                "id='" + id + '\'' +
                ", floorId='" + floorId + '\'' +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
