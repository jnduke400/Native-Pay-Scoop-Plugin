package com.gtl.nativepayscoopplugin.interfaces;

public interface PaymentCallback {
    void onPaymentSuccess(String transactionId, String orderId);
    void onPaymentFailure(String errorCode, String errorMessage);

    void onPaymentCancelled();
}
