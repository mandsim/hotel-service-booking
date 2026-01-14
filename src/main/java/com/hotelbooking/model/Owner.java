package com.hotelbooking.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Владелец недвижимости
 */
@Entity
@Table(name = "owners")
public class Owner extends User {

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Property> properties = new ArrayList<>();

    public Owner() {
        super();
        this.role = UserRole.OWNER;
    }

    public Owner(String name, String email, String password) {
        super(name, email, password, UserRole.OWNER);
    }


    // Getters and Setters
    public List<Property> getProperties() {
        return properties;
    }

    public void setProperties(List<Property> properties) {
        this.properties = properties;
    }
}