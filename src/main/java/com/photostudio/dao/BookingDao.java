package com.photostudio.dao;

import com.photostudio.model.Booking;
import com.photostudio.model.BookingItem;
import com.photostudio.model.BookingItemDetail;
import com.photostudio.model.TimeSlot;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingDao {
    /** Создаёт бронь и её строки оборудования в одной транзакции. */
    Booking create(Booking booking, List<BookingItem> items);

    Optional<Booking> findById(long id);

    List<BookingItemDetail> findItems(long bookingId);

    boolean existsOverlap(long hallId, LocalDateTime start, LocalDateTime end);

    List<TimeSlot> findBusySlots(long hallId, LocalDateTime from, LocalDateTime to);
}