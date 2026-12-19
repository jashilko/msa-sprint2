package com.hotelio.booking.service;

import com.hotelio.booking.client.MonolithClient;
import com.hotelio.booking.client.dto.PromoCodeResponse;
import com.hotelio.booking.entity.Booking;
import com.hotelio.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;
import com.hotelio.booking.kafka.BookingEventProducer;

import java.time.Instant;
import java.util.List;

@Service
public class BookingApplicationService {

    private final BookingRepository bookingRepository;
    private final MonolithClient monolithClient;
    private final BookingEventProducer eventProducer;


    public BookingApplicationService(
            BookingRepository bookingRepository,
            MonolithClient monolithClient,
            BookingEventProducer eventProducer) {
        this.bookingRepository = bookingRepository;
        this.monolithClient = monolithClient;
        this.eventProducer = eventProducer;
    }

    public Booking createBooking(
            String userId,
            String hotelId,
            String promoCode) {

        // 1. Проверяем пользователя
        if (!monolithClient.isUserActive(userId)) {
            throw new IllegalArgumentException("User is inactive");
        }

        if (monolithClient.isUserBlacklisted(userId)) {
            throw new IllegalArgumentException("User is blacklisted");
        }

        // 2. Проверяем отель
        if (!monolithClient.isHotelOperational(hotelId)) {
            throw new IllegalArgumentException("Hotel is not operational");
        }

        if (!monolithClient.isHotelTrusted(hotelId)) {
            throw new IllegalArgumentException(
                    "Hotel is not trusted based on reviews");
        }

        if (monolithClient.isHotelFullyBooked(hotelId)) {
            throw new IllegalArgumentException("Hotel is fully booked");
        }

        // 3. Определяем базовую стоимость
        String status = monolithClient.getUserStatus(userId);

        double basePrice =
                "VIP".equalsIgnoreCase(status) ? 80.0 : 100.0;

        // 4. Проверяем промокод
        double discount = 0.0;

        if (promoCode != null && !promoCode.isBlank()) {
            PromoCodeResponse promo =
                    monolithClient.validatePromo(promoCode, userId);

            if (promo != null) {
                discount = promo.discount();
            }
        }

        // 5. Создаём бронирование
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setHotelId(hotelId);
        booking.setPromoCode(promoCode);
        booking.setDiscountPercent(discount);
        booking.setPrice(basePrice - discount);
        booking.setCreatedAt(Instant.now());

        // 6. Сохраняем в собственную БД
        Booking saved = bookingRepository.save(booking);

        eventProducer.publish(saved);

        return saved;
    }

    public List<Booking> listBookings(String userId) {
        if (userId == null || userId.isBlank()) {
            return bookingRepository.findAll();
        }

        return bookingRepository.findByUserId(userId);
    }
}