package com.photostudio.service;

import com.photostudio.dto.AvailabilityDto;
import com.photostudio.dto.BookingDto;
import com.photostudio.dto.BookingRequest;
import com.photostudio.dto.QuoteDto;
import com.photostudio.dto.UserDto;

import java.time.LocalDate;

public interface BookingService {
    QuoteDto quote(BookingRequest request);

    BookingDto create(UserDto actor, BookingRequest request);

    BookingDto get(long id, UserDto actor);

    AvailabilityDto getAvailability(long hallId, LocalDate from, LocalDate to);
}