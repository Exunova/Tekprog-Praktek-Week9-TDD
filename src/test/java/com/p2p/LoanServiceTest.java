package com.p2p;

import com.p2p.domain.Borrower;
import com.p2p.domain.Loan;
import com.p2p.service.LoanService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class LoanServiceTest {

    // Logger Log4j2 untuk mencatat aktivitas pengujian
    private static final Logger logger = LogManager.getLogger(LoanServiceTest.class);

    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanService = new LoanService();
        logger.info("----------------------------------------------");
        logger.info("Inisialisasi LoanService untuk pengujian baru.");
    }

    // ============================================================
    // TC-01
    // Nama   : shouldRejectLoanWhenBorrowerNotVerified
    // Skenario: Borrower tidak terverifikasi (KYC = false)
    //           mengajukan loan
    // Expected: Exception dilempar, loan tidak dibuat
    // ============================================================
    @Test
    void shouldRejectLoanWhenBorrowerNotVerified() {
        logger.info("[TC-01] MULAI: shouldRejectLoanWhenBorrowerNotVerified");

        // =========================
        // Arrange (Kondisi Awal)
        // =========================
        // Borrower belum lolos proses KYC (verified = false)
        Borrower borrower = new Borrower(false, 700);
        // Jumlah pinjaman valid
        BigDecimal amount = BigDecimal.valueOf(1000);

        logger.info("[TC-01] Arrange: Borrower verified={}, creditScore={}, amount={}",
                borrower.isVerified(), borrower.getCreditScore(), amount);

        // =========================
        // Act & Assert
        // =========================
        // Sistem harus melempar IllegalArgumentException
        // karena borrower belum terverifikasi KYC
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loanService.createLoan(borrower, amount),
                "Harus melempar exception saat borrower belum terverifikasi"
        );

        logger.info("[TC-01] Assert: Exception berhasil dilempar - '{}'", exception.getMessage());
        assertEquals("Borrower not verified", exception.getMessage());
        logger.info("[TC-01] SELESAI: TC-01 PASSED");
    }

    // ============================================================
    // TC-02
    // Nama   : shouldRejectLoanWhenAmountIsZeroOrNegative
    // Skenario: Borrower valid (KYC = true),
    //           namun amount yang diajukan = 0 atau negatif
    // Expected: Exception dilempar, loan tidak dibuat
    // ============================================================
    @Test
    void shouldRejectLoanWhenAmountIsZeroOrNegative() {
        logger.info("[TC-02] MULAI: shouldRejectLoanWhenAmountIsZeroOrNegative");

        // =========================
        // Arrange (Kondisi Awal)
        // =========================
        // Borrower sudah lolos KYC dan memiliki credit score baik
        Borrower borrower = new Borrower(true, 700);
        // Amount tidak valid: bernilai nol
        BigDecimal amountZero = BigDecimal.ZERO;
        // Amount tidak valid: bernilai negatif
        BigDecimal amountNegative = BigDecimal.valueOf(-500);

        logger.info("[TC-02] Arrange: Borrower verified={}, creditScore={}",
                borrower.isVerified(), borrower.getCreditScore());
        logger.info("[TC-02] Arrange: amountZero={}, amountNegative={}", amountZero, amountNegative);

        // =========================
        // Act & Assert - Kasus amount = 0
        // =========================
        IllegalArgumentException exceptionZero = assertThrows(
                IllegalArgumentException.class,
                () -> loanService.createLoan(borrower, amountZero),
                "Harus melempar exception saat amount = 0"
        );

        logger.info("[TC-02] Assert (amount=0): Exception dilempar - '{}'", exceptionZero.getMessage());
        assertEquals("Amount must be greater than 0", exceptionZero.getMessage());

        // =========================
        // Act & Assert - Kasus amount negatif
        // =========================
        IllegalArgumentException exceptionNegative = assertThrows(
                IllegalArgumentException.class,
                () -> loanService.createLoan(borrower, amountNegative),
                "Harus melempar exception saat amount negatif"
        );

        logger.info("[TC-02] Assert (amount negatif): Exception dilempar - '{}'", exceptionNegative.getMessage());
        assertEquals("Amount must be greater than 0", exceptionNegative.getMessage());
        logger.info("[TC-02] SELESAI: TC-02 PASSED");
    }

    // ============================================================
    // TC-03
    // Nama   : shouldApproveLoanWhenCreditScoreHigh
    // Skenario: Borrower verified (KYC = true),
    //           credit score >= threshold (600)
    // Expected: Loan mendapat status = APPROVED
    // ============================================================
    @Test
    void shouldApproveLoanWhenCreditScoreHigh() {
        logger.info("[TC-03] MULAI: shouldApproveLoanWhenCreditScoreHigh");

        // =========================
        // Arrange (Kondisi Awal)
        // =========================
        // Borrower sudah lolos KYC dengan credit score tinggi (>= 600)
        Borrower borrower = new Borrower(true, 750);
        // Jumlah pinjaman valid
        BigDecimal amount = BigDecimal.valueOf(5000);

        logger.info("[TC-03] Arrange: Borrower verified={}, creditScore={}, amount={}",
                borrower.isVerified(), borrower.getCreditScore(), amount);

        // =========================
        // Act (Tindakan)
        // =========================
        // Borrower mengajukan loan dengan credit score yang memenuhi threshold
        Loan loan = loanService.createLoan(borrower, amount);

        logger.info("[TC-03] Act: Loan berhasil dibuat dengan status = {}", loan.getStatus());

        // =========================
        // Assert (Hasil yang Diharapkan)
        // =========================
        // Loan harus disetujui karena credit score memenuhi syarat
        assertEquals(Loan.Status.APPROVED, loan.getStatus(),
                "Status loan harus APPROVED saat credit score >= threshold");

        logger.info("[TC-03] Assert: loan.getStatus() = {} (APPROVED) - Sesuai ekspektasi", loan.getStatus());
        logger.info("[TC-03] SELESAI: TC-03 PASSED");
    }

    // ============================================================
    // TC-04
    // Nama   : shouldRejectLoanWhenCreditScoreLow
    // Skenario: Borrower verified (KYC = true),
    //           credit score < threshold (600)
    // Expected: Loan mendapat status = REJECTED
    // ============================================================
    @Test
    void shouldRejectLoanWhenCreditScoreLow() {
        logger.info("[TC-04] MULAI: shouldRejectLoanWhenCreditScoreLow");

        // =========================
        // Arrange (Kondisi Awal)
        // =========================
        // Borrower sudah lolos KYC tetapi credit score rendah (< 600)
        Borrower borrower = new Borrower(true, 450);
        // Jumlah pinjaman valid
        BigDecimal amount = BigDecimal.valueOf(3000);

        logger.info("[TC-04] Arrange: Borrower verified={}, creditScore={}, amount={}",
                borrower.isVerified(), borrower.getCreditScore(), amount);

        // =========================
        // Act (Tindakan)
        // =========================
        // Borrower mengajukan loan dengan credit score di bawah threshold
        Loan loan = loanService.createLoan(borrower, amount);

        logger.info("[TC-04] Act: Loan dibuat dengan status = {}", loan.getStatus());

        // =========================
        // Assert (Hasil yang Diharapkan)
        // =========================
        // Loan harus ditolak karena credit score tidak memenuhi syarat
        assertEquals(Loan.Status.REJECTED, loan.getStatus(),
                "Status loan harus REJECTED saat credit score < threshold");

        logger.info("[TC-04] Assert: loan.getStatus() = {} (REJECTED) - Sesuai ekspektasi", loan.getStatus());
        logger.info("[TC-04] SELESAI: TC-04 PASSED");
    }
}
