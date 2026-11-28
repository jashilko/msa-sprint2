package com.hotelio.booking.client;

import com.hotelio.booking.client.dto.PromoCodeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class MonolithClient {

    private final RestClient restClient;

    public MonolithClient(
            @Value("${monolith.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public boolean isUserActive(String userId) {
        return Boolean.TRUE.equals(restClient.get()
                .uri("/api/users/{id}/active", userId)
                .retrieve()
                .body(Boolean.class));
    }

    public boolean isUserBlacklisted(String userId) {
        return Boolean.TRUE.equals(restClient.get()
                .uri("/api/users/{id}/blacklisted", userId)
                .retrieve()
                .body(Boolean.class));
    }

    public String getUserStatus(String userId) {
        return restClient.get()
                .uri("/api/users/{id}/status", userId)
                .retrieve()
                .body(String.class);
    }

    public boolean isHotelOperational(String hotelId) {
        return Boolean.TRUE.equals(restClient.get()
                .uri("/api/hotels/{id}/operational", hotelId)
                .retrieve()
                .body(Boolean.class));
    }

    public boolean isHotelFullyBooked(String hotelId) {
        return Boolean.TRUE.equals(restClient.get()
                .uri("/api/hotels/{id}/fully-booked", hotelId)
                .retrieve()
                .body(Boolean.class));
    }

    public boolean isHotelTrusted(String hotelId) {
        return Boolean.TRUE.equals(restClient.get()
                .uri("/api/reviews/hotel/{id}/trusted", hotelId)
                .retrieve()
                .body(Boolean.class));
    }

    public PromoCodeResponse validatePromo(String code, String userId) {
        try {
            return restClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/promos/validate")
                            .queryParam("code", code)
                            .queryParam("userId", userId)
                            .build())
                    .retrieve()
                    .body(PromoCodeResponse.class);

        } catch (HttpClientErrorException.BadRequest e) {
            // Монолит возвращает 400, если промокод не подходит.
            return null;
        }
    }
}