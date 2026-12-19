package cn.minhui.radar;

import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.parser.Parser;
import org.json.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.*;
import java.net.*;
import java.io.*;

public final class Feeds {
    static final String[][] LIST={
        {"fj","福建省商务厅","https://swt.fujian.gov.cn/xxgk/jgzn/jgcs/fwyfzc/tzgg_459/"},
        {"xm4","厦门市商务局","https://swj.xm.gov.cn/jmzx/tzgg/"},
        {"fjn","福州新闻网","https://news.fznews.com.cn/dsxw/"},
        {"cibn","兴业银行信用卡","https://creditcard.cib.com.cn/promotion/national/"},
        {"abc","中国农业银行","https://www.abchina.com/cn/PersonalServices/ABCPromotion/National/"},
        {"psbc","邮储银行","https://www.psbc.com/cn/grfw/xyk/tyhd/qgthhd/"},
        {"mt6","美团外卖","https://source.meituan.com/food-delivery"},
        {"mt7","美团会员","https://source.meituan.com/meituan-member"},
        {"huo2","活动资讯网 · 第三方","https://www.huodong8.com/feed"},
        {"epic","Epic 国区","https://store-site-backend-static.ak.epicgames.com/freeGamesPromotions?locale=zh-CN&country=CN&allowCountries=CN"},
        {"ith","IT之家","https://www.ithome.com/rss/"}
    };
    static final String[] CITIES={"福州","厦门","泉州","漳州","莆田","三明","南平","龙岩","宁德","平潭"};
    static final Pattern OFFER=Pattern.compile("消费券|代金券|购物券|礼券|优惠券|券包|立减|满减|折扣|返现|直降|限免|免费领|限时免费|喜加一|以旧换新|购车补贴|购车补助|促消费|消费补贴|旅游优惠|门票优惠|免门票|免票|半价|红包|国补|好价|优惠活动|首绑|礼包|[0-9]折起|[0-9]元购|[0-9]元券|[0-9]元起售.*补贴");
    static final Pattern DROP=Pattern.compile("商户报名|商家报名|商户招募|企业申报|公示|征集|名单|采购|遴选|诈骗|反诈|骗局|取消资格|已结束|辟谣|谣言|反补贴|违法|查处");
    static final Pattern DAY=Pattern.compile("(20\\d\\d)[年./-]?(\\d{2})[月./-]?(\\d{2})");
    static LocalDate today(){return LocalDate.now(ZoneId.of("Asia/Shanghai"));}
    static boolean allowed(String src,String url) {
        try {
            URI u=new URI(url);
            if(!"https".equals(u.getScheme())||u.getPort()!=-1||u.getUserInfo()!=null||u.getHost()==null)return false;
            if(src.equals("epic")&&u.getHost().equals("store.epicgames.com"))return true;
            for(String[] f:LIST)if(f[0].equals(src))return new URI(f[2]).getHost().equals(u.getHost());
        }catch(Exception ignored){}
        return false;
    }
    static String download(String[] f)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(f[2]).openConnection();
        c.setConnectTimeout(7500); c.setReadTimeout(9000);
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/126 Mobile Safari/537.36");
        try {
            if(c.getResponseCode()!=200) throw new IOException("HTTP "+c.getResponseCode());
            int left=f[0].equals("fjn")?220000:850000;
            try(InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] b=new byte[8192]; int n;
                while(left>0&&(n=in.read(b,0,Math.min(left,b.length)))>0){out.write(b,0,n);left-=n;}
                return out.toString("UTF-8");
            }
        }finally{c.disconnect();}
    }
    static String cat(String t){
        if(t.matches(".*(消费券|餐饮券).*"))return "消费券";
        if(t.matches(".*(补贴|国补|换新|促消费|购车补助).*"))return "补贴";
        if(t.matches(".*(礼包|礼券|代金券|红包|券包|优惠券|购物券|元券).*"))return "礼券";
        if(t.matches(".*(立减|满减|支付|首绑|返现|天天减|积分抵现).*"))return "支付立减";
        return "折扣福利";
    }
    static List<JSONObject> games(String body,LocalDate day)throws Exception{
        List<JSONObject> result=new ArrayList<>();
        JSONArray list=new JSONObject(body).getJSONObject("data").getJSONObject("Catalog").getJSONObject("searchStore").getJSONArray("elements");
        ZoneId zone=ZoneId.of("Asia/Shanghai");
        for(int i=0;i<list.length();i++){
            JSONObject game=list.getJSONObject(i),promo=game.optJSONObject("promotions");
            if(promo==null||game.getJSONObject("price").getJSONObject("totalPrice").optInt("discountPrice",-1)!=0)continue;
            String slug=game.optString("productSlug","");
            if(!slug.matches("[a-zA-Z0-9_-]+")||slug.equals("null"))continue;
            JSONArray groups=promo.getJSONArray("promotionalOffers");
            for(int j=0;j<groups.length();j++){
                JSONArray offers=groups.getJSONObject(j).getJSONArray("promotionalOffers");
                for(int k=0;k<offers.length();k++){
                    JSONObject offer=offers.getJSONObject(k);
                    ZonedDateTime start=Instant.parse(offer.getString("startDate")).atZone(zone);
                    ZonedDateTime end=Instant.parse(offer.getString("endDate")).minusSeconds(1).atZone(zone);
                    if(start.toLocalDate().isAfter(day)||end.toLocalDate().isBefore(day)||offer.getJSONObject("discountSetting").optInt("discountPercentage",-1)!=0)continue;
                    result.add(new JSONObject().put("src","epic").put("area","全国").put("cat","折扣福利")
                        .put("url","https://store.epicgames.com/zh-CN/p/"+slug).put("title","Epic 限免 · "+game.getString("title"))
                        .put("date",start.toLocalDate().toString()).put("end",end.toLocalDate().toString()).put("limit","领取截止")
                        .put("sub","国区账号 · 北京时间 "+end.format(DateTimeFormatter.ofPattern("MM/dd HH:mm"))+" 前核对价格")
                        .put("desc","可用手机打开 Epic 商城，登录国区账号。确认订单为 0 元再领取。可能为电脑游戏，设备和地区限制以商品页为准。"));
                }
            }
        }
        return result;
    }
    static List<JSONObject> meituan(String id,Document doc,LocalDate day)throws Exception{
        List<JSONObject> result=new ArrayList<>();
        Pattern range=Pattern.compile("(20\\d\\d-\\d\\d-\\d\\d)\\s*至\\s*(20\\d\\d-\\d\\d-\\d\\d)");
        int valid=0;
        for(Element el:doc.select("article.geo-card")){
            Element a=el.selectFirst("h3 a[href]");
            Matcher m=range.matcher(el.select("li").text());
            if(a==null||!m.find()||!allowed(id,a.absUrl("href")))continue;
            valid++;
            String t=a.text(),area=el.select("li:contains(覆盖范围)").text();
            if(m.group(2).compareTo(day.toString())<0||m.group(1).compareTo(day.toString())>0||!area.contains("全国")&&!area.contains("活动页面"))continue;
            if(!t.matches(".*(券|红包|立减|返现|折|惊喜|福利|津贴|天天膨|拼好饭|免单|半价|满减|特价|免费).*"))continue;
            String sub=area.replace("覆盖范围：","");
            if(sub.length()>38)sub=sub.substring(0,38)+"…";
            result.add(new JSONObject().put("src",id).put("area","全国").put("cat",cat(t))
              .put("url",a.absUrl("href")).put("title",t).put("date",m.group(1)).put("end",m.group(2))
              .put("limit","活动截止").put("sub",sub+" · 需核对账号及门店")
              .put("desc","日期来自平台公开活动列表。打开原文确认活动入口及实际范围，再到美团 App 查看本人资格。"));
        }
        if(valid==0)throw new IOException("页面格式变化");
        return result;
    }
    static List<JSONObject> parse(String[] f,String body,LocalDate day)throws Exception{
        String id=f[0]; boolean rss=id.equals("ith")||id.equals("huo2");
        if(id.equals("epic"))return games(body,day);
        Document doc=Jsoup.parse(body,f[2],rss?Parser.xmlParser():Parser.htmlParser());
        if(id.startsWith("mt"))return meituan(id,doc,day);
        List<JSONObject> result=new ArrayList<>(); Set<String> urls=new HashSet<>();
        int valid=0;
        for(Element a:doc.select(rss?"item":"a[href]")){
            String title,url,date;
            if(rss){
                title=a.select("title").text(); url=a.select("link").text();
                try{date=ZonedDateTime.parse(a.select("pubDate").text(), DateTimeFormatter.RFC_1123_DATE_TIME).withZoneSameInstant(ZoneId.of("Asia/Shanghai")).toLocalDate().toString();}
                catch(Exception skip){continue;}
            }else{
                url=a.absUrl("href").replaceFirst("^http:","https:");
                if(!url.endsWith(".html")&&!url.endsWith(".htm")&&!url.endsWith(".shtml"))continue;
                if(id.equals("cibn")&&!url.contains("/national/20"))continue;
                if((id.equals("abc")||id.equals("psbc"))&&!url.startsWith(f[2]))continue;
                title=a.attr("title").trim(); if(title.length()<5)title=a.text();
                String where=id.equals("cibn")?a.parent().text():url;
                Matcher m=DAY.matcher(where); if(!m.find())continue;
                date=m.group(1)+"-"+m.group(2)+"-"+m.group(3);
            }
            if(!allowed(id,url)||!urls.add(url)||title.length()<5)continue;
            LocalDate d;
            try{d=LocalDate.parse(date);}catch(Exception skip){continue;}
            valid++;
            int age=rss?2:id.equals("cibn")?45:id.equals("fjn")?10:32;
            if(d.isBefore(day.minusDays(age))||d.isAfter(day.plusDays(1)))continue;
            boolean bank=id.equals("abc")||id.equals("psbc")||id.equals("cibn");
            title=title.replace("\u200d","").trim();
            if(id.equals("huo2")){
                if(!title.matches(".*(支付宝|微信|京东|美团|淘宝|云闪付|拼多多|抖音|外卖|话费).*")||title.matches(".*(注册|拉新|理财|基金|保险|证券|借|贷|提现|套现|充值|虚拟币|办卡|加群|投资|存款|流量卡|博彩|赌博|邀请|开户|购物卡|话费卡).*"))continue;
                title=title.replaceAll("亲测.*|必中|必得|秒到|稳得|百分百|100%","").trim();
            }
            if(!(OFFER.matcher(title).find()||bank&&title.matches(".*(天天减|积分抵现|支付.*返|满.*减|消费.*赠|优惠|刷卡金).*"))||DROP.matcher(title).find()||title.length()>115)continue;
            String area="全国";
            if(id.equals("fj")||id.equals("fjn"))area="福建";
            if(id.equals("xm4"))area="厦门";
            if(id.equals("fjn"))for(String city:CITIES)if(title.contains(city)){area=city;break;}
            JSONObject item=new JSONObject().put("src",id).put("url",url).put("title",title)
                .put("date",date).put("area",area).put("cat",cat(title)).put("until",d.plusDays(age).toString())
                .put("sub",id.equals("huo2")?"第三方线索 · 地区及资格待核实，请在官方 App 内确认":bank?"银行活动 · 查阅卡种、绑卡及名额要求":"活动时间、适用地区及名额请核对原文");
            result.add(item);
        }
        if(valid==0)throw new IOException("页面格式变化");
        return result;
    }
    static boolean active(JSONObject o, String day){
        return day.compareTo(o.optString("end",o.optString("until","")) )<=0;
    }
    static boolean match(JSONObject o,JSONObject p,String day){
        if(!active(o,day))return false;
        String area=p.optString("area","福建"),region=o.optString("area");
        if(region.equals("全国")){if(!p.optBoolean("national",true))return false;}
        else if(!area.equals("福建")&&(!region.equals("福建")&&!region.equals(area)||area.equals(o.optString("exclude"))))return false;
        String cat=p.optString("cat","全部");
        if(!cat.equals("全部")&&!cat.equals(o.optString("cat")))return false;
        String keys=p.optString("keys","").trim();
        if(keys.isEmpty())return true;
        String source="";
        for(String[] f:LIST)if(f[0].equals(o.optString("src")))source=f[1];
        String text=(o.optString("title")+o.optString("sub")+o.optString("area")+o.optString("cat")+source).toLowerCase(Locale.ROOT);
        for(String k:keys.toLowerCase(Locale.ROOT).split("[\\s,，、]+"))if(!k.isEmpty()&&text.contains(k))return true;
        return false;
    }
}
