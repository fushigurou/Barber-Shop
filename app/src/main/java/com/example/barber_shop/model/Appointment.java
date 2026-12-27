package com.example.barber_shop.model;

import java.io.Serializable;

public class Appointment implements Serializable {
    private int id, durationMin;
    private double price;
    private String clientName, clientPhone, service, appointmentDate, appointmentTime, status;


    public Appointment(int id, String clientName, String clientPhone, String service,
                       double price, int durationMin,
                       String appointmentDate, String appointmentTime, String status) {
        this.id = id;
        this.clientName = clientName;
        this.clientPhone = clientPhone;
        this.service = service;
        this.price = price;
        this.durationMin = durationMin;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
    }

    public int getId() { return id; }
    public String getClientName() { return clientName; }
    public String getClientPhone() { return clientPhone; }
    public String getService() { return service; }
    public double getPrice() { return price; }
    public int getDurationMin() { return durationMin; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
    public String getStatus() { return status; }

    public void setId(int id) { this.id = id; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public void setClientPhone(String clientPhone) { this.clientPhone = clientPhone; }
    public void setService(String service) { this.service = service; }
    public void setPrice(double price) { this.price = price; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }
    public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }
    public void setStatus(String status) { this.status = status; }
}
