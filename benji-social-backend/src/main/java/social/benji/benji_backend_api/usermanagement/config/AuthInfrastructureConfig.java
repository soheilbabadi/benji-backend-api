package social.benji.benji_backend_api.usermanagement.config;

import java.security.SecureRandom;
import java.time.Clock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import social.benji.benji_backend_api.usermanagement.service.MobileNumberNormalizer;

/**
 * Shared authentication infrastructure beans: the wall clock, the secure
 * random source used for OTP codes and refresh tokens, and the mobile number
 * normalizer configured with the deployment's default country code.
 */
@Configuration
public class AuthInfrastructureConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public SecureRandom secureRandom() {
        return new SecureRandom();
    }

    @Bean
    public MobileNumberNormalizer mobileNumberNormalizer(
            @Value("${benji.mobile.default-country-code:98}") String defaultCountryCode) {
        return new MobileNumberNormalizer(defaultCountryCode);
    }
}
