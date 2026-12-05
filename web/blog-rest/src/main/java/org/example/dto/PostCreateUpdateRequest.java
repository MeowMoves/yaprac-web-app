package org.example.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostCreateUpdateRequest {

    private Long id; // Используется только при редактировании
    private String title;
    private String text;
    private List<String> tags;
}
