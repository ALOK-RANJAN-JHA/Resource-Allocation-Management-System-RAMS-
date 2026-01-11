package com.rams.booking.util;

import java.time.LocalTime;

public final class BookingTimePolicy {

    public static final LocalTime START_TIME = LocalTime.of(9, 0);   // 09:00
    public static final LocalTime END_TIME   = LocalTime.of(21, 0);  // 21:00

    private BookingTimePolicy() {}
}
