package com.zyoolah.salesblitzpro.persistence.dtos;

import java.util.UUID;

public class IdNameDTO {

    private UUID id;
    private String name;

    public IdNameDTO(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
