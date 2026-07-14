package com.tmsserver.domain.model;

import lombok.Getter;

@Getter
public enum TransactionStatus {
    PENDING("Pending"),
    SETTLED("Settled"),
    FAILED("Failed");

    private final String csvLabel;

    TransactionStatus(String csvLabel) {
        this.csvLabel = csvLabel;
    }

    /**
     * Parses a status coming from the CSV file (e.g. "Settled") into the enum.
     * Case-insensitive so slightly inconsistent CSV data doesn't break loading.
     */
    public static TransactionStatus fromCsvLabel(String label) {
        for (TransactionStatus status : values()) {
            if (status.csvLabel.equalsIgnoreCase(label.trim())) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown transaction status: " + label);
    }
}
