package com.gtl.nativepayscoopplugin;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.gtl.nativepayscoopplugin.config.PaymentConfig;
import com.gtl.nativepayscoopplugin.dto.PaymentRequestDTO;
import com.gtl.nativepayscoopplugin.utils.ColorUtils;

import org.gtl.nativesdk.android.components.CheckPayScoopPaymentStatus;
import org.gtl.nativesdk.android.components.MobileOperatorCheck;
import org.gtl.nativesdk.android.components.PayScoopPayment;
import org.gtl.nativesdk.data.dto.operator.PayScoopOperatorResponseDTO;
import org.gtl.nativesdk.data.dto.order.orderResponse.failedOrder.PayScoopErrorResponseDTO;
import org.gtl.nativesdk.data.dto.payment.PayScoopPaymentRequestDTO;
import org.gtl.nativesdk.data.dto.payment.PayScoopPaymentSuccessResponseDTO;
import org.gtl.nativesdk.data.dto.payment.status.PayScoopPaymentStatusResponseDTO;
import org.gtl.nativesdk.data.interfaces.MobileOperatorCheckCallback;
import org.gtl.nativesdk.data.interfaces.PayScoopPaymentCallback;
import org.gtl.nativesdk.data.interfaces.PayScoopPaymentStatusCallback;

import java.util.UUID;

public class PaymentActivity extends AppCompatActivity {

    // UI Components
    private TextView tvAmount, tvOrderId;
    private LinearLayout btnMobileMoney, btnCards, layoutMobileInput;
    private ImageView imgMobileMoney, imgCards;
    private TextView tvMobileMoney, tvCards;
    private EditText etPhoneNumber, etEmail;
    private Button btnConfirmPayment;
    private ImageView imgNetworkLogo;
    private ImageView imgMobileMoneyIcn;
    //private Button btnCancelPayment;
    private ImageView btnClose;

    // Payment Data
    private String selectedPaymentMethod = "mobile_money";
    private String orderNumber;
    //private String paymentChannel;
    private String amount = "100";
    private String currency = "TZS";
    private String username;
    private String password;
    private String sessionId;
    private String transactionId;

    // Color fields
    private String primaryColor;
    private String successColor;
    private String errorColor;
    private String textColor;
    private String secondaryTextColor;
    private String backgroundColor;

    // PayScoop SDK
    private PayScoopPayment paymentService;
    private CheckPayScoopPaymentStatus paymentStatusService;
    private MobileOperatorCheck mobileOperatorCheck;

    // Dialogs
    private Dialog loadingDialog;
    private Dialog successDialog;

    // Status polling
    private Handler statusHandler;
    private Runnable statusCheckRunnable;
    private static final int STATUS_CHECK_INTERVAL = 3000;
    private static final int MAX_STATUS_CHECKS = 60;
    private int statusCheckCount = 0;

    private boolean isDialogShowing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set dialog window properties
        setupDialogWindow();

        setContentView(R.layout.activity_payment);

        // Initialize SDK service
        paymentService = new PayScoopPayment();
        paymentStatusService = new CheckPayScoopPaymentStatus();
        mobileOperatorCheck = new MobileOperatorCheck();
        statusHandler = new Handler();

        // Initialize views
        initializeViews();

        // Get payment data from intent (ONLY ONCE!)
        getPaymentData();

        // Apply theme colors AFTER getting data
        applyThemeColors();

        // Setup listeners
        setupListeners();

        // Set default values
        setDefaultValues();

        // Apply disabled cards style AFTER data is loaded
        applyInitialDisabledCardsStyle();
    }


    /*private void setupDialogWindow() {
        Window window = getWindow();

        // Set dialog size and position
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.MATCH_PARENT;
        params.gravity = Gravity.BOTTOM; // Emerge from bottom
        params.dimAmount = 0.6f; // Dim background

        window.setAttributes(params);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // Add slide animation
        window.setWindowAnimations(R.style.DialogBottomAnimation);
    }*/

    private void setupDialogWindow() {
        Window window = getWindow();

        // Get screen dimensions
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenWidth = displayMetrics.widthPixels;
        int screenHeight = displayMetrics.heightPixels;

        // Calculate dialog dimensions with 16dp margins on all sides
        int margin = dpToPx(16);
        int dialogWidth = screenWidth - (2 * margin);
        int dialogHeight = screenHeight - (2 * margin);

        // Set dialog size and position
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = dialogWidth;
        params.height = dialogHeight;
        params.gravity = Gravity.CENTER; // Center on screen instead of bottom
        params.dimAmount = 0.6f;

        window.setAttributes(params);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // Remove the bottom animation since we're centering
        window.setWindowAnimations(R.style.DialogCenterAnimation);
    }

    private void initializeViews() {
        imgMobileMoneyIcn = findViewById(R.id.imgMobileMoneyIcn);
        imgNetworkLogo = findViewById(R.id.imgNetworkLogo);
        tvAmount = findViewById(R.id.tvAmount);
        tvOrderId = findViewById(R.id.tvOrderId);
        btnMobileMoney = findViewById(R.id.btnMobileMoney);
        btnCards = findViewById(R.id.btnCards);
        layoutMobileInput = findViewById(R.id.layoutMobileInput);
        imgMobileMoney = findViewById(R.id.imgMobileMoney);
        imgCards = findViewById(R.id.imgCards);
        tvMobileMoney = findViewById(R.id.tvMobileMoney);
        tvCards = findViewById(R.id.tvCards);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etEmail = findViewById(R.id.etEmail);
        btnConfirmPayment = findViewById(R.id.btnConfirmPayment);
        //btnCancelPayment = findViewById(R.id.btnCancelPayment);
        btnClose = findViewById(R.id.btnClose);
    }

    private void applyInitialDisabledCardsStyle() {
        PaymentConfig config = getPaymentConfigFromIntent();
        applyDisabledCardsStyle(config, dpToPx(8));
    }

    private void getPaymentData() {
        if (getIntent() != null) {
            // Basic payment data
            amount = getIntent().getStringExtra("amount");
            currency = getIntent().getStringExtra("currency");
            orderNumber = getIntent().getStringExtra("orderNumber");
            //paymentChannel = getIntent().getStringExtra("paymentChannel");
            username = getIntent().getStringExtra("username");
            password = getIntent().getStringExtra("password");
            sessionId = getIntent().getStringExtra("sessionId");

            // Color configurations with defaults
            primaryColor = getIntent().getStringExtra("primaryColor");
            successColor = getIntent().getStringExtra("successColor");
            errorColor = getIntent().getStringExtra("errorColor");
            textColor = getIntent().getStringExtra("textColor");
            secondaryTextColor = getIntent().getStringExtra("secondaryTextColor");
            backgroundColor = getIntent().getStringExtra("backgroundColor");

            // Set defaults if colors are not provided
            if (primaryColor == null || primaryColor.isEmpty()) primaryColor = "#6B4CDB";
            if (successColor == null || successColor.isEmpty()) successColor = "#4CAF50";
            if (errorColor == null || errorColor.isEmpty()) errorColor = "#D32F2F";
            if (textColor == null || textColor.isEmpty()) textColor = "#000000";
            if (secondaryTextColor == null || secondaryTextColor.isEmpty())
                secondaryTextColor = "#666666";
            if (backgroundColor == null || backgroundColor.isEmpty()) backgroundColor = "#FFFFFF";

            // Log received colors
            System.out.println("=== COLORS RECEIVED ===");
            System.out.println("Primary: " + primaryColor);
            System.out.println("Success: " + successColor);
            System.out.println("Error: " + errorColor);
            System.out.println("Text: " + textColor);
            System.out.println("Secondary Text: " + secondaryTextColor);
            System.out.println("Background: " + backgroundColor);
        }

        // Check if critical data is missing
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            System.out.println("CRITICAL: Username or password is null/empty!");
            Toast.makeText(this, "Invalid payment configuration. Missing credentials.", Toast.LENGTH_LONG).show();

            Intent resultIntent = new Intent();
            resultIntent.putExtra("cancelled", false);
            resultIntent.putExtra("errorCode", "INVALID_CONFIG");
            resultIntent.putExtra("errorMessage", "Missing username or password");
            setResult(RESULT_CANCELED, resultIntent);
            finish();
            return;
        }

        // Set default values if not provided
        if (orderNumber == null || orderNumber.isEmpty()) {
            orderNumber = generateOrderId();
        }
        //if (paymentChannel == null || paymentChannel.isEmpty()) paymentChannel = "push_ussd";
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
        }
        if (amount == null || amount.isEmpty()) amount = "100";
        if (currency == null || currency.isEmpty()) currency = "TZS";
    }

    private void setDefaultValues() {
        tvAmount.setText(currency + " " + amount);
        tvOrderId.setText(orderNumber);
    }

    private void setupListeners() {
        btnMobileMoney.setOnClickListener(v -> selectPaymentMethod("mobile_money"));
        //btnCards.setOnClickListener(v -> selectPaymentMethod("cards"));
        btnCards.setOnClickListener(v -> {
            Toast.makeText(PaymentActivity.this, "Card payments are temporarily unavailable", Toast.LENGTH_SHORT).show();
        });

        etPhoneNumber.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateForm();
                checkMobileNetwork(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateForm();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnConfirmPayment.setOnClickListener(v -> processPayment());

        //btnCancelPayment.setOnClickListener(v -> showCancelPaymentConfirmation());

        btnClose.setOnClickListener(v -> showCancelConfirmation());
    }

    private void showCancelPaymentConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Payment")
                .setMessage("Are you sure you want to cancel this payment?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    finishPayment(false);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void applyThemeColors() {
        PaymentConfig config = getPaymentConfigFromIntent();

        System.out.println("=== APPLYING THEME COLORS ===");
        System.out.println("Primary Color: " + config.getPrimaryColor());
        System.out.println("Primary Color Int: " + config.getPrimaryColorInt());

        if (hasCustomColors()) {
            // Apply dynamic theme colors to system UI
            applySystemThemeColors(config);

            // Apply color to close icon
            if (btnClose != null) {
                btnClose.setColorFilter(config.getSecondaryTextColorInt());
            }
        }

        // Apply background color to main container
        LinearLayout mainContainer = findViewById(R.id.mainContainer);
        if (mainContainer != null) {
            mainContainer.setBackgroundColor(config.getBackgroundColorInt());
        }

        // Apply colors to text views
        applyColorsToTextViews(config);

        // Apply input field colors
        applyInputFieldColors(config);

        // Apply button colors
        applyButtonColors(config);

        // Refresh payment method UI with new colors
        selectPaymentMethod(selectedPaymentMethod);
    }

    private void applySystemThemeColors(PaymentConfig config) {
        try {
            Window window = getWindow();

            // Change status bar color
            window.setStatusBarColor(config.getPrimaryColorInt());

            // Change navigation bar color (if needed)
            window.setNavigationBarColor(config.getPrimaryColorInt());

            // Make status bar icons dark/light for better contrast
            if (isColorDark(config.getPrimaryColorInt())) {
                // Light icons for dark status bar
                window.getDecorView().setSystemUiVisibility(
                        window.getDecorView().getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                );
            } else {
                // Dark icons for light status bar
                window.getDecorView().setSystemUiVisibility(
                        window.getDecorView().getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                );
            }

            System.out.println("System theme colors applied: " + config.getPrimaryColor());

        } catch (Exception e) {
            System.out.println("Error applying system theme colors: " + e.getMessage());
        }
    }

    private boolean isColorDark(int color) {
        double darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255;
        return darkness >= 0.5;
    }

    private void applyColorsToTextViews(PaymentConfig config) {
        // Primary text elements
        if (tvAmount != null) tvAmount.setTextColor(config.getTextColorInt());
        if (tvOrderId != null) tvOrderId.setTextColor(config.getTextColorInt());

        // Secondary text elements
        TextView tvPriceSummary = findViewById(R.id.tvPriceSummary);
        TextView tvOrderLabel = findViewById(R.id.tvOrderLabel);
        TextView tvPaymentOptions = findViewById(R.id.tvPaymentOptions);

        if (tvPriceSummary != null) tvPriceSummary.setTextColor(config.getSecondaryTextColorInt());
        if (tvOrderLabel != null) tvOrderLabel.setTextColor(config.getSecondaryTextColorInt());
        if (tvPaymentOptions != null) tvPaymentOptions.setTextColor(config.getTextColorInt());
    }

    /*private void applyButtonColors(PaymentConfig config) {
        System.out.println("=== APPLYING BUTTON COLORS ===");
        System.out.println("Primary Color: " + config.getPrimaryColor());
        System.out.println("Primary Color Int: " + config.getPrimaryColorInt());
        System.out.println("Has custom colors: " + hasCustomColors());

        if (hasCustomColors()) {
            // Use dynamic custom colors
            // FORCE remove any existing background first
            btnConfirmPayment.setBackgroundResource(0);
            btnConfirmPayment.setBackgroundColor(Color.TRANSPARENT);

            // Now apply our custom background
            GradientDrawable buttonBg = new GradientDrawable();
            buttonBg.setColor(config.getPrimaryColorInt());
            buttonBg.setCornerRadius(dpToPx(8));

            btnConfirmPayment.setBackground(buttonBg);

            // Set text color with proper contrast
            int contrastColor = ColorUtils.getContrastColor(config.getPrimaryColor());
            btnConfirmPayment.setTextColor(contrastColor);

            System.out.println("Custom button color applied: " + config.getPrimaryColor());
        } else {
            // Use default drawable from XML
            btnConfirmPayment.setBackgroundResource(R.drawable.button_primary);
            btnConfirmPayment.setTextColor(Color.WHITE);
            System.out.println("Default button drawable applied");
        }
    }*/

    private void applyButtonColors(PaymentConfig config) {
        System.out.println("=== APPLYING BUTTON COLORS ===");
        System.out.println("Primary Color: " + config.getPrimaryColor());
        System.out.println("Primary Color Int: " + config.getPrimaryColorInt());
        System.out.println("Has custom colors: " + hasCustomColors());

        // Remove Material3 theme influence first
        btnConfirmPayment.setBackgroundTintList(null);
        btnConfirmPayment.setBackgroundTintMode(null);

        if (hasCustomColors()) {
            // Apply custom colors
            GradientDrawable buttonBg = new GradientDrawable();
            buttonBg.setColor(config.getPrimaryColorInt());
            buttonBg.setCornerRadius(dpToPx(8));
            btnConfirmPayment.setBackground(buttonBg);

            int contrastColor = ColorUtils.getContrastColor(config.getPrimaryColor());
            btnConfirmPayment.setTextColor(contrastColor);
            System.out.println("Custom button color applied: " + config.getPrimaryColor());
        } else {
            // Use default drawable from XML
            btnConfirmPayment.setBackgroundResource(R.drawable.button_primary);
            btnConfirmPayment.setTextColor(Color.WHITE);
            System.out.println("Default button drawable applied");
        }

        // Update the button state based on form validation
        validateForm();
    }

    // Helper method to darken a color (for pressed state if needed later)
    private int darkenColor(int color, float factor) {
        int a = Color.alpha(color);
        int r = Math.round(Color.red(color) * factor);
        int g = Math.round(Color.green(color) * factor);
        int b = Math.round(Color.blue(color) * factor);
        return Color.argb(a,
                Math.min(r, 255),
                Math.min(g, 255),
                Math.min(b, 255));
    }

    // Helper method to lighten a color (for disabled state if needed later)
    private int lightenColor(int color, float factor) {
        int a = Color.alpha(color);
        int r = (int) ((Color.red(color) * factor) + (255 * (1 - factor)));
        int g = (int) ((Color.green(color) * factor) + (255 * (1 - factor)));
        int b = (int) ((Color.blue(color) * factor) + (255 * (1 - factor)));
        return Color.argb(a,
                Math.min(r, 255),
                Math.min(g, 255),
                Math.min(b, 255));
    }

    private void applyInputFieldColors(PaymentConfig config) {
        // Simple input field styling - just colors, keep original borders from XML
        if (etPhoneNumber != null) {
            etPhoneNumber.setTextColor(config.getTextColorInt());
            etPhoneNumber.setHintTextColor(config.getSecondaryTextColorInt());
        }
        if (etEmail != null) {
            etEmail.setTextColor(config.getTextColorInt());
            etEmail.setHintTextColor(config.getSecondaryTextColorInt());
        }

        // Apply color to country code text
        TextView countryCode = findViewById(R.id.tvCountryCode);
        if (countryCode != null) {
            countryCode.setTextColor(config.getTextColorInt());
        }
    }

    private void selectPaymentMethod(String method) {

        selectedPaymentMethod = method;
        PaymentConfig config = getPaymentConfigFromIntent();

        System.out.println("=== Selecting payment method: " + method + " ===");
        System.out.println("Primary color: " + config.getPrimaryColor());

        int cornerRadius = dpToPx(8);

        if (method.equals("mobile_money")) {
            // Mobile Money - SELECTED
            if (hasCustomColors()) {
                // Use dynamic colors
                GradientDrawable selectedBg = new GradientDrawable();
                selectedBg.setColor(lightenColor(config.getBackgroundColorInt(), 0.9f)); // Light tint
                selectedBg.setStroke(dpToPx(2), config.getPrimaryColorInt());
                selectedBg.setCornerRadius(cornerRadius);
                btnMobileMoney.setBackground(selectedBg);
            } else {
                // Use default drawable
                btnMobileMoney.setBackgroundResource(R.drawable.payment_method_selected);
            }

            imgMobileMoney.setColorFilter(config.getPrimaryColorInt());
            imgMobileMoneyIcn.setColorFilter(config.getPrimaryColorInt());
            tvMobileMoney.setTextColor(config.getPrimaryColorInt());

            // Cards - UNSELECTED
            /*if (hasCustomColors()) {
                GradientDrawable unselectedBg = new GradientDrawable();
                unselectedBg.setColor(Color.WHITE);
                unselectedBg.setStroke(dpToPx(1), Color.parseColor("#E0E0E0"));
                unselectedBg.setCornerRadius(cornerRadius);
                btnCards.setBackground(unselectedBg);
            } else {
                btnCards.setBackgroundResource(R.drawable.payment_method_unselected);
            }

            imgCards.setColorFilter(config.getSecondaryTextColorInt());
            tvCards.setTextColor(config.getSecondaryTextColorInt());*/

            // Cards - DISABLED STYLE
            applyDisabledCardsStyle(config, cornerRadius);

            layoutMobileInput.setVisibility(View.VISIBLE);
        } else {
            // Mobile Money - UNSELECTED
            /*if (hasCustomColors()) {
                GradientDrawable unselectedBg = new GradientDrawable();
                unselectedBg.setColor(Color.WHITE);
                unselectedBg.setStroke(dpToPx(1), Color.parseColor("#E0E0E0"));
                unselectedBg.setCornerRadius(cornerRadius);
                btnMobileMoney.setBackground(unselectedBg);
            } else {
                btnMobileMoney.setBackgroundResource(R.drawable.payment_method_unselected);
            }

            imgMobileMoney.setColorFilter(config.getSecondaryTextColorInt());
            imgMobileMoneyIcn.setColorFilter(config.getSecondaryTextColorInt());
            tvMobileMoney.setTextColor(config.getSecondaryTextColorInt());

            // Cards - SELECTED
            if (hasCustomColors()) {
                GradientDrawable selectedBg = new GradientDrawable();
                selectedBg.setColor(lightenColor(config.getBackgroundColorInt(), 0.9f)); // Light tint
                selectedBg.setStroke(dpToPx(2), config.getPrimaryColorInt());
                selectedBg.setCornerRadius(cornerRadius);
                btnCards.setBackground(selectedBg);
            } else {
                btnCards.setBackgroundResource(R.drawable.payment_method_selected);
            }

            imgCards.setColorFilter(config.getPrimaryColorInt());
            tvCards.setTextColor(config.getPrimaryColorInt());

            layoutMobileInput.setVisibility(View.GONE);*/

            Toast.makeText(this, "Card payments are temporarily unavailable", Toast.LENGTH_SHORT).show();
           // return;
        }
    }


    private void applyDisabledCardsStyle(PaymentConfig config, int cornerRadius) {
        if (hasCustomColors()) {
            GradientDrawable disabledBg = new GradientDrawable();
            disabledBg.setColor(Color.parseColor("#F5F5F5")); // Light gray background
            disabledBg.setStroke(dpToPx(1), Color.parseColor("#CCCCCC")); // Light gray border
            disabledBg.setCornerRadius(cornerRadius);
            btnCards.setBackground(disabledBg);
        } else {
            btnCards.setBackgroundResource(R.drawable.payment_method_disabled);
        }

        imgCards.setColorFilter(Color.parseColor("#999999")); // Gray color
        tvCards.setTextColor(Color.parseColor("#999999")); // Gray color

        // Also gray out the card logos
        LinearLayout cardLogosLayout = btnCards.findViewById(R.id.card_logos_layout);
        if (cardLogosLayout != null) {
            for (int i = 0; i < cardLogosLayout.getChildCount(); i++) {
                View child = cardLogosLayout.getChildAt(i);
                if (child instanceof ImageView) {
                    ((ImageView) child).setColorFilter(Color.parseColor("#999999"));
                }
            }
        }
    }

    /**
     * Check if custom colors were provided (not defaults)
     */
    private boolean hasCustomColors() {
        // Check if any color is different from the default (with null safety)
        return (primaryColor != null && !primaryColor.equals("#6B4CDB")) ||
                (successColor != null && !successColor.equals("#4CAF50")) ||
                (errorColor != null && !errorColor.equals("#D32F2F")) ||
                (backgroundColor != null && !backgroundColor.equals("#FFFFFF"));
    }


        private PaymentConfig getPaymentConfigFromIntent() {
        PaymentConfig config = new PaymentConfig(orderNumber, username, password, sessionId);
        config.setAmount(amount);
        config.setCurrency(currency);

        // Set colors
        config.setPrimaryColor(primaryColor);
        config.setSuccessColor(successColor);
        config.setErrorColor(errorColor);
        config.setTextColor(textColor);
        config.setSecondaryTextColor(secondaryTextColor);
        config.setBackgroundColor(backgroundColor);

        return config;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    /*private boolean validateForm() {
        boolean isValid = false;

        if (selectedPaymentMethod.equals("mobile_money")) {
            String phone = etPhoneNumber.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            isValid = isValidPhone(phone) && isValidEmail(email);
        } else {
            String email = etEmail.getText().toString().trim();
            isValid = isValidEmail(email);
        }

        btnConfirmPayment.setEnabled(isValid);
        btnConfirmPayment.setAlpha(isValid ? 1.0f : 0.5f);

        return isValid;
    }*/

    private boolean validateForm() {
        boolean isValid = false;

        if (selectedPaymentMethod.equals("mobile_money")) {
            String phone = etPhoneNumber.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            isValid = isValidPhone(phone) && isValidEmail(email);
        } else {
            String email = etEmail.getText().toString().trim();
            isValid = isValidEmail(email);
        }

        btnConfirmPayment.setEnabled(isValid);

        if (hasCustomColors()) {
            // For custom colors, recreate the background for disabled state
            PaymentConfig config = getPaymentConfigFromIntent();
            GradientDrawable buttonBg = new GradientDrawable();

            if (isValid) {
                // Enabled state - use primary color
                buttonBg.setColor(config.getPrimaryColorInt());
                int contrastColor = ColorUtils.getContrastColor(config.getPrimaryColor());
                btnConfirmPayment.setTextColor(contrastColor);
            } else {
                // Disabled state - use lightened version
                buttonBg.setColor(lightenColor(config.getPrimaryColorInt(), 0.4f));
                btnConfirmPayment.setTextColor(Color.parseColor("#AAAAAA"));
            }

            buttonBg.setCornerRadius(dpToPx(8));
            btnConfirmPayment.setBackground(buttonBg);
        } else {
            // For default style, just use alpha
            btnConfirmPayment.setAlpha(isValid ? 1.0f : 0.5f);
        }

        return isValid;
    }

    private boolean isValidPhone(String phone) {
        return phone.length() == 9 && phone.matches("\\d+");
    }

    private boolean isValidEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        return email.matches(emailPattern);
    }

    private void checkMobileNetwork(String phoneNumber) {
        if (phoneNumber.length() % 3 == 0) {
            mobileOperatorCheck.checkMobileOperator("0" + phoneNumber, new MobileOperatorCheckCallback() {
                @Override
                public void onMobileOperatorCheckSuccessResponse(PayScoopOperatorResponseDTO response) {
                    runOnUiThread(() -> updateNetworkLogoFromAPIResponse(response.getOperatorName()));
                }

                @Override
                public void onMobileOperatorCheckErrorResponse(PayScoopOperatorResponseDTO response) {
                    runOnUiThread(() ->
                            Toast.makeText(PaymentActivity.this, "Error: " + response.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            });
        }
    }

    private void updateNetworkLogoFromAPIResponse(String networkName) {
        String normalizedNetwork = networkName.toLowerCase();
        int logoResource;

        switch (normalizedNetwork) {
            case "vodacom":
            case "mpesa-tanzania":
                logoResource = R.mipmap.ic_vodacom;
                break;
            case "airtel":
            case "airtelmoney-tanzania":
                logoResource = R.mipmap.ic_airtel;
                break;
            case "tigo":
            case "mixx_by_yas-tanzania":
                logoResource = R.mipmap.ic_tigo;
                break;
            case "halopesa-tanzania":
                logoResource = R.mipmap.ic_haloptel;
                break;
            default:
                logoResource = R.drawable.icon_background_blue;
                break;
        }

        setNetworkLogoResource(logoResource);
    }

    private void setNetworkLogoResource(int resourceId) {
        imgNetworkLogo.animate()
                .alpha(0.7f)
                .setDuration(150)
                .withEndAction(() -> {
                    imgNetworkLogo.setImageResource(resourceId);
                    imgNetworkLogo.animate()
                            .alpha(1f)
                            .setDuration(150)
                            .start();
                })
                .start();
    }

    private void processPayment() {
        if (!validateForm()) {
            Toast.makeText(this, "Please fill all required fields correctly", Toast.LENGTH_SHORT).show();
            return;
        }

        btnConfirmPayment.setEnabled(false);
        btnConfirmPayment.setText("Processing...");

        String phone = "";
        if (selectedPaymentMethod.equals("mobile_money")) {
            phone = "255" + etPhoneNumber.getText().toString().trim();
        }
        String email = etEmail.getText().toString().trim();

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setOrderNumber(orderNumber);
        request.setPaymentMethod(selectedPaymentMethod.equalsIgnoreCase("mobile_money") ? "mobile" : "cards");
        request.setMsisdn(phone);
        request.setPaymentChannel("push_ussd");

        initiatePayment(request);
    }

    private void initiatePayment(PaymentRequestDTO request) {
        paymentService.setConfig(username, password);

        PayScoopPaymentRequestDTO paymentRequest = new PayScoopPaymentRequestDTO();
        paymentRequest.setOrderNumber(request.getOrderNumber());
        paymentRequest.setPaymentMethod(request.getPaymentMethod());
        paymentRequest.setMsisdn(request.getMsisdn());
        paymentRequest.setPaymentChannel(request.getPaymentChannel());

        paymentService.setSessionId(sessionId);

        paymentService.initiatePayment(paymentRequest, new PayScoopPaymentCallback() {
            @Override
            public void onPayScoopPaymentSuccessResponse(PayScoopPaymentSuccessResponseDTO successResponse) {
                runOnUiThread(() -> {
                    btnConfirmPayment.setText("CONFIRM PAYMENT");

                    if (successResponse.getSuccessful() != null && successResponse.getSuccessful()) {
                        transactionId = successResponse.getTransactionId();
                        showLoadingDialog();
                        startPaymentStatusPolling();
                    } else {
                        String message = successResponse.getMessage();
                        if (message == null || message.isEmpty()) {
                            message = "Payment initiation failed. Please try again.";
                        }
                        Toast.makeText(PaymentActivity.this, message, Toast.LENGTH_LONG).show();
                        btnConfirmPayment.setEnabled(true);
                    }
                });
            }

            @Override
            public void onPayScoopPaymentErrorResponse(PayScoopErrorResponseDTO errorResponse) {
                runOnUiThread(() -> {
                    btnConfirmPayment.setText("CONFIRM PAYMENT");
                    btnConfirmPayment.setEnabled(true);

                    String message = errorResponse.getMessage();
                    if (message == null || message.isEmpty()) {
                        message = "Payment failed. Please try again.";
                    }
                    Toast.makeText(PaymentActivity.this, "Error: " + message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void showLoadingDialog() {
        loadingDialog = new Dialog(this);
        loadingDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        loadingDialog.setContentView(R.layout.dialog_payment_loading);
        loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        loadingDialog.setCancelable(false);

        Window window = loadingDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.BOTTOM;
        wlp.width = WindowManager.LayoutParams.MATCH_PARENT;
        wlp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        wlp.dimAmount = 0.6f;
        wlp.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);
        window.setWindowAnimations(R.style.DialogBottomAnimation);

        ImageView btnClose = loadingDialog.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            stopPaymentStatusPolling();
            loadingDialog.dismiss();
            showCancelConfirmation();
        });

        loadingDialog.show();
    }

    private void startPaymentStatusPolling() {
        statusCheckCount = 0;

        statusCheckRunnable = new Runnable() {
            @Override
            public void run() {
                if (statusCheckCount >= MAX_STATUS_CHECKS) {
                    handlePaymentTimeout();
                    return;
                }

                statusCheckCount++;
                checkPaymentStatus();
                statusHandler.postDelayed(this, STATUS_CHECK_INTERVAL);
            }
        };

        statusHandler.post(statusCheckRunnable);
    }

    private void stopPaymentStatusPolling() {
        if (statusCheckRunnable != null) {
            statusHandler.removeCallbacks(statusCheckRunnable);
        }
    }

    private void checkPaymentStatus() {
        this.paymentStatusService.setCallback(new PayScoopPaymentStatusCallback() {
            @Override
            public void onPayScoopPaymentStatusSuccessResponse(PayScoopPaymentStatusResponseDTO statusResponse) {
                runOnUiThread(() -> handlePaymentStatus(statusResponse.getStatus(), statusResponse.getMessage()));
            }

            @Override
            public void onPayScoopPaymentStatusErrorResponse(PayScoopErrorResponseDTO error) {
                runOnUiThread(() -> updateLoadingMessage("Checking payment status..."));
            }
        });

        this.paymentStatusService.checkPaymentStatus(orderNumber, sessionId);
    }

    private void handlePaymentStatus(String status, String message) {
        if (isDialogShowing) return;

        switch (status.toLowerCase()) {
            case "completed":
            case "success":
                isDialogShowing = true;
                stopPaymentStatusPolling();
                dismissLoadingDialog();
                showSuccessDialog();
                break;

            case "pending":
            case "initiated":
                updateLoadingMessage("Processing payment...");
                break;

            case "failed":
            case "rejected":
            case "cancelled":
                isDialogShowing = true;
                stopPaymentStatusPolling();
                dismissLoadingDialog();
                showPaymentFailedDialog(message);
                break;

            default:
                updateLoadingMessage("Verifying payment...");
                break;
        }
    }

    private void handlePaymentTimeout() {
        stopPaymentStatusPolling();
        dismissLoadingDialog();

        new AlertDialog.Builder(this)
                .setTitle("Payment Status Unknown")
                .setMessage("We're still processing your payment. You'll receive a confirmation shortly.")
                .setPositiveButton("OK", (dialog, which) -> finishPayment(false))
                .setCancelable(false)
                .show();
    }

    private void updateLoadingMessage(String message) {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            TextView tvLoadingMessage = loadingDialog.findViewById(R.id.tvLoadingMessage);
            if (tvLoadingMessage != null) {
                tvLoadingMessage.setText(message);
            }
        }
    }

    private void dismissLoadingDialog() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }

    private void showSuccessDialog() {
        successDialog = new Dialog(this);
        successDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        successDialog.setContentView(R.layout.dialog_payment_success);
        successDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        successDialog.setCancelable(false);

        PaymentConfig config = getPaymentConfigFromIntent();

        TextView tvSuccessMessage = successDialog.findViewById(R.id.tvSuccessMessage);
        if (tvSuccessMessage != null) {
            tvSuccessMessage.setTextColor(config.getSuccessColorInt());
        }

        Window window = successDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.BOTTOM;
        wlp.width = WindowManager.LayoutParams.MATCH_PARENT;
        wlp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        wlp.dimAmount = 0.6f;
        wlp.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);
        window.setWindowAnimations(R.style.DialogBottomAnimation);

        ImageView btnClose = successDialog.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            successDialog.dismiss();
            isDialogShowing = false;
            finishPayment(true);
        });

        successDialog.setOnDismissListener(dialog -> isDialogShowing = false);
        successDialog.show();

        new Handler().postDelayed(() -> {
            if (successDialog != null && successDialog.isShowing()) {
                successDialog.dismiss();
                isDialogShowing = false;
                finishPayment(true);
            }
        }, 3000);
    }

    private void showPaymentFailedDialog(String message) {
        Dialog failedDialog = new Dialog(this);
        failedDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        failedDialog.setContentView(R.layout.payment_failed_dialog_layout);
        failedDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        failedDialog.setCancelable(false);

        PaymentConfig config = getPaymentConfigFromIntent();

        TextView tvPaymentFailed = failedDialog.findViewById(R.id.tvPaymentFailed);
        if (tvPaymentFailed != null) {
            tvPaymentFailed.setTextColor(config.getErrorColorInt());
        }

        Button btnRetry = failedDialog.findViewById(R.id.btnRetry);
        if (btnRetry != null) {
            GradientDrawable retryBg = new GradientDrawable();
            retryBg.setColor(config.getPrimaryColorInt());
            retryBg.setCornerRadius(dpToPx(8));
            btnRetry.setBackground(retryBg);
            btnRetry.setTextColor(ColorUtils.getContrastColor(config.getPrimaryColor()));
        }

        Window window = failedDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.BOTTOM;
        wlp.width = WindowManager.LayoutParams.MATCH_PARENT;
        wlp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        wlp.dimAmount = 0.6f;
        wlp.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);
        window.setWindowAnimations(R.style.DialogBottomAnimation);

        TextView tvErrorMessage = failedDialog.findViewById(R.id.tvErrorMessage);
        if (message != null && !message.isEmpty()) {
            tvErrorMessage.setText(message);
            tvErrorMessage.setVisibility(View.VISIBLE);
        }

        ImageView btnClose = failedDialog.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            failedDialog.dismiss();
            isDialogShowing = false;
            finishPayment(false);
        });

        btnRetry.setOnClickListener(v -> {
            failedDialog.dismiss();
            isDialogShowing = false;
            btnConfirmPayment.setEnabled(true);
        });

        failedDialog.setOnDismissListener(dialog -> isDialogShowing = false);
        failedDialog.show();
    }

    private void showCancelConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Payment")
                .setMessage("Your payment is being processed. Are you sure you want to cancel?")
                .setPositiveButton("Yes", (dialog, which) -> finishPayment(false))
                .setNegativeButton("No", (dialog, which) -> {
                    showLoadingDialog();
                    startPaymentStatusPolling();
                })
                .show();
    }

    /*private void finishPayment(boolean success) {
        Intent resultIntent = new Intent();
        if (success) {
            resultIntent.putExtra("transactionId", transactionId);
            resultIntent.putExtra("orderId", orderNumber);
            setResult(RESULT_OK, resultIntent);
        } else {
            resultIntent.putExtra("cancelled", true);
            setResult(RESULT_CANCELED, resultIntent);
        }
        finish();
    }*/

    private void finishPayment(boolean success) {
        Intent resultIntent = new Intent();
        if (success) {
            resultIntent.putExtra("transactionId", transactionId);
            resultIntent.putExtra("orderId", orderNumber);
            setResult(RESULT_OK, resultIntent);
        } else {
            resultIntent.putExtra("cancelled", true);
            setResult(RESULT_CANCELED, resultIntent);
        }
        finish();
        // Use center animation for exit
        overridePendingTransition(0, R.anim.slide_out_center);
    }

    private String generateOrderId() {
        long timestamp = System.currentTimeMillis();
        String timeStr = String.valueOf(timestamp);
        int random = (int) (Math.random() * 100);

        return "#ORD-20251118-" + timeStr.substring(timeStr.length() - 6) +
                "-026-000117-" + String.format("%02d", random);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        new AlertDialog.Builder(this)
                .setTitle("Cancel Payment")
                .setMessage("Are you sure you want to cancel this payment?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    stopPaymentStatusPolling();
                    finishPayment(false);
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        stopPaymentStatusPolling();
        dismissLoadingDialog();

        if (successDialog != null && successDialog.isShowing()) {
            successDialog.dismiss();
        }
    }
}