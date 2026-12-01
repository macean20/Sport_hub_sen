package com.Sporthub.Sporthub_Backend.Paiement.Dto;

import lombok.Builder;

@Builder

public record PayDunyaInvoiceRequest(

        Invoice invoice,

        Store store,

        Actions actions

) {

    @Builder

    public record Invoice(

            Double total_amount,

            String description

    ) {
    }

    @Builder

    public record Store(

            String name

    ) {
    }

    @Builder

    public record Actions(

            String callback_url,

            String return_url,

            String cancel_url

    ) {
    }
}