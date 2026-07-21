package com.example.online.music.service.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teaopenapi.models.Config;
import com.aliyuncs.exceptions.ClientException;

public class SmsServiceImpl {

    private final String templateCode;
    private final String signName;
    private final Client client;

    public SmsServiceImpl(String accessKeyId, String accessKeySecret, String regionId, String templateCode,
                          String signName) {
        this.templateCode = templateCode;
        this.signName = signName;
        Config config =
                new Config().setAccessKeyId(accessKeyId).setAccessKeySecret(accessKeySecret).setRegionId(regionId);
        try {
            this.client = new Client(config);
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to initialize SMS client", e);
        }
    }

    public void sendSms(String phoneNumber, String code) {
        try {
            SendSmsRequest sendSmsRequest =
                    new SendSmsRequest().setPhoneNumbers(phoneNumber).setSignName(signName).setTemplateCode(templateCode).setTemplateParam("{\"code\":\"" + code + "\"}");
            SendSmsResponse sendSmsResponse = client.sendSms(sendSmsRequest);
            if ("OK".equals(sendSmsResponse.getBody().getCode())) {
                System.out.println("短信发送成功");
            }
            else {
                System.out.println("短信发送失败，错误代码：" + sendSmsResponse.getBody().getCode() + "，错误信息：" + sendSmsResponse.getBody().getMessage());
            }
        }
        catch (TeaException | ClientException e) {
            throw new RuntimeException("Failed to send SMS", e);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
