package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

// Lô gốc khi tách lô ("Tách từ lô X")
@Schema(name = "BatchRef", description = "Reference to the original batch when splitting a batch")
public record BatchRef(UUID id, String code) {
}
