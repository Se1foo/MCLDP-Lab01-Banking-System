package com.mclpd.banking.model.adapter;

import com.mclpd.banking.model.CentralBankLedger;

/**
 * Structural Pattern: Adapter.
 *
 * Sits in the Model layer (Integration / Adapter Subsystem).
 * Implements the domain Target interface (InterbankGateway) and wraps the
 * incompatible Adaptee (LegacyIso8583Network).
 *
 * Translates high-level transfer calls (DZD amounts, source/target RIB)
 * into ISO-8583 centime-encoded string packets, and parses raw responses
 * back into structured TransferResult domain objects.
 */
public class InterbankTransferAdapter implements InterbankGateway {

    private final LegacyIso8583Network legacyNetwork;

    public InterbankTransferAdapter() {
        this.legacyNetwork = new LegacyIso8583Network();
    }

    public InterbankTransferAdapter(LegacyIso8583Network legacyNetwork) {
        this.legacyNetwork = legacyNetwork;
    }

    @Override
    public TransferResult sendExternalTransfer(String sourceRib, String targetRib, double amountDzd) {
        return dispatchPacket("0200", "TXN", sourceRib, targetRib, amountDzd);
    }

    @Override
    public TransferResult reverseExternalTransfer(String sourceRib, String targetRib, double amountDzd) {
        return dispatchPacket("0400", "REV", sourceRib, targetRib, amountDzd);
    }

    private TransferResult dispatchPacket(String mti, String type, String sourceRib, String targetRib, double amountDzd) {
        long centimes = Math.round(amountDzd * 100.0);
        String paddedCentimes = String.format("%012d", centimes);
        String rawPacket = String.join("|", "ISO8583", mti, type, sourceRib, targetRib, paddedCentimes);

        String rawResponse = legacyNetwork.transmitRawPacket(rawPacket);

        // Log raw wire exchange to the shared ledger protocol log for back-office auditing
        CentralBankLedger.getInstance().appendProtocolLog(
                "OUT >> " + rawPacket + "  |  IN << " + rawResponse
        );

        String[] respParts = rawResponse.split("\\|");
        if (respParts.length == 3 && "00".equals(respParts[0])) {
            return new TransferResult(
                    true,
                    respParts[2],
                    "Interbank clearing approved (" + respParts[2] + ")",
                    rawPacket,
                    rawResponse
            );
        }

        String reason = respParts.length >= 3 ? respParts[2] : rawResponse;
        return new TransferResult(
                false,
                "N/A",
                "Interbank clearing rejected: " + reason,
                rawPacket,
                rawResponse
        );
    }
}
