package com.railway.repository;

import com.railway.domain.Train;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrainRepository extends JpaRepository<Train, Integer> {

    @Query("select t from Train t where str(t.trainNumber) like :term or lower(t.trainName) like :term "
            + "or lower(t.source) like :term or lower(t.destination) like :term order by t.trainNumber")
    List<Train> search(@Param("term") String lowerCaseLikeTerm);

    /** SELECT ... FOR UPDATE, so two bookings cannot take the same last seat. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Train t where t.trainNumber = :no")
    Optional<Train> findForUpdate(@Param("no") Integer trainNumber);
}
