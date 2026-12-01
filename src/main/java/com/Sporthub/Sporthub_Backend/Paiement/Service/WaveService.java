package com.Sporthub.Sporthub_Backend.Paiement.Service;

import java.util.UUID;

import org.springframework.stereotype.Service;

@Service

public class WaveService {

    public String genererTransactionId() {

        return UUID.randomUUID().toString();
    }

    public String genererPaymentUrl(
            String transactionId
    ) {

        return

                "https://pay.wave.com/mock/"
                        + transactionId;
    }
}