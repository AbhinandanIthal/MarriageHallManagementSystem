package com.marriagehall.marriage_hall.dto;

import java.math.BigDecimal;

/** One entry of the hall dropdown: name, capacity and the rent that is shown automatically. */
public class HallDTO {

    private Integer hallId;
    private String hallName;
    private Integer capacity;
    private BigDecimal rentAmount;

    public HallDTO() {
    }

    public HallDTO(Integer hallId, String hallName, Integer capacity, BigDecimal rentAmount) {
        this.hallId = hallId;
        this.hallName = hallName;
        this.capacity = capacity;
        this.rentAmount = rentAmount;
    }

    public Integer getHallId() { return hallId; }
    public void setHallId(Integer hallId) { this.hallId = hallId; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public BigDecimal getRentAmount() { return rentAmount; }
    public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }
}
