package com.chandra.helpdesk;

import jakarta.persistence.*;

@Entity
public class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String studentName;
    @Column(length = 1000)
    public String question;
    @Column(length = 5000)
    public String answer;
    @Column(length = 2000)
    public String reply;
    public String status = "Open";
}