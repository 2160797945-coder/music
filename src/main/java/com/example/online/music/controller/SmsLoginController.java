package com.example.online.music.controller;

import com.example.online.music.service.impl.SmsCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sms-login")
public class SmsLoginController {

    @Autowired
    private SmsCodeService smsCodeService;

    @PostMapping("/send-code")
    public ResponseEntity<String> sendCode(@RequestParam("phoneNumber") String phoneNumber) {
        //校验手机号是否合法,如果不合法,不应该进入发送流程
        if (!smsCodeService.validatePhoneNumber(phoneNumber)) {
            return ResponseEntity.badRequest().body("手机号不合法");
        }

        smsCodeService.sendVerificationCode(phoneNumber);
        return ResponseEntity.ok("验证码已发送");
    }

    @PostMapping("/validate-code")
    public ResponseEntity<String> validateCode(@RequestParam("phoneNumber") String phoneNumber,
                                               @RequestParam("code") String code) {
        boolean isValid = smsCodeService.validateVerificationCode(phoneNumber, code);
        if (isValid) {
            return ResponseEntity.ok("验证码有效");
        } else {
            return ResponseEntity.badRequest().body("验证码无效");
        }
    }
}
