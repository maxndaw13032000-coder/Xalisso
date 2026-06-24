package com.samatontine.xalisso.features.authentication.controller;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.samatontine.xalisso.features.authentication.service.PhoneAuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for OTP-based phone authentication.
 * Handles OTP send and verify operations for phone-based login.
 */
@RestController
@RequestMapping("/api")
public class OtpAuthenticationController {

    private static final Logger LOG = LoggerFactory.getLogger(OtpAuthenticationController.class);

    private final PhoneAuthenticationService phoneAuthenticationService;

    public OtpAuthenticationController(PhoneAuthenticationService phoneAuthenticationService) {
        this.phoneAuthenticationService = phoneAuthenticationService;
    }

    /**
     * Send OTP to phone number via WhatsApp.
     */
    @PostMapping("/otp/send")
    public ResponseEntity<Void> sendOtp(
        @RequestParam(name = "phoneNumber", required = true) String phoneNumber,
        @RequestParam(name = "indicative", required = true) String indicative
    ) {
        LOG.debug("REST request to send OTP to phone number: {}", phoneNumber);
        phoneAuthenticationService.sendOtp(phoneNumber, indicative);
        return ResponseEntity.ok().build();
    }

    /**
     * Verify OTP and return JWT token if successful.
     */
    @PostMapping("/otp/verify")
    public ResponseEntity<OtpTokenResponse> verifyOtp(
        @RequestParam(name = "phoneNumber", required = true) String phoneNumber,
        @RequestParam(name = "indicative", required = true) String indicative,
        @RequestParam(name = "code", required = true) String code
    ) {
        LOG.debug("REST request to verify OTP for phone number: {}", phoneNumber);
        return phoneAuthenticationService
            .verifyOtp(phoneNumber, indicative, code)
            .map(jwt -> {
                HttpHeaders httpHeaders = new HttpHeaders();
                httpHeaders.setBearerAuth(jwt);
                return new ResponseEntity<>(new OtpTokenResponse(jwt), httpHeaders, HttpStatus.OK);
            })
            .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    /**
     * Response DTO for OTP token.
     */
    static class OtpTokenResponse {

        @JsonProperty("id_token")
        private String idToken;

        OtpTokenResponse(String idToken) {
            this.idToken = idToken;
        }

        public String getIdToken() {
            return idToken;
        }
    }
}
