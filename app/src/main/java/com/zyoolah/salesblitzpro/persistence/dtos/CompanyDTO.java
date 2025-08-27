package com.zyoolah.salesblitzpro.persistence.dtos;

import android.graphics.Bitmap;

public class CompanyDTO {

    private String id;
    private String name;
    private Bitmap logo;

    public CompanyDTO(String id, String name, Bitmap logo) {
        this.id = id;
        this.name = name;
        this.logo = logo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Bitmap getLogo() {
        return logo;
    }

    public void setLogo(Bitmap logo) {
        this.logo = logo;
    }
}
