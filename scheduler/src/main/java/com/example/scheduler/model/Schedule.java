package com.example.scheduler.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.HashMap;
import java.util.List;



@Data
@NoArgsConstructor
@Table(name = "table_2")
public class Schedule {

    @Id
    private Long id;
    private Date startDate;

}
