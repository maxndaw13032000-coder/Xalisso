package com.samatontine.xalisso.web.rest.errors;

import java.io.Serial;

@SuppressWarnings("java:S110") // Inheritance tree of classes should not be too deep
public class OtpInvalidOrExpiredException extends BadRequestAlertException {

    @Serial
    private static final long serialVersionUID = 1L;

    public OtpInvalidOrExpiredException() {
        super(ErrorConstants.OTP_INVALID_OR_EXPIRED_TYPE, "OTP is invalid or expired!", "otp", "otpinvalidorexpired");
    }
}
