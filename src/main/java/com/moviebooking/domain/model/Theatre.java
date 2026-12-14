package com.moviebooking.domain.model;

import java.util.UUID;

public class Theatre {
    private final UUID id;
    private final String name;
    private final String city;
    private final String address;

    public Theatre(String name,String city,String address){
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("Theater name cannot be null or empty");
        }
        if (city == null || city.isBlank()){
            throw new IllegalArgumentException("Theater city cannot be null or empty");
        }
        if (address == null || address.isBlank()){
            throw new IllegalArgumentException("Theater address cannot be null or empty");
        }
        this.id = UUID.randomUUID();
        this.name = name.trim();
        this.city = city.trim();
        this.address = address.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }
}
