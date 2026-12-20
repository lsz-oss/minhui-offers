package cn.minhui.radar;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
import java.net.URI;
import java.net.http.*;
import java.io.*;
import java.time.Duration;
import java.util.zip.GZIPInputStream;

public final class Collector {
    private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(14)).build();
    static List<JSONObject> collect(String[] f)throws Exception{
        try{return Feeds.parse(f,Feeds.download(f),Feeds.today());}
        catch(IOException ex){
            String msg=String.valueOf(ex.getMessage());
            if(msg.startsWith("HTTP 4")||ex instanceof javax.net.ssl.SSLException)throw ex;
            Thread.sleep(1500);
            HttpRequest req=HttpRequest.newBuilder(URI.create(f[2])).timeout(Duration.ofSeconds(24))
                .header("Accept-Encoding","gzip").header("User-Agent","MinHuiFeed/1.1 (+https://github.com/lsz-oss/minhui-offers)").build();
            HttpResponse<InputStream> res=HTTP.send(req,HttpResponse.BodyHandlers.ofInputStream());
            try(InputStream raw=res.body()){
                if(res.statusCode()!=200)throw new IOException("HTTP "+res.statusCode());
                try(InputStream in=res.headers().firstValue("Content-Encoding").orElse("").equalsIgnoreCase("gzip")?new GZIPInputStream(raw):raw){
                    String body=new String(in.readNBytes(f[0].equals("fjn")?260000:850000),StandardCharsets.UTF_8);
                    return Feeds.parse(f,body,Feeds.today());
                }
            }
        }
    }
    public static void main(String[] args)throws Exception {
        boolean dry=args.length==1&&args[0].equals("--dry-run");
        int limit=dry?10:Integer.parseInt(System.getenv().getOrDefault("PER_SOURCE_LIMIT","25"));
        Path target=Paths.get(dry?"dry-run.json":"offers.json");
        ExecutorService pool=Executors.newFixedThreadPool(3,r->{Thread t=new Thread(r);t.setDaemon(true);return t;});
        Map<String,Future<List<JSONObject>>> pending=new LinkedHashMap<>();
        for(String[] f:Feeds.LIST)pending.put(f[0],pool.submit(()->{
            List<JSONObject> input=collect(f),out=new ArrayList<>();
            Verification.Stats stat=new Verification.Stats();
            for(JSONObject o:input.subList(0,Math.min(limit,input.size()))){
                try{
                    out.add(Verification.verify(o,Verification::fetch,Verification::infer,stat));
                    stat.accepted++;
                }catch(Exception bad){
                    String msg=bad.getClass()==IOException.class?bad.getMessage():bad.getClass().getSimpleName();
                    if(msg==null||!msg.matches("[a-zA-Z0-9 ./_-]{1,50}"))msg=bad.getClass().getSimpleName();
                    System.out.println("reject "+f[0]+" #"+stat.checked+" "+msg);
                }
            }
            System.out.println("stats "+f[0]+" available="+input.size()+" "+stat);
            return out;
        }));
        pool.shutdown();
        JSONObject feeds=new JSONObject();
        JSONArray unavailable=new JSONArray();
        Set<String> seen=new HashSet<>();
        StringBuilder message=new StringBuilder("## 公开来源检查\n\n");
        for(String id:pending.keySet()){
            try{
                List<JSONObject> batch=pending.get(id).get(480,TimeUnit.SECONDS);
                batch.removeIf(o->!seen.add(o.getString("id")));
                if(batch.size()>150)throw new IllegalStateException();
                feeds.put(id,new JSONArray(batch));
                message.append("- ").append(id).append(" · ").append(batch.size()).append(" 条\n");
            }catch(Exception ex){
                pending.get(id).cancel(true);
                unavailable.put(id);
                feeds.put(id,new JSONArray());
                message.append("- ").append(id).append(" · 获取失败，本轮无可推送数据\n");
                Throwable cause=ex instanceof ExecutionException?ex.getCause():ex;
                String error=String.valueOf(cause.getMessage());
                String reason=error.matches("HTTP [0-9]{3}|页面格式变化")?error:cause.getClass().getSimpleName();
                System.out.println("::warning::Source unavailable: "+id+" ("+reason+")");
            }
        }
        pool.shutdownNow();
        System.out.println(message);
        if(System.getenv("GITHUB_STEP_SUMMARY")!=null)
            Files.writeString(Paths.get(System.getenv("GITHUB_STEP_SUMMARY")),message.toString(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        if(feeds.length()==0)throw new IllegalStateException("All sources unavailable. Keeping last successful snapshot.");
        long now=System.currentTimeMillis();
        if(!dry&&Files.isRegularFile(target)){
            JSONObject old=new JSONObject(Files.readString(target));
            long age=now-old.optLong("generated");
            if(old.optInt("contract")==1&&old.optInt("schema")==1&&age>=0&&age<7200000L&&feeds.similar(old.optJSONObject("feeds"))){
                System.out.println("No change. Fresh snapshot retained.");return;
            }
        }
        JSONObject data=new JSONObject().put("schema",1).put("contract",1).put("unavailable",unavailable).put("generated",now).put("feeds",feeds);
        Verification.check(data);
        byte[] raw=data.toString().getBytes(StandardCharsets.UTF_8);
        if(raw.length>700000)throw new IllegalStateException("Snapshot too large");
        Files.write(target,raw);
    }
}
