package com.mclpd.banking.model.adapter;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Structural Pattern: Adaptee.
 *
 * Simulates an external legacy interbank clearing protocol (ISO-8583 / SATIM style).
 * Its low-level interface requires pipe-delimited raw packet strings with amounts
 * encoded as 12-digit zero-padded centimes, which is completely incompatible with
 * our modern object-oriented banking domain.
 */
public class LegacyIso8583Network {

    private final AtomicInteger sequenceGenerator = new AtomicInteger(1000);

    /**
     * Transmits a raw fixed-format ISO-8583 packet over the clearing line.
     * Expected format: ISO8583|<MTI:0200/0400>|<TYPE:TXN/REV>|<SRC_RIB>|<DST_RIB>|<CENTIMES_12DIGITS>
     *
     * @param rawIsoPacket Formatted protocol packet string.
     * @return Raw response string in format: <CODE>|<STATUS>|<DETAIL>
     */
    public String transmitRawPacket(String rawIsoPacket) {
        if (rawIsoPacket == null || rawIsoPacket.trim().isEmpty()) {
            return "99|ERROR|EMPTY_PACKET";
        }

        String[] fields = rawIsoPacket.split("\\|");
        if (fields.length != 6 || !"ISO8583".equals(fields[0])) {
            return "30|FORMAT_ERROR|INVALID_HEADER_OR_FIELD_COUNT";
        }

        String mti = fields[1];
        String type = fields[2];
        String srcRib = fields[3];
        String dstRib = fields[4];
        String centimesStr = fields[5];

        if (!("0200".equals(mti) && "TXN".equals(type)) && !("0400".equals(mti) && "REV".equals(type))) {
            return "12|INVALID_TRANSACTION|UNSUPPORTED_MTI";
        }

        if (dstRib == null || dstRib.trim().length() < 6 || dstRib.toUpperCase().startsWith("ERR")) {
            return "14|INVALID_ACCOUNT|TARGET_RIB_UNREACHABLE";
        }

        if (srcRib.equals(dstRib)) {
            return "57|REJECTED|SAME_RIB_TRANSFER";
        }

        try {
            long centimes = Long.parseLong(centimesStr);
            if (centimes <= 0) {
                return "13|INVALID_AMOUNT|NON_POSITIVE_CENTIMES";
            }
        } catch (NumberFormatException e) {
            return "30|FORMAT_ERROR|INVALID_CENTIMES";
        }

        String ref = "ISO-" + sequenceGenerator.incrementAndGet();
        return "00|APPROVED|" + ref;
    }
}
