
package com.moviebooking.domain.model;

import com.moviebooking.domain.enums.ScreenType;
import com.moviebooking.domain.enums.SeatType;
import com.moviebooking.domain.enums.ShowSeatStatus;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ShowSeatTest {

    @Test
    void shouldLockAvailableSeatSuccessfully() {

        // 1. Create Movie
        Movie batman = new Movie("Batman", 120, "English", "Action");

        // 2. Create Theatre
        Theatre theatre = new Theatre(
                "Venky-Theatre",
                "Hyderabad",
                "LB Nagar"
        );

        // 3. Create Screen
        Screen screen = new Screen(
                "S1",
                ScreenType.TWO_D,
                theatre
        );

        // 4. Create Seat A1
        Seat seat = new Seat(
                "1",
                "A",
                SeatType.REGULAR,
                screen
        );

        // 5. Create Show starting at 10:00 AM
        LocalDateTime showTime = LocalDateTime.of(2026, 12, 12, 10, 0);

        Show show = new Show(
                batman,
                screen,
                showTime
        );

        // 6. Create ShowSeat
        ShowSeat showSeat = new ShowSeat(show, seat, new BigDecimal(150));

        // 7. Generate user UUID
        UUID userId = UUID.randomUUID();

        // 8. Call lock() with 10-minute duration
        LocalDateTime now = showTime.minusHours(1);
//        LocalDateTime now = LocalDateTime.of(2026, 12, 12, 9, 0);

        boolean result = showSeat.lock(userId, now, 10);

        // 9. Assertions
        assertTrue(result);
        assertEquals( now.plusMinutes(10), showSeat.getLockExpiryTime() );
        assertEquals(ShowSeatStatus.LOCKED, showSeat.getStatus());
        assertEquals(userId, showSeat.getLockedBy());
    }

    @Test
    void shouldRejectLockWhenAnotherUserAlreadyOwnsLock() {

        // Create Movie, Theatre, Screen, Seat, Show and ShowSeat
        // Reuse your first test's object creation approach.
        // 1. Create Movie
        Movie batman = new Movie("Batman", 120, "English", "Action");

        // 2. Create Theatre
        Theatre theatre = new Theatre(   "Venky-Theatre", "Hyderabad", "LB Nagar"  );

        // 3. Create Screen
        Screen screen = new Screen(  "S1",  ScreenType.TWO_D, theatre  );

        // 4. Create Seat A1
        Seat seat = new Seat( "1",   "A",  SeatType.REGULAR, screen  );

        // 5. Create Show starting at 10:00 AM
        LocalDateTime showTime = LocalDateTime.of(2026, 12, 12, 10, 0);

        Show show = new Show(  batman, screen,  showTime );

        // 6. Create ShowSeat
        ShowSeat showSeat = new ShowSeat(show, seat, new BigDecimal(150));

        UUID user1 = UUID.randomUUID();
        UUID user2 = UUID.randomUUID();

        LocalDateTime firstAttempt = LocalDateTime.of(2026, 12, 12, 9, 0);

        LocalDateTime secondAttempt = LocalDateTime.of(2026, 12, 12, 9, 5);

        // First user locks the seat for 10 minutes.
        boolean firstResult = showSeat.lock( user1, firstAttempt, 10  );

        // Second user attempts to lock the same seat.
        boolean secondResult = showSeat.lock( user2, secondAttempt, 10 );

        // Add your assertions here.
        assertTrue(firstResult);
        assertFalse(secondResult);

        assertEquals(ShowSeatStatus.LOCKED, showSeat.getStatus());
        assertEquals(user1, showSeat.getLockedBy());
    }

    @Test
    void shouldAllowAnotherUserToLockSeatAfterPreviousLockExpires(){

    }
}
