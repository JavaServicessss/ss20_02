package com.b2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ArtworkDTO {

    private Long id;

    private String title;

    private String description;

    private boolean published;
}

