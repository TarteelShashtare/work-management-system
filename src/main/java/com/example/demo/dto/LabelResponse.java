package com.example.demo.dto;

public class LabelResponse {

    private Long id;
    private String name;

    public LabelResponse() {
    }

    public LabelResponse(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
