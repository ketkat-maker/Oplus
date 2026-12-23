package com.donation.Oplus.Exception;

public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String userIsNotAuthenticated) {
        super(userIsNotAuthenticated);
    }
}
