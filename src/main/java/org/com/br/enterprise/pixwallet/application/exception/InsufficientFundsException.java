package org.com.br.enterprise.pixwallet.application.exception;

public class InsufficientFundsException extends BusinessException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}