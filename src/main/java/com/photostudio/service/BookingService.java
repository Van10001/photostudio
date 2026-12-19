package com.photostudio.service;

import com.photostudio.dto.*;

import java.time.LocalDate;

public interface BookingService {
    QuoteDto quote(BookingRequest request);

    BookingDto create(UserDto actor, BookingRequest request);

    BookingDto get(long id, UserDto actor);

    AvailabilityDto getAvailability(long hallId, LocalDate from, LocalDate to);

    /** Внести предоплату: PENDING_PAYMENT → CONFIRMED. */
    BookingDto pay(long id, UserDto actor);

    BookingDto cancel(long id, UserDto actor);

    BookingDto complete(long id, UserDto actor);

    /** Брони текущего пользователя (чужие в результат не попадают). */
    PageResult<BookingSummaryDto> searchMine(UserDto actor, BookingFilter filter);

    /** Все брони, для персонала. */
    PageResult<BookingSummaryDto> searchAll(BookingFilter filter);

    /** Чек брони в виде таблицы (для вывода в CSV). Доступен владельцу и персоналу. */
    ReportTable receipt(long id, UserDto actor);
}