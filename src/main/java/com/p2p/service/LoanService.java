package com.p2p.service;

import com.p2p.domain.*;
import java.math.BigDecimal;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoanService {

    private static final Logger logger = LogManager.getLogger(LoanService.class);
    private static final int CREDIT_SCORE_THRESHOLD = 600;

    public Loan createLoan(Borrower borrower, BigDecimal amount) {
        logger.info("Mulai proses createLoan dengan amount={}", amount);

        validateBorrower(borrower);
        validateAmount(amount);

        Loan loan = new Loan();

        if (borrower.getCreditScore() >= CREDIT_SCORE_THRESHOLD) {
            loan.approve();
            logger.info("Loan APPROVED, creditScore={}", borrower.getCreditScore());
        } else {
            loan.reject();
            logger.warn("Loan REJECTED, creditScore={} di bawah threshold {}",
                    borrower.getCreditScore(), CREDIT_SCORE_THRESHOLD);
        }

        return loan;
    }

    private void validateBorrower(Borrower borrower) {
        if (!borrower.canApplyLoan()) {
            logger.error("Borrower belum terverifikasi (KYC=false)");
            throw new IllegalArgumentException("Borrower not verified");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("Amount tidak valid: {}", amount);
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }
}
