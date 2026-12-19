package cn.minhui.radar;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

public final class Collector {
    public static void main(String[] args)throws Exception {
        Path target=Paths.get("offers.json");
        ExecutorService pool=Executors.newFixedThreadPool(4);
        Map<String,Future<List<JSONObject>>> pending=new LinkedHashMap<>();
        for(String[] f:Feeds.LIST)pending.put(f[0],pool.submit(()->Feeds.parse(f,Feeds.download(f),Feeds.today())));
        pool.shutdown();
        JSONObject feeds=new JSONObject();
        StringBuilder message=new StringBuilder("## 公开来源检查\n\n");
        for(String id:pending.keySet()){
            try{
                List<JSONObject> batch=pending.get(id).get(30,TimeUnit.SECONDS);
                if(batch.size()>150)throw new IllegalStateException();
                feeds.put(id,new JSONArray(batch));
                message.append("- ").append(id).append(" · ").append(batch.size()).append(" 条\n");
            }catch(Exception ex){
                pending.get(id).cancel(true);
                message.append("- ").append(id).append(" · 获取失败，手机将尝试直连\n");
                System.out.println("::warning::Source unavailable: "+id);
            }
        }
        pool.shutdownNow();
        System.out.println(message);
        if(System.getenv("GITHUB_STEP_SUMMARY")!=null)
            Files.writeString(Paths.get(System.getenv("GITHUB_STEP_SUMMARY")),message.toString(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        if(feeds.length()==0)throw new IllegalStateException("All sources unavailable. Keeping last successful snapshot.");
        long now=System.currentTimeMillis();
        if(Files.isRegularFile(target)){
            JSONObject old=new JSONObject(Files.readString(target));
            long age=now-old.optLong("generated");
            if(old.optInt("schema")==1&&age>=0&&age<7200000L&&feeds.similar(old.optJSONObject("feeds"))){
                System.out.println("No change. Fresh snapshot retained.");return;
            }
        }
        JSONObject data=new JSONObject().put("schema",1).put("generated",now).put("feeds",feeds);
        byte[] raw=data.toString().getBytes(StandardCharsets.UTF_8);
        if(raw.length>700000)throw new IllegalStateException("Snapshot too large");
        Files.write(target,raw);
    }
}
