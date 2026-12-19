package com.photostudio.dao;

import com.photostudio.model.Payment;

import java.util.List;

public interface PaymentDao {
    List<Payment> findByBookingId(long bookingId);
}