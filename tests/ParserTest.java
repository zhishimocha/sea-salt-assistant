package com.seasalt.assistant;
public class ParserTest {public static void main(String[] args){
 var p=PaymentParser.parse("com.eg.android.AlipayGphone","支付成功 ￥6.90\n商户：超市\n付款方式：余额");if(p==null||p.cents!=690||!p.method.equals("余额"))throw new AssertionError("payment");
 if(PaymentParser.parse("com.tencent.mm","退款成功 ￥6.90")!=null)throw new AssertionError("refund");
 if(PaymentParser.parse("com.other","支付成功 ￥6.90")!=null)throw new AssertionError("allowlist");
 if(PaymentParser.parse("com.tencent.mm","支付验证码 123456")!=null)throw new AssertionError("OTP");
 System.out.println("4 parser smoke tests passed");}}