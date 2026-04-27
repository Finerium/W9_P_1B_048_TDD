package com.p2p;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.p2p.domain.Borrower;
import com.p2p.domain.Loan;
import com.p2p.service.LoanService;

public class LoanServiceTest {

    private static final Logger logger = LogManager.getLogger(LoanServiceTest.class);

    // =====================================================
    // TC-01
    // shouldRejectLoanWhenBorrowerNotVerified
    // Borrower KYC=false, mengajukan loan -> harus exception
    // =====================================================
    @Test
    void shouldRejectLoanWhenBorrowerNotVerified() {
        logger.info("=== TC-01: shouldRejectLoanWhenBorrowerNotVerified ===");

        // Arrange
        Borrower borrower = new Borrower(false, 700);
        LoanService loanService = new LoanService();
        BigDecimal amount = BigDecimal.valueOf(1000);

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> loanService.createLoan(borrower, amount)
        );
        logger.info("TC-01 lulus: exception terlempar -> {}", ex.getMessage());
        assertEquals("Borrower not verified", ex.getMessage());
    }

    // =====================================================
    // TC-02
    // shouldRejectLoanWhenAmountIsZeroOrNegative
    // Borrower valid, amount <= 0 -> harus exception
    // =====================================================
    @Test
    void shouldRejectLoanWhenAmountIsZeroOrNegative() {
        logger.info("=== TC-02: shouldRejectLoanWhenAmountIsZeroOrNegative ===");

        // Arrange
        Borrower borrower = new Borrower(true, 700);
        LoanService loanService = new LoanService();
        BigDecimal zero = BigDecimal.ZERO;
        BigDecimal negative = BigDecimal.valueOf(-500);

        // Act + Assert (amount = 0)
        IllegalArgumentException exZero = assertThrows(
                IllegalArgumentException.class,
                () -> loanService.createLoan(borrower, zero)
        );
        logger.info("TC-02 (amount=0) lulus: {}", exZero.getMessage());

        // Act + Assert (amount < 0)
        IllegalArgumentException exNeg = assertThrows(
                IllegalArgumentException.class,
                () -> loanService.createLoan(borrower, negative)
        );
        logger.info("TC-02 (amount<0) lulus: {}", exNeg.getMessage());

        assertEquals("Amount must be greater than zero", exZero.getMessage());
        assertEquals("Amount must be greater than zero", exNeg.getMessage());
    }

    // =====================================================
    // TC-03
    // shouldApproveLoanWhenCreditScoreHigh
    // Borrower verified, credit score >= threshold -> APPROVED
    // =====================================================
    @Test
    void shouldApproveLoanWhenCreditScoreHigh() {
        logger.info("=== TC-03: shouldApproveLoanWhenCreditScoreHigh ===");

        // Arrange
        Borrower borrower = new Borrower(true, 750);
        LoanService loanService = new LoanService();
        BigDecimal amount = BigDecimal.valueOf(2000);

        // Act
        Loan loan = loanService.createLoan(borrower, amount);
        logger.info("TC-03 status loan = {}", loan.getStatus());

        // Assert
        assertEquals(Loan.Status.APPROVED, loan.getStatus());
    }

    // =====================================================
    // TC-04
    // shouldRejectLoanWhenCreditScoreLow
    // Borrower verified, credit score < threshold -> REJECTED
    // =====================================================
    @Test
    void shouldRejectLoanWhenCreditScoreLow() {
        logger.info("=== TC-04: shouldRejectLoanWhenCreditScoreLow ===");

        // Arrange
        Borrower borrower = new Borrower(true, 500);
        LoanService loanService = new LoanService();
        BigDecimal amount = BigDecimal.valueOf(1500);

        // Act
        Loan loan = loanService.createLoan(borrower, amount);
        logger.info("TC-04 status loan = {}", loan.getStatus());

        // Assert
        assertEquals(Loan.Status.REJECTED, loan.getStatus());
    }
}
