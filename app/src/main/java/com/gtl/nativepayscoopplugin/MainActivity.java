package com.gtl.nativepayscoopplugin;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.gtl.nativepayscoopplugin.components.PaymentPlugin;
import com.gtl.nativepayscoopplugin.config.PaymentConfig;
import com.gtl.nativepayscoopplugin.interfaces.PaymentCallback;

import org.gtl.nativesdk.android.components.CreatePayScoopOrder;
import org.gtl.nativesdk.data.dto.order.Customer;
import org.gtl.nativesdk.data.dto.order.Metadata;
import org.gtl.nativesdk.data.dto.order.PayScoopOrderRequestDTO;
import org.gtl.nativesdk.data.dto.order.orderResponse.PayScoopOrderResponseDTO;
import org.gtl.nativesdk.data.dto.order.orderResponse.failedOrder.PayScoopErrorResponseDTO;
import org.gtl.nativesdk.data.interfaces.PayScoopOrderCallback;


public class MainActivity extends AppCompatActivity {

    private boolean orderCallbackProcessed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        Button testButton = findViewById(R.id.test_payment_button);
        testButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               createOrder();
            }
        });
    }

    private void createOrder() {

        orderCallbackProcessed = false; // Reset flag

        // Create order

        Customer customer = Customer.builder()
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .build();

        Metadata metaData = Metadata.builder()
                .promoCode("PROMO_123")
                .deliveryNote("Delivery note")
                .build();

        PayScoopOrderRequestDTO scoopOrderDto = PayScoopOrderRequestDTO.builder()
                .amount(100)
                .currency("TZS")
                .receipt("123456789")
                .paymentMethod("mobile")
                .paymentChannel("PUSH_USSD")
                .customer(customer)
                .metadata(metaData)
                .build();

        CreatePayScoopOrder createPayScoopOrder = new CreatePayScoopOrder();
        createPayScoopOrder.setConfig("XiiGaatWMsjDl27Oc1AZpxQ7tPgwW0G2", "vxsNqlLMM68dfkk6vkPp0g5LUQPT0H6X2aRQHrvPB5QSsXb6");
        /*createPayScoopOrder.createOrder(scoopOrderDto, new PayScoopOrderCallback() {


            @Override
            public void onPayScoopOrderSuccessResponse(PayScoopOrderResponseDTO payScoopOrderResponse) {
                System.out.println("Success >>>>>>>>>>>>>>>>>>>>>>>> : " + payScoopOrderResponse);
                // Initiate payment by invoking the payment plugin
                testPayment(payScoopOrderResponse);
            }

            @Override
            public void onPayScoopOrderErrorResponse(PayScoopErrorResponseDTO payScoopErrorResponseDTO) {
                System.out.println("Error >>>>>>>>>>>>>>>>>>>>>>>> : " + payScoopErrorResponseDTO);
              *//*Toast.makeText(MainActivity.this,
                        "Error: " + payScoopErrorResponseDTO.getMessage(),  Toast.LENGTH_LONG).show();*//*
            }
        });*/

        createPayScoopOrder.createOrder(scoopOrderDto, new PayScoopOrderCallback() {
            @Override
            public void onPayScoopOrderSuccessResponse(PayScoopOrderResponseDTO payScoopOrderResponse) {
                if (orderCallbackProcessed) return; // Prevent double processing
                orderCallbackProcessed = true;

                System.out.println("Success >>>>>>>>>>>>>>>>>>>>>>>> : " + payScoopOrderResponse);
                testPayment(payScoopOrderResponse); // This should now work
            }

            @Override
            public void onPayScoopOrderErrorResponse(PayScoopErrorResponseDTO payScoopErrorResponseDTO) {
                if (orderCallbackProcessed) return; // Prevent double processing
                orderCallbackProcessed = true;

                System.out.println("Error >>>>>>>>>>>>>>>>>>>>>>>> : " + payScoopErrorResponseDTO);
                // Handle actual errors here
            }
        });
    }


    private void testPayment(PayScoopOrderResponseDTO payScoopOrderResponse) {
        // Debug logging
        System.out.println("=== Creating PaymentConfig ===");
        System.out.println("Order Number: " + payScoopOrderResponse.getOrderNumber());
        System.out.println("Payment Channel: push_ussd");
        System.out.println("Username: XiiGaatWMsjDl27Oc1AZpxQ7tPgwW0G2");
        System.out.println("Password: present");
        System.out.println("Session ID: " + payScoopOrderResponse.getSessionId());

        final PaymentConfig config = new PaymentConfig(
                payScoopOrderResponse.getOrderNumber(),
                "XiiGaatWMsjDl27Oc1AZpxQ7tPgwW0G2",
                "vxsNqlLMM68dfkk6vkPp0g5LUQPT0H6X2aRQHrvPB5QSsXb6",
                payScoopOrderResponse.getSessionId()
        );
        config.setAmount(payScoopOrderResponse.getAmount().toString());
        config.setCurrency("TZS");

        // Set custom colors
        config.setPrimaryColor("#FF5722");      // Orange
        config.setSuccessColor("#009688");      // Teal
        config.setErrorColor("#F44336");        // Red
        config.setTextColor("#212121");         // Dark gray
        config.setBackgroundColor("#FAFAFA");   // Light background

        System.out.println("Config created - Amount: " + config.getAmount() + ", Currency: " + config.getCurrency());

        // IMPORTANT: Run on UI thread
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                System.out.println("=== Launching PaymentActivity ===");
                PaymentPlugin.showPaymentPage(MainActivity.this, config, new PaymentCallback() {
                    @Override
                    public void onPaymentSuccess(String transactionId, String orderId) {
                        Toast.makeText(MainActivity.this,
                                "Success! TXN: " + transactionId,
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onPaymentFailure(String errorCode, String errorMessage) {
                        Toast.makeText(MainActivity.this,
                                "Failed: " + errorCode + " - " + errorMessage,
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onPaymentCancelled() {
                        Toast.makeText(MainActivity.this,
                                "Payment Cancelled",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        PaymentPlugin.handleActivityResult(requestCode, resultCode, data);
    }
}