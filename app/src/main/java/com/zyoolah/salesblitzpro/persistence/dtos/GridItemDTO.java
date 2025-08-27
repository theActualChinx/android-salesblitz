package com.zyoolah.salesblitzpro.persistence.dtos;

import android.graphics.drawable.Drawable;

public class GridItemDTO {

    private Drawable icon;
    private String title;
    private Runnable todo;

    public GridItemDTO() {
    }

    public GridItemDTO(Drawable icon, String title, Runnable todo) {
        this.icon = icon;
        this.title = title;
        this.todo = todo;
    }

    public Drawable getIcon() {
        return icon;
    }

    public void setIcon(Drawable icon) {
        this.icon = icon;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Runnable getTodo() {
        return todo;
    }

    public void setTodo(Runnable todo) {
        this.todo = todo;
    }
}
