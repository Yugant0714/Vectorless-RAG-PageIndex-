package com.example.Vectorless_RAG.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageIndex {
    int pageNumber;
    String title;
}
