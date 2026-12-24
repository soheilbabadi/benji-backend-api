package social.benji.benji_backend_api.lostfound.service.payment;

import social.benji.benji_backend_api.payment.service.event.PaymentSucceededEvent;

public interface LostPaymentEventContract {
    void onPaymentSucceeded(PaymentSucceededEvent event);
}
