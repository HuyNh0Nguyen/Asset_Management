package com.training.assetmanagement.system.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Year;

// Khóa dãy: ASSET:<MÃ LOẠI>:<NĂM> · BATCH:<MÃ LOẠI>:<NĂM> · REQUEST:<NĂM>
@Schema(name = "SequenceKey", description = "Sequence key for generating unique identifiers")
public record SequenceKey(String value) {

    private static final String SEPARATOR = ":";

    public static SequenceKey asset(String typeCode, Year year) {
        return ofType(SequenceKind.ASSET, typeCode, year);
    }

    public static SequenceKey batch(String typeCode, Year year) {
        return ofType(SequenceKind.BATCH, typeCode, year);
    }

    public static SequenceKey request(Year year) {
        return new SequenceKey(SequenceKind.REQUEST.name() + SEPARATOR + year.getValue());
    }

    private static SequenceKey ofType(SequenceKind kind, String typeCode, Year year) {
        return new SequenceKey(kind.name() + SEPARATOR + typeCode + SEPARATOR + year.getValue());
    }
}
