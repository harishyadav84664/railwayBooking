package com.railway.service;

import com.railway.domain.Train;
import com.railway.repository.BookingRepository;
import com.railway.repository.TrainRepository;
import com.railway.web.ApiException;
import com.railway.web.dto.Dtos.TrainRequest;
import com.railway.web.dto.Dtos.TrainResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrainService {

    private final TrainRepository trains;
    private final BookingRepository bookings;

    public TrainService(TrainRepository trains, BookingRepository bookings) {
        this.trains = trains;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<TrainResponse> search(String text) {
        String term = "%" + (text == null ? "" : text.trim().toLowerCase()) + "%";
        return trains.search(term).stream().map(TrainResponse::of).toList();
    }

    @Transactional
    public TrainResponse add(TrainRequest r) {
        if (trains.existsById(r.trainNumber())) {
            throw ApiException.conflict("Train number already exists.");
        }
        Train t = new Train(r.trainNumber(), r.trainName().trim(), r.source().trim(),
                r.destination().trim(), r.totalSeats(), r.fare());
        return TrainResponse.of(trains.save(t));
    }

    @Transactional
    public void delete(int trainNumber) {
        if (!trains.existsById(trainNumber)) {
            throw ApiException.notFound("Train not found.");
        }
        if (bookings.existsByTrainTrainNumber(trainNumber)) {
            throw ApiException.conflict("Cannot delete a train with booking history.");
        }
        trains.deleteById(trainNumber);
    }
}
