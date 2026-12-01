package com.Sporthub.Sporthub_Backend.Paiement.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.MediaType;

import org.springframework.stereotype.Service;

import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.Sporthub.Sporthub_Backend.Paiement.Dto.PayDunyaInvoiceRequest;

@Service

public class PayDunyaService {

    private static final Logger log = LoggerFactory.getLogger(PayDunyaService.class);

    @Value("${payment.simulation.enabled:true}")
    private boolean simulationEnabled;

    @Value("${payment.simulation.frontend-url:http://localhost:3000/payment-simulation}")
    private String simulationFrontendUrl;

    @Value("${paydunya.master.key:}")

    private String masterKey;

    @Value("${paydunya.private.key:}")

    private String privateKey;

    @Value("${paydunya.public.key:}")

    private String publicKey;

    @Value("${paydunya.token:}")

    private String token;

    @Value("${paydunya.base.url:}")
    private String baseUrl;

    @Value("${paydunya.callback.url:http://localhost:8080/api/paiements/success}")
    private String callbackUrl;

    @Value("${paydunya.return.url:http://localhost:3000/payment-success}")
    private String returnUrl;

    @Value("${paydunya.cancel.url:http://localhost:3000/payment-cancel}")
    private String cancelUrl;

    private final WebClient webClient =
            WebClient.builder().build();

    private final ObjectMapper objectMapper =
            new ObjectMapper();

   public String createInvoice(

        String description,

        Double montant,

        String transactionId
) {

        if (simulationEnabled || !hasPayDunyaConfig()) {

            return buildSimulationUrl(
                    description,
                    montant,
                    transactionId
            );
        }

        try {

            // ───────────────── REQUEST ─────────────────

            PayDunyaInvoiceRequest request =

                    PayDunyaInvoiceRequest.builder()

                            .invoice(

                                    PayDunyaInvoiceRequest.Invoice
                                            .builder()
                                            .total_amount(
                                                    montant
                                            )

                                            .description(
                                                    description
                                            )
                                            .build()
                                    )

                            .store(

                                    PayDunyaInvoiceRequest.Store
                                            .builder()

                                            .name(
                                                    "SportHub Sénégal"
                                            )

                                            .build()
                            )

                            .actions(

                                    PayDunyaInvoiceRequest.Actions
                                            .builder()

                                            .callback_url(callbackUrl)

                                            .return_url(returnUrl)

                                            .cancel_url(cancelUrl)

                                            .build()
                            )

                            .build();

            // ───────────────── API CALL ─────────────────

            String response =

                    webClient.post()

                            .uri(
                                    baseUrl + "/checkout-invoice/create"
                            )

                            .header(
                                    "PAYDUNYA-MASTER-KEY",
                                    masterKey
                            )

                            .header(
                                    "PAYDUNYA-PRIVATE-KEY",
                                    privateKey
                            )

                            .header(
                                    "PAYDUNYA-PUBLIC-KEY",
                                    publicKey
                            )

                            .header(
                                    "PAYDUNYA-TOKEN",
                                    token
                            )

                            .contentType(
                                    MediaType.APPLICATION_JSON
                            )

                            .bodyValue(request)

                            .retrieve()

                            .bodyToMono(
                                    String.class
                            )

                            .block();

            log.debug("Réponse PayDunya : {}", response);

            // ───────────────── JSON PARSING ─────────────────

            JsonNode jsonNode =
                    objectMapper.readTree(response);

            String responseCode =

                    jsonNode
                            .path("response_code")
                            .asText();

            if (
                    !responseCode.equals("00")
            ) {

                String message =

                        jsonNode
                                .path("response_text")
                                .asText();

                throw new RuntimeException(

                        "Erreur PayDunya : "
                                + message
                );
            }

            String invoiceToken =

                    jsonNode

                            .path("token")

                            .path("token")

                            .asText();

            if (
                    invoiceToken == null
                            ||
                            invoiceToken.isEmpty()
            ) {

                throw new RuntimeException(
                        "Token PayDunya introuvable"
                );
            }

            // ───────────────── PAYMENT URL ─────────────────

            return

                    "https://app.paydunya.com/checkout/invoice/"
                            + invoiceToken;

        } catch (Exception e) {

            return buildSimulationUrl(
                    description,
                    montant,
                    transactionId
            );
        }
    }

    private boolean hasPayDunyaConfig() {

        return baseUrl != null
                && !baseUrl.isBlank()
                && masterKey != null
                && !masterKey.isBlank()
                && privateKey != null
                && !privateKey.isBlank()
                && publicKey != null
                && !publicKey.isBlank()
                && token != null
                && !token.isBlank();
    }

    private String buildSimulationUrl(
            String description,
            Double montant,
            String transactionId
    ) {

        String encodedDescription =
                URLEncoder.encode(
                        description,
                        StandardCharsets.UTF_8
                );

        return simulationFrontendUrl
                + "?transactionId="
                + transactionId
                + "&amount="
                + montant
                + "&description="
                + encodedDescription
                + "&provider=SIMULATION";
    }
}
