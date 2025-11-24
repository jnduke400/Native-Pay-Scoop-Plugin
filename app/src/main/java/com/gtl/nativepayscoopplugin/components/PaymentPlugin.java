package com.gtl.nativepayscoopplugin.components;

import android.app.Activity;
import android.content.Intent;

import com.gtl.nativepayscoopplugin.PaymentActivity;
import com.gtl.nativepayscoopplugin.config.PaymentConfig;
import com.gtl.nativepayscoopplugin.interfaces.PaymentCallback;

public class PaymentPlugin {
    private static final int PAYMENT_REQUEST_CODE = 1001;
    private static PaymentCallback callback;

    public static void showPaymentPage(Activity activity, PaymentConfig config, PaymentCallback paymentCallback) {
        callback = paymentCallback;

        Intent intent = new Intent(activity, PaymentActivity.class);

        // Basic payment data
        intent.putExtra("orderNumber", config.getOrderNumber());
        //intent.putExtra("paymentChannel", config.getPaymentChannel());
        intent.putExtra("username", config.getUsername());
        intent.putExtra("password", config.getPassword());
        intent.putExtra("sessionId", config.getSessionId());
        intent.putExtra("amount", config.getAmount());
        intent.putExtra("currency", config.getCurrency());

        // Color configurations
        intent.putExtra("primaryColor", config.getPrimaryColor());
        intent.putExtra("successColor", config.getSuccessColor());
        intent.putExtra("errorColor", config.getErrorColor());
        intent.putExtra("textColor", config.getTextColor());
        intent.putExtra("secondaryTextColor", config.getSecondaryTextColor());
        intent.putExtra("backgroundColor", config.getBackgroundColor());

        System.out.println("Received data - Order >>>> : " + config.getOrderNumber() +
                ", Username: " + (config.getUsername() != null ? "present" : "null") +
                ", Password: " + (config.getPassword() != null ? "present" : "null") +
                ", Session: " + (config.getSessionId() != null ? "present" : "null") +
                ", Amount: " + config.getAmount() +
                ", Currency: " + config.getCurrency() +
                ", Primary Color: " + config.getPrimaryColor() + // Log colors too
                ", Background Color: " + config.getBackgroundColor());

        activity.startActivityForResult(intent, PAYMENT_REQUEST_CODE);
    }

    /*public static void handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == PAYMENT_REQUEST_CODE && callback != null) {
            if (resultCode == Activity.RESULT_OK) {
                String transactionId = data.getStringExtra("transactionId");
                String orderId = data.getStringExtra("orderId");
                callback.onPaymentSuccess(transactionId, orderId);
            } else if (resultCode == Activity.RESULT_CANCELED) {
                boolean isCancelled = data.getBooleanExtra("cancelled", true);
                if (isCancelled) {
                    callback.onPaymentCancelled();
                } else {
                    String errorCode = data.getStringExtra("errorCode");
                    String errorMessage = data.getStringExtra("errorMessage");
                    callback.onPaymentFailure(errorCode, errorMessage);
                }
            }
            callback = null;
        }
    }*/


    public static void handleActivityResult(int requestCode, int resultCode, Intent data) {
        System.out.println("=== handleActivityResult ===");
        System.out.println("RequestCode: " + requestCode + ", ResultCode: " + resultCode);
        System.out.println("Data is null: " + (data == null));

        if (requestCode == PAYMENT_REQUEST_CODE && callback != null) {
            if (resultCode == Activity.RESULT_OK) {
                if (data != null) {
                    String transactionId = data.getStringExtra("transactionId");
                    String orderId = data.getStringExtra("orderId");
                    System.out.println("Payment Success - TXN: " + transactionId + ", Order: " + orderId);
                    callback.onPaymentSuccess(transactionId, orderId);
                } else {
                    System.out.println("Payment OK but no data");
                    callback.onPaymentFailure("NO_DATA", "Payment completed but no data received");
                }
            } else if (resultCode == Activity.RESULT_CANCELED) {
                boolean isCancelled = true;
                String errorCode = "UNKNOWN";
                String errorMessage = "Payment failed";

                if (data != null) {
                    isCancelled = data.getBooleanExtra("cancelled", true);
                    errorCode = data.getStringExtra("errorCode");
                    errorMessage = data.getStringExtra("errorMessage");
                    System.out.println("Cancelled: " + isCancelled + ", Error: " + errorCode + " - " + errorMessage);
                } else {
                    System.out.println("Activity returned CANCELED with null data - likely crashed or finished early");
                }

                if (isCancelled) {
                    callback.onPaymentCancelled();
                } else {
                    callback.onPaymentFailure(errorCode, errorMessage);
                }
            }
            callback = null;
        }
    }

    public static int getRequestCode() {
        return PAYMENT_REQUEST_CODE;
    }
}