package com.p2p.service;

import com.p2p.domain.Borrower;
import com.p2p.domain.Loan;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;

public class LoanService {

    // Logger Log4j2 untuk class ini
    private static final Logger logger = LogManager.getLogger(LoanService.class);

    // Threshold minimum credit score untuk mendapat persetujuan pinjaman
    private static final int CREDIT_SCORE_THRESHOLD = 600;

    /**
     * Membuat permohonan loan baru dari seorang borrower.
     *
     * Proses:
     * 1. Validasi status KYC borrower (TC-01)
     * 2. Validasi jumlah pinjaman (TC-02)
     * 3. Penilaian credit score (TC-03 dan TC-04)
     */
    public Loan createLoan(Borrower borrower, BigDecimal amount) {
        logger.info("=== Memulai proses pengajuan loan ===");
        logger.info("Borrower verified: {}, Credit Score: {}, Amount: {}",
                borrower.isVerified(), borrower.getCreditScore(), amount);

        // ========================
        // VALIDASI 1: Status KYC Borrower (TC-01)
        // Fowler: Extract Method → validateBorrower()
        // ========================
        validateBorrower(borrower);

        // ========================
        // VALIDASI 2: Jumlah Pinjaman (TC-02)
        // Fowler: Extract Method → validateAmount()
        // ========================
        validateAmount(amount);

        // ========================
        // CREATE LOAN (domain object)
        // ========================
        Loan loan = new Loan();
        logger.info("Loan berhasil dibuat dengan status awal: {}", loan.getStatus());

        // ========================
        // BUSINESS ACTION: Credit Scoring (TC-03 dan TC-04)
        // Fowler: Replace Conditional Logic → domain behavior
        // ========================
        if (borrower.getCreditScore() >= CREDIT_SCORE_THRESHOLD) {
            loan.approve();
            logger.info("Loan DISETUJUI. Credit score {} >= threshold {}",
                    borrower.getCreditScore(), CREDIT_SCORE_THRESHOLD);
        } else {
            loan.reject();
            logger.warn("Loan DITOLAK. Credit score {} < threshold {}",
                    borrower.getCreditScore(), CREDIT_SCORE_THRESHOLD);
        }

        logger.info("=== Proses loan selesai. Status akhir: {} ===", loan.getStatus());
        return loan;
    }

    // ========================
    // PRIVATE VALIDATION METHODS
    // Fowler: Extract Method
    // ========================

    private void validateBorrower(Borrower borrower) {
        logger.debug("Memvalidasi status KYC borrower...");
        if (!borrower.canApplyLoan()) {
            logger.error("GAGAL: Borrower belum terverifikasi (KYC = false). Loan ditolak.");
            throw new IllegalArgumentException("Borrower not verified");
        }
        logger.debug("Validasi KYC berhasil. Borrower terverifikasi.");
    }

    private void validateAmount(BigDecimal amount) {
        logger.debug("Memvalidasi jumlah pinjaman: {}", amount);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("GAGAL: Jumlah pinjaman tidak valid: {}. Amount harus > 0.", amount);
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        logger.debug("Validasi amount berhasil. Amount {} valid.", amount);
    }
}
