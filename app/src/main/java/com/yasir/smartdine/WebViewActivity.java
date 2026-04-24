package com.yasir.smartdine;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;

public class WebViewActivity extends AppCompatActivity {

    private WebView webView;
    private ImageButton backBtn;
    private TextView pageTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        backBtn = findViewById(R.id.back_btn);
        pageTitle = findViewById(R.id.page_title);
        webView = findViewById(R.id.webview);

        // Get content type from intent
        String contentType = getIntent().getStringExtra("content_type");
        String title = getIntent().getStringExtra("title");

        if (title != null) {
            pageTitle.setText(title);
        }

        // Setup back button
        backBtn.setOnClickListener(v -> finish());

        // Configure WebView
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        // Load content based on type
        if (contentType != null) {
            if (contentType.equals("privacy")) {
                loadPrivacyPolicy();
            } else if (contentType.equals("terms")) {
                loadTermsAndConditions();
            }
        }
    }

    private void loadPrivacyPolicy() {
        String htmlContent = "<!DOCTYPE html>" +
                "<html><head><meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<style>body { font-family: Arial, sans-serif; padding: 20px; line-height: 1.6; color: #333; } " +
                "h1 { color: #d32f2f; } h2 { color: #555; margin-top: 20px; }</style></head><body>" +
                "<h1>Privacy Policy</h1>" +
                "<p><strong>Last Updated:</strong> " + java.text.DateFormat.getDateInstance().format(new java.util.Date()) + "</p>" +
                "<h2>1. Information We Collect</h2>" +
                "<p>We collect information that you provide directly to us, including:</p>" +
                "<ul>" +
                "<li>Name and contact information</li>" +
                "<li>Email address</li>" +
                "<li>Phone number</li>" +
                "<li>Booking and reservation information</li>" +
                "<li>Payment information (processed securely through third-party providers)</li>" +
                "</ul>" +
                "<h2>2. How We Use Your Information</h2>" +
                "<p>We use the information we collect to:</p>" +
                "<ul>" +
                "<li>Process and manage your reservations and bookings</li>" +
                "<li>Send you confirmations and updates about your bookings</li>" +
                "<li>Respond to your inquiries and provide customer support</li>" +
                "<li>Send you promotional offers and updates (with your consent)</li>" +
                "<li>Improve our services and user experience</li>" +
                "</ul>" +
                "<h2>3. Information Sharing</h2>" +
                "<p>We do not sell, trade, or rent your personal information to third parties. We may share your information only:</p>" +
                "<ul>" +
                "<li>With restaurant partners to fulfill your reservations</li>" +
                "<li>With service providers who assist us in operating our app</li>" +
                "<li>When required by law or to protect our rights</li>" +
                "</ul>" +
                "<h2>4. Data Security</h2>" +
                "<p>We implement appropriate security measures to protect your personal information. However, no method of transmission over the internet is 100% secure.</p>" +
                "<h2>5. Your Rights</h2>" +
                "<p>You have the right to:</p>" +
                "<ul>" +
                "<li>Access your personal information</li>" +
                "<li>Correct inaccurate information</li>" +
                "<li>Request deletion of your information</li>" +
                "<li>Opt-out of marketing communications</li>" +
                "</ul>" +
                "<h2>6. Contact Us</h2>" +
                "<p>If you have questions about this Privacy Policy, please contact us at:</p>" +
                "<p>Email: privacy@smartdine.com</p>" +
                "</body></html>";

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
    }

    private void loadTermsAndConditions() {
        String htmlContent = "<!DOCTYPE html>" +
                "<html><head><meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<style>body { font-family: Arial, sans-serif; padding: 20px; line-height: 1.6; color: #333; } " +
                "h1 { color: #d32f2f; } h2 { color: #555; margin-top: 20px; }</style></head><body>" +
                "<h1>Terms & Conditions</h1>" +
                "<p><strong>Last Updated:</strong> " + java.text.DateFormat.getDateInstance().format(new java.util.Date()) + "</p>" +
                "<h2>1. Acceptance of Terms</h2>" +
                "<p>By accessing and using the SmartDine application, you accept and agree to be bound by these Terms and Conditions.</p>" +
                "<h2>2. Use of the Service</h2>" +
                "<p>You agree to use the SmartDine app only for lawful purposes and in accordance with these Terms. You agree not to:</p>" +
                "<ul>" +
                "<li>Use the app in any way that violates any applicable law</li>" +
                "<li>Attempt to gain unauthorized access to the app or its related systems</li>" +
                "<li>Interfere with or disrupt the app or servers</li>" +
                "<li>Use the app to transmit any harmful or malicious code</li>" +
                "</ul>" +
                "<h2>3. Reservations and Bookings</h2>" +
                "<p>When making a reservation through SmartDine:</p>" +
                "<ul>" +
                "<li>You are responsible for providing accurate information</li>" +
                "<li>Reservations are subject to restaurant availability</li>" +
                "<li>Cancellation policies vary by restaurant</li>" +
                "<li>We are not responsible for restaurant service quality or food quality</li>" +
                "</ul>" +
                "<h2>4. Payment Terms</h2>" +
                "<p>Payment processing is handled by secure third-party providers. You agree to provide accurate payment information and authorize charges for services you use.</p>" +
                "<h2>5. User Accounts</h2>" +
                "<p>You are responsible for:</p>" +
                "<ul>" +
                "<li>Maintaining the confidentiality of your account credentials</li>" +
                "<li>All activities that occur under your account</li>" +
                "<li>Notifying us immediately of any unauthorized use</li>" +
                "</ul>" +
                "<h2>6. Limitation of Liability</h2>" +
                "<p>SmartDine shall not be liable for any indirect, incidental, special, or consequential damages arising from your use of the app.</p>" +
                "<h2>7. Modifications to Terms</h2>" +
                "<p>We reserve the right to modify these Terms at any time. Continued use of the app after changes constitutes acceptance of the modified Terms.</p>" +
                "<h2>8. Contact Information</h2>" +
                "<p>For questions about these Terms, please contact us at:</p>" +
                "<p>Email: support@smartdine.com</p>" +
                "</body></html>";

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

