# PayScoop Payment Plugin - Integration Guide

## Overview

The PayScoop Payment Plugin is a customizable Android payment solution that provides a seamless payment experience for mobile money transactions. This plugin handles payment initiation, status polling, and user interface with minimal integration effort.

---

## Features

- ✅ Mobile Money payments (Vodacom, Airtel, Tigo, Halopesa)
- ✅ Customizable UI colors and themes
- ✅ Real-time payment status polling
- ✅ Secure payment processing
- ✅ Responsive design with bottom sheet/dialog appearance
- ✅ Phone number validation and network detection
- ✅ Email validation
- ✅ Payment cancellation support

---

## Prerequisites

- Android API Level 21+
- Internet permission
- PayScoop merchant credentials (username and password)

## Installation

### 1. Add Dependencies

Ensure you have the PayScoop SDK dependencies in your `build.gradle`:

```gradle
dependencies {
    implementation 'com.gtl.nativesdk:payments:1.0.0'
    // Other dependencies...
}
```

### 2. Add Permissions

In your `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### 3. Register Activities

Add the PaymentActivity to your `AndroidManifest.xml`:

```xml
<activity
    android:name="com.gtl.nativepayscoopplugin.PaymentActivity"
    android:theme="@style/Theme.PaymentDialog"
    android:launchMode="singleTop"
    android:excludeFromRecents="true"
    android:taskAffinity="" />
```

---

## Integration Steps

### Step 1: Initialize Payment Configuration

```java
// Create payment configuration
final PaymentConfig config = new PaymentConfig(
    orderNumber,           // Your order number
    "YOUR_USERNAME",      // PayScoop username
    "YOUR_PASSWORD",      // PayScoop password
    sessionId             // Session ID from order creation
);

// Set payment details
config.setAmount("100.0");
config.setCurrency("TZS");

// Customize colors (optional)
config.setPrimaryColor("#FF5722");      // Orange
config.setSuccessColor("#009688");      // Teal
config.setErrorColor("#F44336");        // Red
config.setTextColor("#212121");         // Dark gray
config.setBackgroundColor("#FAFAFA");   // Light background
```

### Step 2: Create Order (Recommended)

Before showing payment UI, create an order:

```java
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
createPayScoopOrder.setConfig("YOUR_USERNAME", "YOUR_PASSWORD");

createPayScoopOrder.createOrder(scoopOrderDto, new PayScoopOrderCallback() {
    @Override
    public void onPayScoopOrderSuccessResponse(PayScoopOrderResponseDTO payScoopOrderResponse) {
        // Use the order response to configure payment
        config.setSessionId(payScoopOrderResponse.getSessionId());
        config.setOrderNumber(payScoopOrderResponse.getOrderNumber());
        
        // Show payment UI
        showPaymentUI(config);
    }

    @Override
    public void onPayScoopOrderErrorResponse(PayScoopErrorResponseDTO payScoopErrorResponseDTO) {
        // Handle order creation error
        Toast.makeText(MainActivity.this, 
            "Order creation failed: " + payScoopErrorResponseDTO.getMessage(), 
            Toast.LENGTH_LONG).show();
    }
});
```

### Step 3: Show Payment UI

```java
private void showPaymentUI(PaymentConfig config) {
    PaymentPlugin.showPaymentPage(MainActivity.this, config, new PaymentCallback() {
        @Override
        public void onPaymentSuccess(String transactionId, String orderId) {
            // Payment successful
            Toast.makeText(MainActivity.this,
                "Success! TXN: " + transactionId,
                Toast.LENGTH_LONG).show();
        }

        @Override
        public void onPaymentFailure(String errorCode, String errorMessage) {
            // Payment failed
            Toast.makeText(MainActivity.this,
                "Failed: " + errorCode + " - " + errorMessage,
                Toast.LENGTH_LONG).show();
        }

        @Override
        public void onPaymentCancelled() {
            // User cancelled payment
            Toast.makeText(MainActivity.this,
                "Payment Cancelled",
                Toast.LENGTH_SHORT).show();
        }
    });
}
```

### Step 4: Handle Activity Result

In your calling Activity:

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    PaymentPlugin.handleActivityResult(requestCode, resultCode, data);
}
```

---

## Configuration Options

### PaymentConfig Parameters

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `orderNumber` | String | ✅ | Unique order identifier |
| `paymentChannel` | String | ✅ | "push_ussd" for mobile money |
| `username` | String | ✅ | PayScoop merchant username |
| `password` | String | ✅ | PayScoop merchant password |
| `sessionId` | String | ✅ | Session ID from order creation |
| `amount` | String | ✅ | Payment amount (e.g., "100.0") |
| `currency` | String | ✅ | Currency code (e.g., "TZS") |

### Customization Options

| Method | Default | Description |
|--------|---------|-------------|
| `setPrimaryColor()` | `#6B4CDB` | Primary theme color |
| `setSuccessColor()` | `#4CAF50` | Success message color |
| `setErrorColor()` | `#D32F2F` | Error message color |
| `setTextColor()` | `#000000` | Primary text color |
| `setSecondaryTextColor()` | `#666666` | Secondary text color |
| `setBackgroundColor()` | `#FFFFFF` | Background color |

---

## UI Components

The payment plugin provides:

1. **Order Summary** - Displays amount and order ID
2. **Payment Methods** - Mobile Money (Cards temporarily disabled)
3. **Phone Input** - With automatic network detection
4. **Email Input** - For customer communication
5. **Confirm Payment Button** - Dynamically enabled/disabled
6. **Close Button** - Top-right (X) for cancellation

### Supported Networks

- ✅ Vodacom M-Pesa
- ✅ Airtel Money
- ✅ Tigo Pesa
- ✅ Halopesa

---

## Error Handling

### Common Error Codes

| Error Code | Description | Solution |
|------------|-------------|----------|
| `INVALID_CONFIG` | Missing credentials | Check username/password |
| `NETWORK_ERROR` | Network issues | Check internet connection |
| `PAYMENT_FAILED` | Payment processing failed | Retry or contact support |
| `SESSION_EXPIRED` | Session timeout | Recreate order |

### Handling Callbacks

```java
// Success
public void onPaymentSuccess(String transactionId, String orderId) {
    // Update order status, show success message
}

// Failure
public void onPaymentFailure(String errorCode, String errorMessage) {
    // Show error to user, allow retry
}

// Cancellation
public void onPaymentCancelled() {
    // User-initiated cancellation
}
```

---

## Best Practices

### 1. Order Creation
Always create an order before showing payment UI to ensure proper session management.

### 2. Error Handling
Implement comprehensive error handling for network issues and payment failures.

### 3. User Experience
- Show loading indicators during payment processing
- Provide clear error messages
- Allow easy cancellation
- Validate inputs before submission

### 4. Security
- Never hardcode credentials
- Use secure communication (HTTPS)
- Validate all inputs
- Store sensitive data securely

### Example Implementation

```java
public class CheckoutActivity extends AppCompatActivity {
    private static final String TAG = "CheckoutActivity";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        
        Button payButton = findViewById(R.id.pay_button);
        payButton.setOnClickListener(v -> initiatePayment());
    }
    
    private void initiatePayment() {
        // 1. Create order first
        createOrder();
    }
    
    private void createOrder() {
        // Order creation logic here
        // Then show payment UI with the order response
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        PaymentPlugin.handleActivityResult(requestCode, resultCode, data);
        
        if (resultCode == RESULT_OK) {
            // Handle successful payment
            String transactionId = data.getStringExtra("transactionId");
            completeOrder(transactionId);
        }
    }
    
    private void completeOrder(String transactionId) {
        // Update your order status with the transaction ID
    }
}
```

---

## Troubleshooting

### Common Issues

1. **Plugin not appearing**
   - Check activity registration in manifest
   - Verify theme application

2. **Payment failures**
   - Validate merchant credentials
   - Check network connectivity
   - Verify order creation

3. **UI issues**
   - Ensure proper color formats (6-digit hex)
   - Check layout inflation errors

### Logging

Enable debug logging to troubleshoot:

```java
// Add to your application class or main activity
System.setProperty("org.gtl.nativesdk.debug", "true");
```

---

## Support

For technical support or issues:
1. Check the debug logs
2. Verify network connectivity
3. Ensure valid merchant credentials
4. Contact PayScoop support with transaction details

---

## Version History

- **v1.0.0** (Current)
  - Initial release
  - Mobile Money payments
  - Customizable UI
  - Payment status polling

---

## License

This plugin is proprietary software. Unauthorized distribution or modification is prohibited.

---

**Note**: Always test payments in the sandbox environment before going live. Ensure your implementation handles all possible payment scenarios including failures, timeouts, and user cancellations.

#   N a t i v e - P a y - S c o o p - P l u g i n  
 