package org.example.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostResponseRequest {

    private List<PostSummaryRequest> posts;
    private boolean hasPrev;
    private boolean hasNext;
    private int lastPage;
}
