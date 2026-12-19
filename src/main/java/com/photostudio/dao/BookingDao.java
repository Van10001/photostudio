package com.photostudio.dao;

import com.photostudio.dto.BookingFilter;
import com.photostudio.model.Booking;
import com.photostudio.model.BookingItem;
import com.photostudio.model.BookingItemDetail;
import com.photostudio.model.BookingRow;
import com.photostudio.model.BookingStatus;
import com.photostudio.model.TimeSlot;

import java.math.BigDecimal;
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

    List<BookingRow> search(BookingFilter filter);

    long count(BookingFilter filter);

    /** Меняет статус, только если сейчас он равен expected; false, если бронь уже изменилась. */
    boolean updateStatus(long id, BookingStatus expected, BookingStatus next);

    /**
     * В одной транзакции переводит бронь из PENDING_PAYMENT в CONFIRMED и записывает платёж.
     * Возвращает false (и ничего не записывает), если бронь уже не в статусе PENDING_PAYMENT.
     */
    boolean confirmWithPayment(long bookingId, BigDecimal amount);

    Optional<BookingRow> findRowById(long id);
}