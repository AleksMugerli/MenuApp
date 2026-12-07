package com.example.myapplication.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class VolleyballItem implements Serializable {
    private String id;
    private String title;
    private String category;
    private String shortDescription;
    private String longDescription;
    private String extraInfo;
    private float rating;
    private boolean isFavorite;
    private boolean isFeatured;

    public VolleyballItem() {
        this.id = UUID.randomUUID().toString();
    }

    public VolleyballItem(String title, String category, String shortDescription, String longDescription, String extraInfo, float rating, boolean isFavorite, boolean isFeatured) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.category = category;
        this.shortDescription = shortDescription;
        this.longDescription = longDescription;
        this.extraInfo = extraInfo;
        this.rating = rating;
        this.isFavorite = isFavorite;
        this.isFeatured = isFeatured;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getLongDescription() {
        return longDescription;
    }

    public void setLongDescription(String longDescription) {
        this.longDescription = longDescription;
    }

    public String getExtraInfo() {
        return extraInfo;
    }

    public void setExtraInfo(String extraInfo) {
        this.extraInfo = extraInfo;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VolleyballItem item = (VolleyballItem) o;
        return Objects.equals(id, item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}