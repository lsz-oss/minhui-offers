package cn.minhui.radar;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.awt.image.BufferedImage;
import org.json.*;

public class Fixtures {
    static final String URL="https://swt.fujian.gov.cn/notice/a.html";
    static final String TITLE="福建餐饮消费券报名公告";
    static JSONObject source(){
        return new JSONObject().put("src","fj").put("url",URL).put("date","2026-12-15").put("until","2026-12-31")
            .put("area","福建").put("title",TITLE).put("cat","消费券").put("sub","测试");
    }
    static JSONObject test(String name,String body,boolean image,boolean infer)throws Exception{
        String html="<title>"+name+"</title>"+(image?"<meta property='og:image' content='/a.jpg'>":"")+"<article><p>本次活动面向符合要求的福建餐饮消费券用户。</p>"+body+"</article>";
        return Verification.verify(source(),(src,url,img)->{
            if(img){
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                javax.imageio.ImageIO.write(new BufferedImage(320,180,1),"jpeg",bytes);
                return new Verification.Response(url,"image/jpeg",bytes.toByteArray());
            }
            return new Verification.Response(url,"text/html; charset=utf-8",html.getBytes(StandardCharsets.UTF_8));
        },s->infer?new JSONArray("[1]"):new JSONArray(),new Verification.Stats());
    }
    public static void main(String[] args)throws Exception{
        String steps="<ol><li>打开官方平台进入活动页。</li><li>点击报名。</li></ol>";
        JSONObject good=test(TITLE,steps+"<img src='/a.jpg'>",true,false);
        Verification.require(good.getJSONArray("images").length()==1&&good.getJSONArray("steps").length()==2,"activity");
        Verification.require(test(TITLE,"<p>1. 打开平台进入活动页面。</p>",false,false).getJSONArray("images").isEmpty(),"notice");
        for(String u:new String[]{"https://wrong.invalid/a","https://swt.fujian.gov.cn/search?q=123","https://swt.fujian.gov.cn/login","https://swt.fujian.gov.cn/redirect?url=test"})
            Verification.require(!Verification.allowed("fj",u,false),"unsafe path");
        try{test("其他新闻","<ol><li>打开文档查收信息。</li></ol>",false,false);throw new AssertionError("mismatch");}catch(IOException expected){}
        try{test(TITLE,"",false,false);throw new AssertionError("missing steps");}catch(IOException expected){}
        Verification.require(test(TITLE,"<p>前往指定窗口提交活动申请。</p>",false,true).getString("steps_source").equals("inferred"),"grounding");
        for(String html: new String[]{"<title>404 Not Found</title>","<title>"+TITLE+"</title><input type=password>","<link rel=canonical href='https://wrong.invalid/a'>"}){
            try{
                Verification.urlValidator("fj",URL,TITLE,(src,url,img)->new Verification.Response(url,"text/html",html.getBytes(StandardCharsets.UTF_8)));
                throw new AssertionError("interstitial");
            }catch(IOException expected){}
        }
        var doc=org.jsoup.Jsoup.parse("<meta name='twitter:image' content='/a.jpg'><script type='application/ld+json'>{\"image\":{\"url\":\"/b.jpg\"}}</script><article><p><img src='/c.jpg'></p></article>");
        var page=new Verification.Page(URL,doc,doc.selectFirst("article"),1);
        Verification.require(Verification.candidates(page).size()==3,"image priority");
        Verification.require(Verification.imageExtractor("fj",page,(src,url,img)->new Verification.Response(url,"text/html",new byte[]{0})).isEmpty(),"wrong mime");
        good.put("url","https://wrong.invalid/a");
        try{Verification.schemaValidator(good);throw new AssertionError("tampering");}catch(IOException expected){}
        System.out.println("Fixtures passed: activity, notice, invalid URL/title, missing steps, grounded inference.");
    }
}
