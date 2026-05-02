package com.courier.dto;

public class BookCourierRequest {
    private String receiverName;
    private String destination;
    private int    destinationPincode;
    private double weight;

    public BookCourierRequest() {}

    public String getReceiverName()      { return receiverName; }
    public String getDestination()       { return destination; }
    public int    getDestinationPincode(){ return destinationPincode; }
    public double getWeight()            { return weight; }

    public void setReceiverName(String receiverName)         { this.receiverName = receiverName; }
    public void setDestination(String destination)           { this.destination = destination; }
    public void setDestinationPincode(int destinationPincode){ this.destinationPincode = destinationPincode; }
    public void setWeight(double weight)                     { this.weight = weight; }
}
