package com.notification_service.service;


import com.notification_service.dto.OrderEvent;
import com.notification_service.dto.PaymentEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // ===== ORDER PLACED EMAIL =====
    @Async("notificationTaskExecutor")
    public CompletableFuture<Void> sendOrderConfirmation(
            OrderEvent event) {
        try {
            log.info("🧵 [Thread: {}] Sending order " +
                            "confirmation to: {}",
                    Thread.currentThread().getName(),
                    event.getCustomerEmail());


            MimeMessage message =
                    mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(event.getCustomerEmail());
            helper.setSubject(
                    "✅ Order Confirmed - "
                            + event.getOrderId());

            String itemsHtml = event.getItems()
                    .stream()
                    .map(item -> String.format(
                            "<tr>" +
                                    "<td>%s</td>" +
                                    "<td>%d</td>" +
                                    "<td>₹%.2f</td>" +
                                    "<td>₹%.2f</td>" +
                                    "</tr>",
                            item.getProductName(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            item.getTotalPrice()))
                    .collect(Collectors.joining());
            // WHY Stream API here?
            // Java 8! Build HTML rows
            // for each order item!
            // Clean transformation!

            String htmlBody = String.format("""
                            <html>
                            <body style="font-family: Arial;">
                                <h2 style="color: #2E86AB;">
                                    ✅ Order Confirmed!
                                </h2>
                                <p>Dear <b>%s</b>,</p>
                                <p>Your order has been placed
                                   successfully!</p>
                            
                                <h3>Order Details</h3>
                                <table border="1" cellpadding="10"
                                       style="border-collapse: collapse; width:100%%;">
                                    <tr style="background:#f0f0f0;">
                                        <th>Product</th>
                                        <th>Qty</th>
                                        <th>Price</th>
                                        <th>Total</th>
                                    </tr>
                                    %s
                                </table>
                            
                                <h3>Order Summary</h3>
                                <p><b>Order ID:</b> %s</p>
                                <p><b>Total Amount:</b> ₹%.2f</p>
                                <p><b>Delivery Address:</b> %s</p>
                                <p><b>Status:</b>
                                   <span style="color: green;">
                                   %s</span></p>
                            
                                <br/>
                                <p>Thank you for shopping
                                   with us!</p>
                            </body>
                            </html>
                            """,
                    event.getCustomerName(),
                    itemsHtml,
                    event.getOrderId(),
                    event.getTotalAmount(),
                    event.getDeliveryAddress(),
                    event.getStatus()
            );

            helper.setText(htmlBody, true);
            mailSender.send(message);

            log.info("✅ [Thread: {}] Order " +
                            "confirmation sent: {}",
                    Thread.currentThread().getName(),
                    event.getCustomerEmail());

            // WHY completedFuture(null)?
            // Tells the caller "I finished
            // successfully, here's nothing
            // useful to return except success
            // itself" — CompletableFuture<Void>!
            return CompletableFuture
                    .completedFuture(null);

        } catch (MessagingException e) {
            log.error("❌ [Thread: {}] Email send " +
                            "failed: {}",
                    Thread.currentThread().getName(),
                    e.getMessage());

            // WHY throw?
            // Consumer catches this!
            // No ack → Kafka retries!

            CompletableFuture<Void> failedFuture =
                    new CompletableFuture<>();
            failedFuture.completeExceptionally(e);
            return failedFuture;
        }


    }

    // ===== ORDER CANCELLED EMAIL =====
    public CompletableFuture<Void> sendOrderCancellation(
            OrderEvent event) {
        try {

            log.info("🧵 [Thread: {}] Sending " +
                            "cancellation email to: {}",
                    Thread.currentThread().getName(),
                    event.getCustomerEmail());

            MimeMessage message =
                    mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(event.getCustomerEmail());
            helper.setSubject(
                    "❌ Order Cancelled - "
                            + event.getOrderId());

            String htmlBody = String.format("""
                            <html>
                            <body style="font-family: Arial;">
                                <h2 style="color: #E63946;">
                                    Order Cancelled
                                </h2>
                                <p>Dear <b>%s</b>,</p>
                                <p>Your order <b>%s</b> has been
                                   cancelled as requested.</p>
                                <p>Amount: ₹%.2f will be refunded
                                   within 3-5 business days.</p>
                                <br/>
                                <p>We hope to serve you again!</p>
                            </body>
                            </html>
                            """,
                    event.getCustomerName(),
                    event.getOrderId(),
                    event.getTotalAmount()
            );

            helper.setText(htmlBody, true);
            mailSender.send(message);

            log.info("✅ [Thread: {}] Cancellation " +
                            "email sent: {}",
                    Thread.currentThread().getName(),
                    event.getCustomerEmail());

            return CompletableFuture
                    .completedFuture(null);

        } catch (MessagingException e) {
            log.error("❌ Email failed: {}",
                    e.getMessage());
            CompletableFuture<Void> failedFuture =
                    new CompletableFuture<>();
            failedFuture.completeExceptionally(e);
            return failedFuture;
        }
    }

    // ===== PAYMENT SUCCESS EMAIL =====
    public CompletableFuture<Void> sendPaymentSuccess(
            PaymentEvent event) {
        try {


            log.info("🧵 [Thread: {}] Sending " +
                            "payment success email to: {}",
                    Thread.currentThread().getName(),
                    event.getCustomerEmail());


            MimeMessage message =
                    mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(event.getCustomerEmail());
            helper.setSubject(
                    "💳 Payment Successful - "
                            + event.getOrderId());

            String htmlBody = String.format("""
                            <html>
                            <body style="font-family: Arial;">
                                <h2 style="color: #2E86AB;">
                                    💳 Payment Successful!
                                </h2>
                                <p>Your payment has been
                                   processed successfully.</p>
                                <p><b>Order ID:</b> %s</p>
                                <p><b>Amount:</b> ₹%.2f</p>
                                <p><b>Payment Method:</b> %s</p>
                                <p><b>Transaction ID:</b> %s</p>
                                <br/>
                                <p>Your order is being
                                   processed!</p>
                            </body>
                            </html>
                            """,
                    event.getOrderId(),
                    event.getAmount(),
                    event.getPaymentMethod(),
                    event.getTransactionId()
            );

            helper.setText(htmlBody, true);
            mailSender.send(message);

            log.info("✅ [Thread: {}] Payment " +
                            "success email sent: {}",
                    Thread.currentThread().getName(),
                    event.getCustomerEmail());

            return CompletableFuture
                    .completedFuture(null);
        } catch (MessagingException e) {
            log.error("❌ Email failed: {}",
                    e.getMessage());
            CompletableFuture<Void> failedFuture =
                    new CompletableFuture<>();
            failedFuture.completeExceptionally(e);
            return failedFuture;
        }
    }

    // ===== PAYMENT FAILED EMAIL =====
    public CompletableFuture<Void> sendPaymentFailure(
            PaymentEvent event) {
        try {


            log.info("🧵 [Thread: {}] Sending " +
                            "payment failure email to: {}",
                    Thread.currentThread().getName(),
                    event.getCustomerEmail());


            MimeMessage message =
                    mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(event.getCustomerEmail());
            helper.setSubject(
                    "⚠️ Payment Failed - "
                            + event.getOrderId());

            String htmlBody = String.format("""
                            <html>
                            <body style="font-family: Arial;">
                                <h2 style="color: #E63946;">
                                    ⚠️ Payment Failed
                                </h2>
                                <p>Unfortunately your payment
                                   could not be processed.</p>
                                <p><b>Order ID:</b> %s</p>
                                <p><b>Amount:</b> ₹%.2f</p>
                                <p><b>Reason:</b> %s</p>
                                <br/>
                                <p>Please try again or use a
                                   different payment method.</p>
                            </body>
                            </html>
                            """,
                    event.getOrderId(),
                    event.getAmount(),
                    event.getFailureReason()
            );

            helper.setText(htmlBody, true);
            mailSender.send(message);

            log.info("✅ [Thread: {}] Payment " +
                            "failure email sent: {}",
                    Thread.currentThread().getName(),
                    event.getCustomerEmail());

            return CompletableFuture
                    .completedFuture(null);

        } catch (MessagingException e) {
            log.error("❌ Email failed: {}",
                    e.getMessage());
            CompletableFuture<Void> failedFuture =
                    new CompletableFuture<>();
            failedFuture.completeExceptionally(e);
            return failedFuture;
        }
    }
}
