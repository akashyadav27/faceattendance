package com.attendance.model;

import jakarta.persistence.*;

@Entity
@Table(name = "face_encodings", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "employee_id" })
})
public class FaceEncoding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] faceImage;

    // Getters & Setters

    public Long getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public byte[] getFaceImage() {
        return faceImage;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public void setFaceImage(byte[] faceImage) {
        this.faceImage = faceImage;
    }
}