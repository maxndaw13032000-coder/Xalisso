package com.samatontine.xalisso.web.rest.errors;

public class PhoneNumberNotFoundException extends BadRequestAlertException {

    private static final long serialVersionUID = 1L;

    public PhoneNumberNotFoundException() {
        super(ErrorConstants.PHONE_NUMBER_NOT_FOUND_TYPE, "Phone number not found", "userManagement", "phonenumbernotfound");
    }
}
