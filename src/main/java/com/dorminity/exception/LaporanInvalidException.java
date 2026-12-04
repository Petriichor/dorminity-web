package com.dorminity.exception;

/**
 * Custom exception fitur Pelaporan Kerusakan.
 * Dilempar ketika deskripsi laporan kosong (null atau hanya spasi).
 */
public class LaporanInvalidException extends Exception {

    public LaporanInvalidException() {
        super();
    }

    public LaporanInvalidException(String message) {
        super(message);
    }
}
