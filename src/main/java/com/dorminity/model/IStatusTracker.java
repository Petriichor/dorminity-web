package com.dorminity.model;

/**
 * Kontrak untuk pelacakan status perbaikan laporan kerusakan.
 */
public interface IStatusTracker {

    void updateStatusPerbaikan(String statusBaru);
}
