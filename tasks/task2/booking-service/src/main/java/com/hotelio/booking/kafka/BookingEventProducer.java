package com.hotelio.booking.kafka;

import com.hotelio.booking.entity.Booking;
import com.hotelio.events.BookingCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookingEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(BookingEventProducer.class);

    private static final String TOPIC = "booking-created";

    private final KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate;

    public BookingEventProducer(
            KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(Booking booking) {

        BookingCreatedEvent event = new BookingCreatedEvent(
                booking.getId(),
                booking.getUserId(),
                booking.getHotelId(),
                booking.getPromoCode(),
                booking.getDiscountPercent(),
                booking.getPrice(),
                booking.getCreatedAt()
        );

        kafkaTemplate.send(TOPIC, String.valueOf(booking.getId()), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to publish BookingCreated", exception);
                    } else {
                        log.info("BookingCreated published: bookingId={}, offset={}",
                                booking.getId(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}