package com.mclpd.banking.model.adapter;

/**
 * Domain value object encapsulating the outcome of an external interbank operation.
 */
public class TransferResult {
    private final boolean success;
    private final String referenceCode;
    private final String message;
    private final String rawPacketSent;
    private final String rawResponseReceived;

    public TransferResult(boolean success, String referenceCode, String message,
                          String rawPacketSent, String rawResponseReceived) {
        this.success = success;
        this.referenceCode = referenceCode;
        this.message = message;
        this.rawPacketSent = rawPacketSent;
        this.rawResponseReceived = rawResponseReceived;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public String getMessage() {
        return message;
    }

    public String getRawPacketSent() {
        return rawPacketSent;
    }

    public String getRawResponseReceived() {
        return rawResponseReceived;
    }
}
