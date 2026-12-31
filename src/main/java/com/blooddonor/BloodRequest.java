package com.blooddonor;

/**
 * JavaBean model representing a row from the `blood_requests` table.
 */
public class BloodRequest {

    private final int id;
    private final String patientName;
    private final String bloodGroup;
    private final String hospital;
    private final String city;
    private final String contactPhone;
    private final String status;
    private final Integer donorId; // Nullable foreign key referencing donors(id)

    public BloodRequest(int id, String patientName, String bloodGroup, String hospital,
                        String city, String contactPhone, String status, Integer donorId) {
        this.id = id;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.hospital = hospital;
        this.city = city;
        this.contactPhone = contactPhone;
        this.status = status;
        this.donorId = donorId;
    }

    public int getId() {
        return id;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getHospital() {
        return hospital;
    }

    public String getCity() {
        return city;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public String getStatus() {
        return status;
    }

    public Integer getDonorId() {
        return donorId;
    }
}
