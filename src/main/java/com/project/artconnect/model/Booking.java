package com.project.artconnect.model;

import java.time.LocalDateTime;

public class Booking {
    private Workshop workshop;
    private com.project.artconnect.model.AppUser member;
    private LocalDateTime bookingDate;
    private String paymentStatus; // PENDING, PAID, CANCELLED

    public Booking() {
    }

    public Booking(Workshop workshop, com.project.artconnect.model.AppUser member) {
        this.workshop = workshop;
        this.member = member;
        this.bookingDate = LocalDateTime.now();
        this.paymentStatus = "PENDING";
    }

    public Workshop getWorkshop() {
        return workshop;
    }

    public void setWorkshop(Workshop workshop) {
        this.workshop = workshop;
    }

    public com.project.artconnect.model.AppUser getMember() {
        return member;
    }

    public void setMember(com.project.artconnect.model.AppUser member) {
        this.member = member;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
