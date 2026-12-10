package com.railway.repository;

import com.railway.domain.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUsernameOrderByBookedAtDesc(String username);

    List<Booking> findAllByOrderByBookedAtDesc();

    boolean existsByTrainTrainNumber(Integer trainNumber);

    long countByStatus(String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.pnr = :pnr")
    Optional<Booking> findForUpdate(@Param("pnr") Long pnr);
}
