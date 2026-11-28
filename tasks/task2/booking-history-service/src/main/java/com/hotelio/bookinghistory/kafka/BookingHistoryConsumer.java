package com.hotelio.bookinghistory.kafka;

import com.hotelio.events.BookingCreatedEvent;
import com.hotelio.bookinghistory.entity.BookingHistory;
import com.hotelio.bookinghistory.repository.BookingHistoryRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingHistoryConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(BookingHistoryConsumer.class);

    private final BookingHistoryRepository repository;

    public BookingHistoryConsumer(BookingHistoryRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "booking-created")
    public void consume(BookingCreatedEvent event) {

        if (repository.existsByBookingId(event.bookingId())) {
            log.info("Booking {} already exists in history",
                    event.bookingId());
            return;
        }

        BookingHistory history = new BookingHistory();

        history.setBookingId(event.bookingId());
        history.setUserId(event.userId());
        history.setHotelId(event.hotelId());
        history.setPromoCode(event.promoCode());
        history.setDiscountPercent(event.discountPercent());
        history.setPrice(event.price());
        history.setBookingCreatedAt(event.createdAt());

        repository.save(history);

        log.info("Booking history saved: bookingId={}",
                event.bookingId());
    }
}