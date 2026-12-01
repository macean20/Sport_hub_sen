package com.Sporthub.Sporthub_Backend.Paiement.Dto;

public record PayDunyaResponse(

        String response_code,

        String response_text,

        Token token

) {

    public record Token(

            String token

    ) {
    }
}