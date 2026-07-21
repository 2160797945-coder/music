package com.example.online.music.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class SmsCodeService {

    private static final String PREFIX = "aliyun:smsCode:";
    private static final int EXPIRE_TIME = 5 * 60; // 验证码过期时间，单位秒

    private final SmsServiceImpl smsService;
    private final RedisTemplate<String, String> redisTemplate;

    @Autowired
    public SmsCodeService(SmsServiceImpl smsService, RedisTemplate<String, String> redisTemplate) {
        this.smsService = smsService;
        this.redisTemplate = redisTemplate;
    }

    public void sendVerificationCode(String phoneNumber) {
        String code = generateRandomCode();
        redisTemplate.opsForValue().set(PREFIX + phoneNumber, code, EXPIRE_TIME, TimeUnit.SECONDS);
        smsService.sendSms(phoneNumber, code);
    }

    public boolean validateVerificationCode(String phoneNumber, String code) {
        String storedCode = redisTemplate.opsForValue().get(PREFIX + phoneNumber);
        if (storedCode != null && storedCode.equals(code)) {
            redisTemplate.delete(PREFIX + phoneNumber);
            return true;
        }
        return false;
    }

    private String generateRandomCode() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    public boolean validatePhoneNumber(String phoneNumber) {
        //使用正则表达式来进行手机号码的校验
        return phoneNumber.matches("^1[3-9]\\d{9}$");
    }
}
