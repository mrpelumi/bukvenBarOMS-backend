package com.buven.barOMS.entity;

public enum Status {
    ON("On"),
    OFF("Off");

    private final String statusLabel;

    Status(String statusLabel){
        this.statusLabel = statusLabel;
    }

    public String getStatusLabel(){
        return statusLabel;
    }
}
