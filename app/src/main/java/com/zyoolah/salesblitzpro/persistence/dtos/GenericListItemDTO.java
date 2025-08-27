package com.zyoolah.salesblitzpro.persistence.dtos;

public class GenericListItemDTO {

    private int image;
    private String name;
    private String description;
    private String value;
    private String id;

    public GenericListItemDTO(int imageResId, String name, String description, String value, String id) {
        this.image = imageResId;
        this.name = name;
        this.description = description;
        this.value = value;
        this.id = id;
    }

    public GenericListItemDTO(int imageResId, String name, String description, String value) {
        this.image = imageResId;
        this.name = name;
        this.description = description;
        this.value = value;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getImageResId() {
        return image;
    }

    public void setImageResId(int imageResId) {
        this.image = imageResId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
