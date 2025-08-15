package com.example.scheduler.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Builder
@Table(name = "table_1")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String wage;
    private int hours;
    private String preference;
    private String off;

    public Employee(Long id, String name, String email, String wage, int hours, String preference, String off) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.wage = wage;
        this.hours = hours;
        this.preference = preference;
        this.off = off;
    }
    public Employee(String name, String email, String wage, int hours, String preference, String off) {
        this.name = name;
        this.email = email;
        this.wage = wage;
        this.hours = hours;
        this.preference = preference;
        this.off = off;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getWage() {
        return wage;
    }

    public int getHours() {
        return hours;
    }

    public String getPreference() {
        return preference;
    }

    public String getOff() {
        return off;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void  setName(String name) {
        this.name = name;
    }

    public  void setEmail(String email) {
        this.email = email;
    }

    public void  setWage(String wage) {
        this.wage = wage;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }

    public  void setPreference(String preference) {
        this.preference = preference;
    }

    public  void setOff(String off) {
        this.off = off;
    }
    public String toString() {
        return "Employee: " + this.name;
    }
}
