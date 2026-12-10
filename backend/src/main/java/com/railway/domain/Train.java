package com.railway.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "trains")
public class Train {

    @Id
    @Column(name = "train_number")
    private Integer trainNumber;

    @Column(name = "train_name", nullable = false, length = 100)
    private String trainName;

    @Column(nullable = false, length = 80)
    private String source;

    @Column(nullable = false, length = 80)
    private String destination;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    @Column(name = "available_seats", nullable = false)
    private int availableSeats;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal fare;

    protected Train() {
    }

    public Train(Integer trainNumber, String trainName, String source, String destination,
                 int totalSeats, BigDecimal fare) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.fare = fare;
    }

    public Integer getTrainNumber() { return trainNumber; }
    public String getTrainName() { return trainName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public int getTotalSeats() { return totalSeats; }
    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
    public BigDecimal getFare() { return fare; }
}
