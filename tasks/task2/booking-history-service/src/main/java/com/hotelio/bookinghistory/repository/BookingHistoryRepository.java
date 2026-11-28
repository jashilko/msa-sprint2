package com.hotelio.bookinghistory.repository;

import com.hotelio.bookinghistory.entity.BookingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingHistoryRepository
        extends JpaRepository<BookingHistory, Long> {

    boolean existsByBookingId(Long bookingId);
}