package com.example.BusCompany.service;

import com.example.BusCompany.entity.OtpEntity;
import com.example.BusCompany.repository.OtpRepository;
import com.vonage.client.VonageClient;
import com.vonage.client.sms.MessageStatus;
import com.vonage.client.sms.SmsSubmissionResponse;
import com.vonage.client.sms.messages.TextMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {
    private final OtpRepository otpRepository;

    @Value("${vonage.api-key}")
    private String vonageApiKey;

    @Value("${vonage.api-secret}")
    private String vonageApiSecret;

    @Value("${vonage.from}")
    private String vonageFrom;
    public void sendOtp(String phone)
    {
        String code=generateOtpCode();
        VonageClient client=    VonageClient.builder().apiKey(vonageApiKey).apiSecret(vonageApiSecret).build();
        TextMessage message=new TextMessage(vonageFrom,phone,"Your OTP code is: "+code+ " Don't reveal it to anyone.");
        SmsSubmissionResponse response= client.getSmsClient().submitMessage(message);
        if (response.getMessages().get(0).getStatus() != MessageStatus.OK) {
            throw new RuntimeException("Failed to send SMS: " + response.getMessages().get(0).getErrorText());
        }
        Optional<OtpEntity> existing=otpRepository.findByPhone(phone);
        OtpEntity otp=existing.orElseGet(OtpEntity::new);
        otp.setPhone(phone);
        otp.setCode(code);
        otp.setCreateAt(LocalDateTime.now());
        otpRepository.save(otp);
    }
    public boolean verifyOtp(String phone,String code)
    {
        return otpRepository.findByPhone(phone).filter(o -> o.getCode().equals(code) && o.getCreateAt().plusMinutes(5).isAfter(LocalDateTime.now())).isPresent();
    }


    private String generateOtpCode()
    {
        return String.valueOf(100000+ new Random().nextInt(900000));

    }
}
