package com.example.projectt.controller.web;

import com.example.projectt.model.DeliveryOption;
import com.example.projectt.model.DeliveryRegion;

public class CheckoutForm {
    private DeliveryOption deliveryOption = DeliveryOption.PICKUP;
    private DeliveryRegion region = DeliveryRegion.BISHKEK;
    private String deliveryAddress;
    private String cardNumber;
    private String cardHolder;
    private String expiryDate;

    public DeliveryOption getDeliveryOption() { return deliveryOption; }
    public void setDeliveryOption(DeliveryOption deliveryOption) { this.deliveryOption = deliveryOption; }
    public DeliveryRegion getRegion() { return region; }
    public void setRegion(DeliveryRegion region) { this.region = region; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public String getCardHolder() { return cardHolder; }
    public void setCardHolder(String cardHolder) { this.cardHolder = cardHolder; }
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
}
