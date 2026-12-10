package com.railway.web;

import com.railway.domain.User;
import com.railway.service.BookingService;
import com.railway.web.dto.Dtos.BookingRequest;
import com.railway.web.dto.Dtos.BookingResponse;
import com.railway.web.dto.Dtos.ReportResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookings;

    public BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@RequestAttribute(AuthInterceptor.USER_ATTR) User user,
                                @Valid @RequestBody BookingRequest r) {
        return bookings.book(user, r);
    }

    /** Own bookings; an admin sees all bookings. */
    @GetMapping("/bookings")
    public List<BookingResponse> list(@RequestAttribute(AuthInterceptor.USER_ATTR) User user) {
        return bookings.list(user);
    }

    @PostMapping("/bookings/{pnr}/cancel")
    public BookingResponse cancel(@RequestAttribute(AuthInterceptor.USER_ATTR) User user,
                                  @PathVariable long pnr) {
        return bookings.cancel(user, pnr);
    }

    @GetMapping("/admin/report")
    public ReportResponse report(@RequestAttribute(AuthInterceptor.USER_ATTR) User user) {
        TrainController.requireAdmin(user);
        return bookings.report();
    }
}
