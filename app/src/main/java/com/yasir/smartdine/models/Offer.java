package com.yasir.smartdine.models;

public class Offer {
    private String offerId;
    private String title;
    private String description;
    private String icon;

    public Offer() {
    }

    public Offer(String offerId, String title, String description, String icon) {
        this.offerId = offerId;
        this.title = title;
        this.description = description;
        this.icon = icon;
    }

    public String getOfferId() {
        return offerId;
    }

    public void setOfferId(String offerId) {
        this.offerId = offerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}

