package com.dorminity.exception;

/**
 * Dilempar ketika proses login gagal (nomor induk tidak ditemukan / password salah).
 */
public class LoginGagalException extends Exception {

    private static final long serialVersionUID = 1L;

    public LoginGagalException() {
        super();
    }

    public LoginGagalException(String message) {
        super(message);
    }
}