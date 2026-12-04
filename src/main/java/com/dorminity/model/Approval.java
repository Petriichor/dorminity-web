package com.dorminity.model;

public interface Approval {

    void approve(Izin izin);

    void reject(Izin izin, String alasan);
}