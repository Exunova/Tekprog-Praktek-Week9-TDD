package com.p2p.domain;

// Class ini merepresentasikan pinjaman dalam sistem P2P Lending
public class Loan {

    // Enum untuk status loan
    public enum Status {
        PENDING,
        APPROVED,
        REJECTED
    }

    private Status status;

    // Saat loan dibuat, status awal adalah PENDING
    public Loan() {
        this.status = Status.PENDING;
    }

    // Setter untuk mengubah status loan
    public void setStatus(Status status) {
        this.status = status;
    }

    // Getter untuk membaca status loan
    public Status getStatus() {
        return status;
    }

    // ========================
    // DOMAIN BEHAVIOR
    // Fowler: Replace Conditional Logic
    // Loan mengontrol state-nya sendiri
    // ========================
    public void approve() {
        this.status = Status.APPROVED;
    }

    public void reject() {
        this.status = Status.REJECTED;
    }
}
