package com.p2p.domain;

public class Borrower {

    // Status verifikasi KYC (Know Your Customer)
    private boolean verified;

    // Nilai credit score borrower
    private int creditScore;

    // Constructor untuk inisialisasi data borrower
    public Borrower(boolean verified, int creditScore) {
        this.verified = verified;
        this.creditScore = creditScore;
    }

    // Getter untuk mengecek apakah borrower sudah verified
    public boolean isVerified() {
        return verified;
    }

    // Getter untuk mengambil credit score
    public int getCreditScore() {
        return creditScore;
    }

    // ========================
    // DOMAIN BEHAVIOR (Fowler: Move Method)
    // Business logic dipindahkan ke domain
    // ========================
    public boolean canApplyLoan() {
        return verified;
    }
}
