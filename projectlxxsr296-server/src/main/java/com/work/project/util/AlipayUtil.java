package com.work.project.util;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayConstants;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;

/**
 * 支付宝沙箱支付
 *
 *
 沙箱支付
 账号：tvwjjh4522@sandbox.com
 密码：111111

 * 前端调用方法：
 * const dopay = async (order) => {
 *     try {
 *       const paybody = await request('/basic/alipay', {
 *         ordernum: order.order_num,
 *         ordertotal: order.order_total,
 *       }, 'post');
 *
 *       handlePayForm(paybody);
 *     } catch (error) {
 *       console.error("Error while processing payment:", error);
 *     }
 *   }
 *
 *
 *  const handlePayForm = (payForm) => {
 *     const paymentFormContainer = document.getElementById('paymentFormContainer');
 *     if (paymentFormContainer) {
 *       paymentFormContainer.innerHTML = payForm;
 *       autoSubmitForm();
 *     } else {
 *       console.error("Payment form container not found.");
 *     }
 *   }
 * const autoSubmitForm = () => {
 *     const paymentForm = document.forms[0];
 *     console.log("paymenForm",paymentForm)
 *     if (paymentForm) {
 *       paymentForm.submit();
 *     } else {
 *       console.error("Payment form not found.");
 *     }
 *   }
 *
 */
public class AlipayUtil {

    public static String generatePaymentLink(String outTradeNo, String totalAmount, String subject, String returnUrl) {
        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = "http://localhost:3301/#/payment";
        }

        // 应用ID
        String appId = "9021000133620451";

        // 商户私钥
        String privateKey = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCaE5EqDbsbbbUzvdpg/MB44hD5lT9N7lpm6iFd4m2simBm1g4EcHlTYCbk4pI77O/vZ/dqEoCxNRhtqv6BSdeFSQUmlGnXtFjAtDRRrm9dqGe4G/uS+I12ItFtg1/D5LeUOGLWGdlMuxDMg7uQB1sRQJ8C2eLLoHr6Qm//ux9dWG9Xm1YlSyJ4dJ+zjwB8g2BM80+aMe4tWsmy3JnvfY4s4HlqVQKLsST+K6iRgHLfW1Cqo5D/uYgQ88NKx8bb982agN0rc62GejtgE8yCgylG5zw4cszPbJ2HiENfhQPACqKiTMh8Q8A+I5nnZZyzhOMXaMmvYztwCY3UeuQTp6r9AgMBAAECggEAcofRBH2odD8czxV1W1sGh9Uj4SL8J6XiNVYc73j9JaDHACplyQ8CYOO8ha+WHE2IHWIfHA4c850QR5UwElMdjco1tfPkqZ85yiUqLv2HcwtX7hd+7kUsgoBnRQy/BxLhE6DGd3hHey4i0qOprOqK20w55xin6c2lHJp+Po6ORgfliBlBkzLOhCwHKO4DAMdPCBJQzJgjrSJUTmyY4G/EFT6wxOYHdRMVSbwVX08uqPKpwYn7yjZPDJO3OVzYEM6M6HKyAHm6qBTgrcf1ygYpShkSh/YdelGBZ4GGDATiiftyGtUQit0UFLT36xB/EeCw9jNyFJYNyooVOcKbi2ZQgQKBgQDzJNWuMgsCIZTIfOmswkxku2wnNTAUj5TqrontvCC3z10An83mF93vTeqt5SHwsPGQR2w5JRyVEOumvLp6XGNMAWQizAXqL4GE3dU+r25ktowIhYr2+G77KvTC113G+KzkJL38okAZEspEsFLamlmQ75TNipyXFDjjuTAeYXdfRQKBgQCiOSBeYOiiCWySWPxpksT+TeZ0+bI/J/0PwgAx1snCWWENRu3gARXvZN6h3i7jawxYrMQK66Yrl1wQzJXgvgQiIaiqNoEwnLJVrXqL9uDKHJvgZFnsVCXeGDRWW6j1RoEkFpCw/RvaMizEg8W1nwDjWFbvzgwvG26hIcm+9YwcWQKBgQCTRAYgIbNFMS26WN33gx9eC56wCKj8axKZKenkkgOHEROVYzUEXgRQAvNXK+bor2NALeJAolezebIhJUIVBowl5tnNsaELfIaIAQw9kWfdnCsopinK+CHQAu6IbIUiFFAzRoXD1EnaZeUYwWsNeFszS8jmzUOWxerHEs0wOXxhuQKBgGqS2ygFxG9Hf7N5kIIPMSncpa1tqWOCcudaTWRwtmXe8DqXwYjrTazTeMuguu8fEaJkBfsiqy1yJ8LFlSVr0C1YLYV9f0wfda2B5cNz8mP1fZZidw0ijyokfqXJW+ufYRIDXRVZg2XKlsyXwVi7WAsDq0Gp/SkpfXmQSAkTKfQpAoGBAMNAR9wjaVTuq47pFR6lobrBRnDoJWGCu7UsYbs4RnJ86GzxHTOJGvTEjhwVv4OPYa2rd5w5qN+cFhVuzm1dNi9GpVLBRWFL3QIAn5V6sqn1IkCmjwW5T1vLddgcR6d8kJFVR5z62prjvegPdiH6GUfEkDZ8AW3QP2XGIQ+Gk/E0";

        // 支付宝公钥
        String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAsf6aWF5Ad5WuMg6UNIEx9LtVXA4H7r5yiE1cpOmDmqsRJpk4xKxZET1sx4ckx4/CA429CUkY80db1i6x1IJbrciDByHg6MfgL0Fe6Pimz+9c6o9OXiNNSv+BgrXM6y6mFswQhvWEwb2SH0/UcOW7T7AdVJv10gGb0dkAVuZ11vbQ7rgSCax9XvAq//eQEP8zQk6eTpxo5HKv3sPJ68ZP0kyu0CiuB9yi9y3LLS+jHCZxHk9bUfDUaYDfEl95LLU2qpl9kuQAkKzrE5mhFzPJXq1HNjZAax91RcgXsu9YCWb/HuM3SqaGEA1oesK5lOxOLJLPyjoXNj0flooikJKEGQIDAQAB";

        // 支付宝网关地址（沙箱环境）
        String serverUrl = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";

        // 支付宝公钥，无需修改该值
        String format = "json";
        String charset = AlipayConstants.CHARSET_UTF8;
        String signType = "RSA2";

        // 实例化客户端
        DefaultAlipayClient alipayClient = new DefaultAlipayClient(
                serverUrl, appId, privateKey, format, charset, publicKey, signType);

        // 创建API对应的request类
        AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();

        // 设置支付宝请求参数
        alipayRequest.setReturnUrl(returnUrl); // 同步通知地址

        // 封装请求支付信息
        alipayRequest.setBizContent("{\"out_trade_no\":\"" + outTradeNo + "\","
                + "\"total_amount\":\"" + totalAmount + "\","
                + "\"subject\":\"" + subject + "\","
                + "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}");

        try {
            // 调用SDK生成支付链接
            AlipayTradePagePayResponse alipayResponse = alipayClient.pageExecute(alipayRequest);

            // 获取支付链接
            return alipayResponse.getBody();
        } catch (AlipayApiException e) {
            e.printStackTrace();
            // 在实际应用中应该抛出异常或返回错误信息
            return null;
        }
    }
}
