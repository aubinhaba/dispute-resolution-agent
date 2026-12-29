package com.bino.dra.adapter.in.rest;

import com.bino.dra.domain.model.Dispute;
import com.bino.dra.domain.model.Money;
import com.bino.dra.domain.model.Network;

import java.time.Instant;
import java.util.regex.Pattern;

public record SubmitDisputeRequest(
        String disputeId,
        String transactionId,
        String merchantId,
        String network,
        String reasonCode,
        Long disputedAmountMinorUnits,
        String currency,
        Instant raisedAt,
        Instant representmentDueBy,
        String issuerClaim
) {
    // Both values are copied into prompts: a strict shape leaves no room for a card number or a directive
    private static final Pattern REASON_CODE = Pattern.compile("[0-9A-Za-z]{1,4}(\\.[0-9A-Za-z]{1,2})?");
    private static final Pattern CURRENCY = Pattern.compile("[A-Z]{3}");

    public Dispute toDomain() {
        return new Dispute(
                required(disputeId, "disputeId"),
                required(transactionId, "transactionId"),
                merchantId,
                parsedNetwork(),
                matching(REASON_CODE, reasonCode, "reasonCode", "a network code such as 10.4 or 4837"),
                amount(),
                raisedAt,
                representmentDueBy,
                issuerClaim);
    }

    private Network parsedNetwork() {
        String value = required(network, "network");
        try {
            return Network.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException unknown) {
            // The message never echoes the received value: returning it would hand back the very
            // data we just refused
            throw new InvalidDisputeRequestException("network must be VISA or MASTERCARD");
        }
    }

    private Money amount() {
        if (disputedAmountMinorUnits == null) {
            throw new InvalidDisputeRequestException("disputedAmountMinorUnits required");
        }
        return new Money(disputedAmountMinorUnits, matching(CURRENCY, currency, "currency", "a three-letter ISO-4217 code"));
    }

    private static String matching(Pattern shape, String value, String field, String expected) {
        String stripped = required(value, field).strip();
        if (!shape.matcher(stripped).matches()) {
            throw new InvalidDisputeRequestException(field + " must be " + expected);
        }
        return stripped;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidDisputeRequestException(field + " required");
        }
        return value;
    }
}
