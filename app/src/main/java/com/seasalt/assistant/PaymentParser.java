package com.seasalt.assistant;
import java.util.regex.*;
import java.math.BigDecimal;
import java.util.*;
final class PaymentParser {
 static final Map<String,String> SOURCES;
 static {Map<String,String> m=new HashMap<>();m.put("com.tencent.mm","微信支付");m.put("com.eg.android.AlipayGphone","支付宝");m.put("com.icbc","工商银行");m.put("com.chinamworld.main","建设银行");m.put("com.android.bankabc","农业银行");m.put("com.unionpay","云闪付");SOURCES=Collections.unmodifiableMap(m);}
 static final Pattern AMOUNT=Pattern.compile("(?:实付|付款金额|支付金额|消费金额|交易金额|支出金额|支付成功|付款成功|消费成功|消费|扣款|支出)\\s*[：:为]?\\s*(?:人民币|CNY|[¥￥])?\\s*([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]{1,2})?)\\s*(?:元|人民币)?");
 static final Pattern SYMBOL=Pattern.compile("[¥￥]\\s*([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]{1,2})?)");
 static final Pattern MERCHANT=Pattern.compile("(?:商户名称|商户|收款方|收款人|交易对象|商品名称|商品)\\s*[：:]\\s*([^\\n\\r]{1,60})");
 static final Pattern METHOD=Pattern.compile("(?:付款方式|支付方式|扣款账户|支付账户)\\s*[：:]\\s*([^\\n\\r]{1,45})");
 static final class Result { final String platform,method,merchant; final long cents; Result(String p,String m,String h,long a){platform=p;method=m;merchant=h;cents=a;} }
 static Result parse(String pkg,String text){
  String p=SOURCES.get(pkg); if(p==null||text==null)return null;
  if(text.matches("(?s).*(验证码|校验码|动态口令|退款|收款成功|到账|入账|转入|转账|待支付|支付失败|付款失败|取消支付|支付提醒|还款|充值).*"))return null;
  if(!text.matches("(?s).*(支付成功|付款成功|消费成功|支付金额|付款金额|消费金额|支出金额|扣款成功|消费人民币|消费[¥￥]).*"))return null;
  Matcher m=AMOUNT.matcher(text); String raw=m.find()?m.group(1):null;
  if(raw==null){m=SYMBOL.matcher(text);if(m.find())raw=m.group(1);}
  if(raw==null)return null;long cents;try{cents=new BigDecimal(raw.replace(",","")).movePointRight(2).longValueExact();}catch(Exception e){return null;}if(cents<=0||cents>100000000L)return null;
  String method=field(METHOD,text),merchant=field(MERCHANT,text);
  if(method.isEmpty()){if(text.contains("零钱通"))method="零钱通";else if(text.contains("零钱"))method="零钱";else if(text.contains("余额宝"))method="余额宝";else if(text.contains("银行卡"))method="银行卡（具体未知）";}
  return new Result(p,method,merchant,cents);
 }
 static String field(Pattern p,String text){Matcher m=p.matcher(text);return m.find()?m.group(1).trim():"";}
}