package com.example.projectt.dto;

import java.util.List;

/** Result of loading products from a text file: how many were added and why the other lines were skipped. */
public record ImportResult(int added, List<String> messages) {
}
