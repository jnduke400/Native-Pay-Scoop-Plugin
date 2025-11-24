package com.gtl.nativepayscoopplugin.config;

import android.graphics.Color;

public class PaymentConfig {
    private String orderNumber;
    private String paymentChannel;
    private String amount;
    private String currency;
    private String username;
    private String password;
    private String sessionId;


    // Color configuration with defaults
    private String primaryColor = "#6B4CDB";     // Purple
    private String successColor = "#4CAF50";     // Green
    private String errorColor = "#D32F2F";       // Red
    private String textColor = "#000000";        // Black
    private String secondaryTextColor = "#666666"; // Gray
    private String backgroundColor = "#FFFFFF";  // White

    public PaymentConfig(String orderNumber,
                         String username, String password, String sessionId) {
        this.orderNumber = orderNumber;
        this.username = username;
        this.password = password;
        this.sessionId = sessionId;
    }

    // Color getters and setters
    public String getPrimaryColor() { return primaryColor; }
    public void setPrimaryColor(String primaryColor) {
        if (isValidColor(primaryColor)) this.primaryColor = primaryColor;
    }

    public String getSuccessColor() { return successColor; }
    public void setSuccessColor(String successColor) {
        if (isValidColor(successColor)) this.successColor = successColor;
    }

    public String getErrorColor() { return errorColor; }
    public void setErrorColor(String errorColor) {
        if (isValidColor(errorColor)) this.errorColor = errorColor;
    }

    public String getTextColor() { return textColor; }
    public void setTextColor(String textColor) {
        if (isValidColor(textColor)) this.textColor = textColor;
    }

    public String getSecondaryTextColor() { return secondaryTextColor; }
    public void setSecondaryTextColor(String secondaryTextColor) {
        if (isValidColor(secondaryTextColor)) this.secondaryTextColor = secondaryTextColor;
    }

    public String getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(String backgroundColor) {
        if (isValidColor(backgroundColor)) this.backgroundColor = backgroundColor;
    }

    private boolean isValidColor(String color) {
        if (color == null) return false;
        try {
            Color.parseColor(color);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Parse color to int for Android views
    public int getPrimaryColorInt() { return Color.parseColor(primaryColor); }
    public int getSuccessColorInt() { return Color.parseColor(successColor); }
    public int getErrorColorInt() { return Color.parseColor(errorColor); }
    public int getTextColorInt() { return Color.parseColor(textColor); }
    public int getSecondaryTextColorInt() { return Color.parseColor(secondaryTextColor); }
    public int getBackgroundColorInt() { return Color.parseColor(backgroundColor); }


    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
