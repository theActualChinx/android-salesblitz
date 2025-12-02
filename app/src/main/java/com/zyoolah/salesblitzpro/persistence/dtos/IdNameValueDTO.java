package com.zyoolah.salesblitzpro.persistence.dtos;

import java.util.UUID;

public class IdNameValueDTO<T> extends IdNameDTO {

    private T value;

    public IdNameValueDTO(UUID id, String name, T value) {
        super(id, name);
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

}
