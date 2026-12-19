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
        {"ith","IT之家","https://www.ithome.com/rss/"},
        {"ai","AI 个人权益清单","https://github.com/lsz-oss/minhui-offers"},
        {"aiq","量子位","https://www.qbitai.com/feed"},
        {"aip","小众软件","https://www.appinn.com/feed/"},
        {"aigo","9to5Google","https://9to5google.com/feed/"},
        {"aioai","OpenAI 公告","https://openai.com/news/rss.xml"},
        {"air","OpenRouter","https://openrouter.ai/api/v1/models"}
    };
static final String[][] CATALOG={
{"国内","折扣","千问 · HappyWan 限免与创作会员特价","首页曾标创作会员 2.7 折起，需核对当前活动","打开千问首页，查看 HappyWan 活动入口。限免针对指定创作功能，折扣会员仍需付费。未公布统一结束日，若入口已下线请勿按旧价购买。","https://www.qianwen.com/qianwen","2026-12-25","until"},
        {"国内","签到","华为云码道 · 个人版每日领积分","体验版、轻享版每天 50 积分，当日有效","仅限已切换到积分计费的个人版。打开码道右上角「限时福利」，选择「每日领取」。不同套餐额度有差异，未升级的账号可能看不到入口。","https://support.huaweicloud.com/offers-codeartsagent/codeartsagent_offers_0004.html","2026-12-31","end"},
        {"国内","签到","TRAE 中国版 · 免费用户签到","客户端头像菜单内签到，另有每月登录奖励","个人免费用户在客户端点头像，查看「每日签到」。官方当前列出每日 50 积分、每月登录 500 积分，签到属于限时权益。以到账及有效期页面为准。","https://docs.trae.cn/ide_plans-and-billing","2027-01-18","until"},
        {"国内","签到","LiblibAI · 登录领创作积分","每日登录入口标示 20 积分，供图片或视频体验","登录后查看当日实际可领积分。这里只推荐登录权益，无需参加邀请付费会员的活动。不同模型消耗不同。","https://www.liblib.art/","2027-01-18","until"},
        {"国内","试用","阿里云百炼 · 新人模型额度","首次开通并实名，按模型与地域发放","在百炼控制台的免费额度页看余额和有效期。优先开启免费额度用完即停，留意插件和其他收费项目。仅适合想试用 API 的个人。","https://help.aliyun.com/zh/model-studio/new-free-quota","2027-03-19","until"},
        {"国内","试用","火山方舟 · 新用户推理额度","个人实名认证后核对可用模型和试用量","符合条件的新账号可在方舟查看免费推理额度和安心体验模式。仅抵扣指定在线调用，插件、存储等可能另收费，调用前确认计费方式。","https://docs.volcengine.com/docs/ark/free-inference-quota?lang=zh","2027-03-19","until"},
        {"国内","免费版","DeepSeek · 手机端免费对话","问答、写作与推理，使用官方 App","从官方页面获取应用，登录后使用基础对话功能。手机端免费使用与开发者 API 计费分开。","https://download.deepseek.com/app/","2027-03-19","until"},
        {"国内","免费版","Kimi · 个人免费方案","可有限使用对话和 Kimi Work","查看个人方案表中 Free 一栏。免费方案的模型和工作区额度有限，付费加速与 API 另计。","https://www.kimi.com/resources/kimi-k3-1-pro-pricing","2027-03-19","until"},
        {"国内","免费版","腾讯 WorkBuddy · 体验版","个人可试用办公和任务助手","选择免费体验版，按客户端显示的可用模型和积分执行任务。高阶功能可能要求升级。","https://www.codebuddy.cn/docs/workbuddy/Pricing","2027-03-19","until"},
        {"国内","免费模型","智谱 · Flash 模型免费入口","查看 GLM-4.7-Flash 等免费模型的最新状态","在开放平台查找当前明确标为免费的 Flash 型号。需注册，可能要求实名。其他模型、搜索或工具可能另行计费。","https://docs.bigmodel.cn/cn/update/new-releases","2027-03-19","until"},
        {"海外","折扣","Midjourney · 年付省 20%","付费订阅 · 对比连续按月购买的费用","在官网切换年付与月付，核对全年应付总额和自动续费。只有计划长期使用才适合年付。","https://www.midjourney.com/pricing","2027-03-19","until"},
        {"海外","折扣","ElevenLabs · 年付减免两个月费用","指定语音套餐年付优惠，另有免费档","查看年付总价和续费日期。只想体验配音可先使用 Free，注意免费版的使用许可和额度。","https://elevenlabs.io/pricing","2027-03-19","until"},
        {"海外","试用","Runway · 新账号创作点数","免费方案含一次性 125 点，不按月刷新","登录后查看剩余积分及可用模型，生成视频前核对单次扣点。免费版可能限制导出规格。","https://help.runwayml.com/hc/en-us/articles/50404627334547-Free-plan-details","2027-03-19","until"},
        {"海外","试用","Notion AI · 免费方案体验额度","个人工作区也能试用写作、编辑和问答","在 Notion 中发起 AI 请求，收到回复会消耗试用次数。额度用完后继续使用可能需要付费升级。","https://www.notion.com/zh-cn/help/complimentary-ai-responses","2027-03-19","until"},
        {"海外","免费版","Suno · 每日音乐生成额度","免费档每天 50 点，非商业用途","登录后查看当日剩余点数，选择免费档可用的作曲模型。若要商业发布，先核对作品生成时对应的授权。","https://suno.com/pricing","2027-03-19","until"},
        {"海外","免费版","Adobe Firefly · 每日免费生成","体验图片、音频和视频创作","在个人方案中选择 Firefly Free。可用模型和次数有上限，高级功能可能需额外积分。","https://www.adobe.com/products/firefly/features.html","2027-03-19","until"},
        {"海外","免费版","ChatGPT · 个人免费版","文本对话和部分工具，有用量限制","只在官方支持地区使用。查看免费方案可用的对话、文件和图片功能，API 另计费。","https://help.openai.com/en/articles/9275245-chatgpt-free-tier-faq","2027-03-19","until"},
        {"海外","免费版","Claude · 个人免费版","网页、桌面和移动端，分时段限额","在官方支持地区选择个人 Free 方案，核对用量和重置时间。开发接口不包含在个人免费额度中。","https://claude.com/pricing","2027-03-19","until"},
        {"海外","免费版","Gemini · 个人免费档","对话与部分生成工具，按地区开放","使用符合条件的个人 Google 账号。只需基础功能时选择 Free，订阅试用若要求付款方式请核对续费日期。","https://gemini.google/subscriptions/","2027-03-19","until"},
        {"海外","免费版","GitHub Copilot · 个人免费编程助手","个人账号可用，无需学生或企业认证","在个人方案中选择 Free，查看代码补全与 AI 交互用量。组织托管账号可能有额外限制。","https://github.com/features/copilot/plans","2027-03-19","until"},
        {"海外","免费版","Cursor · 免费编程方案","个人用户可体验代码编辑和 AI 代理","选择 Free 查看当前额度。高级模型、额外用量和付费订阅需另外确认。","https://cursor.com/en-US/pricing","2027-03-19","until"},
        {"海外","免费版","Perplexity · 基础搜索","使用标准免费档体验带来源的 AI 搜索","在个人账号查看 Free 或 Standard 的搜索与文件额度。专业搜索及研究模式可能另有限制。","https://www.perplexity.ai/help-center/en/articles/11187416-which-perplexity-subscription-plan-is-right-for-you","2027-03-19","until"},

    };
    static List<JSONObject> catalog(LocalDate day)throws Exception{
        List<JSONObject> out=new ArrayList<>();
        for(String[] row:CATALOG){
            if(day.toString().compareTo(row[6])>0)continue;
            JSONObject o=new JSONObject().put("src","ai").put("area",row[0]).put("cat","AI 福利").put("kind",row[1])
                .put("title",row[2]).put("sub",row[3]).put("desc",row[4]).put("url",row[5])
                .put("date","2026-12-19").put(row[7],row[6]);
            if(row[7].equals("end"))o.put("limit","活动截止");
            out.add(o);
        }
        return out;
    }
    static final Pattern PRODUCT=Pattern.compile("(?i)(\\bAI\\b|AI助手|AI工具|AI编程|AI模型|大模型|智能体|豆包|千问|元宝|智谱|即梦|可灵|通义|文心|讯飞星火|chatgpt|codex|openai|claude|gemini|copilot|perplexity|cursor|midjourney|suno|deepseek|kimi|trae\\b|notebooklm|grok\\b|qwen|chatbot|openrouter|free api|开放API)");
    static final Pattern BENEFIT=Pattern.compile("(?i)(免费|限免|折扣|半价|赠送|送会员|签到领|送积分|[0-9]折|试用|降价|优惠|\\bfree\\b|discount|\\btrial\\b|% off|half price|bonus credits|free tier)");
    static final Pattern RESTRICTED=Pattern.compile("(?i)(学生|在校|教育专属|教师|受邀|邀测|内测|邀请码|邀请制|白名单|抽奖|企业|初创|融资|车主|终止|不再免费|取消免费|停止免费|下架|骗局|泄露|students?|teacher|invitation|invite.only|enterprise|startup|business plan|education|giveaway|ends today|no longer free|ends free|scam)");
    static List<JSONObject> aiNews(String[] f,String body,LocalDate day)throws Exception{
        List<JSONObject> rows=new ArrayList<>();
        Document doc=Jsoup.parse(body,f[2],Parser.xmlParser());
        int valid=0;
        Set<String> urls=new HashSet<>();
        for(Element node:doc.select("item")){
            String t=node.select("title").text().trim(),u=node.select("link").text().trim();
            if(!allowed(f[0],u)||!urls.add(u)||t.isEmpty())continue;
            LocalDate d;
            try{d=ZonedDateTime.parse(node.select("pubDate").text(),DateTimeFormatter.RFC_1123_DATE_TIME).withZoneSameInstant(ZoneId.of("Asia/Shanghai")).toLocalDate();}
            catch(Exception skip){continue;}
            valid++;
            if(d.isBefore(day.minusDays(5))||d.isAfter(day)||t.length()>170||!BENEFIT.matcher(t).find()||RESTRICTED.matcher(t).find())continue;
            if(!PRODUCT.matcher(t).find()&&!f[0].equals("aioai"))continue;
            rows.add(new JSONObject().put("src",f[0]).put("area","待核实").put("cat","AI 福利").put("kind","新线索")
                .put("title",t).put("url",u).put("date",d.toString()).put("until",d.plusDays(5).toString())
                .put("sub","标题匹配 · 个人资格、地区和有效期尚未确认")
                .put("desc","请先阅读报道，再到产品官网核对账号资格、价格和续费条件。此线索不等于可直接领取。"));
        }
        if(valid==0)throw new IOException("页面格式变化");
        return rows;
    }
    static List<JSONObject> freeModels(String body,LocalDate day)throws Exception{
        JSONArray data=new JSONObject(body).getJSONArray("data");
        if(data.length()==0)throw new IOException("模型目录为空");
        List<JSONObject> result=new ArrayList<>();
        for(int i=0;i<data.length();i++){
            JSONObject o=data.getJSONObject(i),price=o.optJSONObject("pricing");
            String id=o.optString("id");
            if(price==null||!id.matches("[a-zA-Z0-9._-]+/[a-zA-Z0-9._-]+:free")||
                price.optDouble("prompt",-1)!=0||price.optDouble("completion",-1)!=0)continue;
            LocalDate d=Instant.ofEpochSecond(o.optLong("created",0)).atZone(ZoneId.of("Asia/Shanghai")).toLocalDate();
            if(d.isAfter(day)||d.isBefore(day.minusDays(30)))continue;
            result.add(new JSONObject().put("src","air").put("area","海外").put("cat","AI 福利").put("kind","免费模型")
                .put("title","OpenRouter · "+id).put("url","https://openrouter.ai/"+id)
                .put("date",d.toString()).put("until",day.plusDays(1).toString())
                .put("sub","近期上架 · 目录标注输入和输出单价为零")
                .put("desc","仅限名称以 :free 结尾的版本。登录后核对供应商和当前费用，再使用聊天或 API。可能限速、排队或下线，其他版本与附加功能可能收费。"));
        }
        result.sort((a,b)->b.optString("date").compareTo(a.optString("date")));
        return result.subList(0,Math.min(8,result.size()));
    }

    static final String[] CITIES={"福州","厦门","泉州","漳州","莆田","三明","南平","龙岩","宁德","平潭"};
    static final Pattern OFFER=Pattern.compile("消费券|代金券|购物券|礼券|优惠券|券包|立减|满减|折扣|返现|直降|限免|免费领|限时免费|喜加一|以旧换新|购车补贴|购车补助|促消费|消费补贴|旅游优惠|门票优惠|免门票|免票|半价|红包|国补|好价|优惠活动|首绑|礼包|[0-9]折起|[0-9]元购|[0-9]元券|[0-9]元起售.*补贴");
    static final Pattern DROP=Pattern.compile("商户报名|商家报名|商户招募|企业申报|公示|征集|名单|采购|遴选|诈骗|反诈|骗局|取消资格|已结束|辟谣|谣言|反补贴|违法|查处");
    static final Pattern DAY=Pattern.compile("(20\\d\\d)[年./-]?(\\d{2})[月./-]?(\\d{2})");
    static LocalDate today(){return LocalDate.now(ZoneId.of("Asia/Shanghai"));}
    static boolean allowed(String src,String url) {
        try {
            URI u=new URI(url);
            if(!"https".equals(u.getScheme())||u.getPort()!=-1||u.getUserInfo()!=null||u.getHost()==null)return false;
            if(src.equals("ai")){for(String[] row:CATALOG)if(row[5].equals(url))return true;return url.equals("https://github.com/lsz-oss/minhui-offers");}
            if(src.equals("air")&&"openrouter.ai".equals(u.getHost()))return true;
            if(src.equals("epic")&&u.getHost().equals("store.epicgames.com"))return true;
            for(String[] f:LIST)if(f[0].equals(src))return new URI(f[2]).getHost().equals(u.getHost());
        }catch(Exception ignored){}
        return false;
    }
    static String download(String[] f)throws Exception{
        if(f[0].equals("ai"))return "";
        HttpURLConnection c=(HttpURLConnection)new URL(f[2]).openConnection();
        c.setConnectTimeout(7500); c.setReadTimeout(9000);
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/126 Mobile Safari/537.36");
        try {
            if(c.getResponseCode()!=200) throw new IOException("HTTP "+c.getResponseCode());
            int left=f[0].equals("fjn")?220000:f[0].equals("air")?4000000:f[0].equals("aioai")?145000:850000;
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
        if(id.equals("ai"))return catalog(day);
        if(id.equals("air"))return freeModels(body,day);
        if(id.startsWith("ai"))return aiNews(f,body,day);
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
        if("AI 福利".equals(o.optString("cat"))){
            if("待核实".equals(region)&&!p.optBoolean("aiLeads",false))return false;
            if("海外".equals(region)&&!p.optBoolean("aiWorld",true))return false;
        }else if(region.equals("全国")){if(!p.optBoolean("national",true))return false;}
        else if(!area.equals("福建")&&(!region.equals("福建")&&!region.equals(area)||area.equals(o.optString("exclude"))))return false;
        String cat=p.optString("cat","全部");
        if(!cat.equals("全部")&&!cat.equals(o.optString("cat")))return false;
        String keys=p.optString("keys","").trim();
        if(keys.isEmpty())return true;
        String source="";
        for(String[] f:LIST)if(f[0].equals(o.optString("src")))source=f[1];
        String text=(o.optString("title")+o.optString("sub")+o.optString("area")+o.optString("cat")+o.optString("kind")+source).toLowerCase(Locale.ROOT);
        for(String k:keys.toLowerCase(Locale.ROOT).split("[\\s,，、]+"))if(!k.isEmpty()&&text.contains(k))return true;
        return false;
    }
}
