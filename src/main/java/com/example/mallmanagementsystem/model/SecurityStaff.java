package com.example.mallmanagementsystem.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
public class SecurityStaff extends Staff {
    @NotBlank(message = "BadgeNo is required")
    @Positive(message = "BadgeNo must pe positive")
    private String badgeNo;

    public SecurityStaff() {
    }

    public SecurityStaff(String id, String name, String badgeNo) {
        super(id, name);
        this.badgeNo = badgeNo;
    }

    public String getBadgeNo() {
        return badgeNo;
    }

    public void setBadgeNo(String badgeNo) {
        this.badgeNo = badgeNo;
    }

    @Override
    public String toString() {
        return "SecurityStaff{" +
                "BadgeNo='" + badgeNo + '\'' +
                ", id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                '}';
    }
}
