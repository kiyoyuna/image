package com.work.project.util;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.exceptions.ServerException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;

import java.util.Random;

public class AliCms {
    public static String sendSMS(String phone) {
        // 设置访问密钥和访问密钥的密钥
        String accessKeyId = "ALI_ACCESS_KEY_ID";
        String accessKeySecret = "ALI_ACCESS_KEY_SECRET";

        // 创建 DefaultAcsClient 实例并配置
        DefaultProfile profile = DefaultProfile.getProfile("default", accessKeyId, accessKeySecret);
        IAcsClient client = new DefaultAcsClient(profile);

        // 生成随机验证码
        String code = generateRandomCode(6); // 生成6位随机验证码

        // 构造请求对象
        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(phone);
        request.setSignName("家居商城");
        request.setTemplateCode("SMS_192541688");
        request.setTemplateParam("{\"code\":\"" + code + "\"}");

        try {
            // 发送短信
            SendSmsResponse response = client.getAcsResponse(request);
            System.out.println("验证码发送成功，RequestId: " + response.getRequestId());
            return code; // 返回生成的验证码
        } catch (ServerException e) {
            System.out.println("服务器异常：" + e.getMessage());
        } catch (ClientException e) {
            System.out.println("客户端异常：" + e.getErrCode() + "-" + e.getErrMsg());
        }

        return null; // 发送失败，返回 null
    }

    // 生成指定长度的随机验证码
    private static String generateRandomCode(int length) {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10)); // 生成0到9之间的随机数字
        }
        return sb.toString();
    }
}
