package com.config;

import com.security.Passwords;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@Profile("demo")
public class DemoData {
    @Bean
    ApplicationRunner seedDemo(JdbcTemplate jdbc, @org.springframework.beans.factory.annotation.Value("${app.storage.root}") String storageRoot) {
        return args -> {
            if (jdbc.queryForObject("SELECT COUNT(*) FROM myuser", Integer.class) > 0) return;
            String hash = new Passwords().encode("EstateDemo123");
            jdbc.update("INSERT INTO myuser(name,login,pwd,role,tel) VALUES(?,?,?,?,?)", "演示管理员", "admin", hash, "管理员", "13800000001");
            jdbc.update("INSERT INTO myuser(name,login,pwd,role,tel) VALUES(?,?,?,?,?)", "演示经纪人", "agent", hash, "经纪人", "13800000002");
            jdbc.update("INSERT INTO myuser(name,login,pwd,role,tel) VALUES(?,?,?,?,?)", "演示客户", "buyer", hash, "普通用户", "13800000003");
            Integer agent = jdbc.queryForObject("SELECT uid FROM myuser WHERE login='agent'", Integer.class);
            Integer buyer = jdbc.queryForObject("SELECT uid FROM myuser WHERE login='buyer'", Integer.class);
            String sql = "INSERT INTO fangyuan(title,type,status,saleprice,rentprice,mianji,area,description,faburenid,weituorenid,createtime,xujiacount) VALUES(?,?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP,0)";
            jdbc.update(sql, "云栖 · 江景三居", "二手房", "未成交", 328, null, 128, "滨江区", "南向通透三居，近轨道交通，适合改善型居住。虚构演示房源。", agent, agent);
            jdbc.update(sql, "西溪 · 林间公寓", "出租房", "未成交", null, 6500, 89, "西湖区", "安静社区，采光充足，配套齐全。虚构演示房源。", agent, agent);
            jdbc.update(sql, "城央 · 天际新居", "新房", "未成交", 265, null, 105, "拱墅区", "现代住宅，开放式客厅与灵活空间。虚构演示房源。", agent, agent);
            jdbc.update(sql, "钱塘 · 阳光两居", "二手房", "委托审核", 198, null, 78, "钱塘区", "委托审核演示房源。", buyer, agent);
            Integer fid = jdbc.queryForObject("SELECT fid FROM fangyuan WHERE title='云栖 · 江景三居'", Integer.class);
            jdbc.update("INSERT INTO yuyue(uid,fid,tel,ymessage,createtime,status) VALUES(?,?,?,?,CURRENT_TIMESTAMP,?)", buyer, fid, "13800000003", "希望周末看房", "申请");
            jdbc.update("INSERT INTO guanzhu(uid,fid) VALUES(?,?)", buyer, fid);
            jdbc.update("INSERT INTO pinglun(fid,uid,content,createtime) VALUES(?,?,?,CURRENT_TIMESTAMP)", fid, buyer, "希望了解小区配套和交通情况。");
            jdbc.update("INSERT INTO baike(title,daan,createtime) VALUES(?,?,CURRENT_TIMESTAMP)", "看房前的准备清单", "先确定预算和区域，准备房源对比表。看房时关注采光、噪音、通风、交通和公共设施。");
            jdbc.update("INSERT INTO baike(title,daan,createtime) VALUES(?,?,CURRENT_TIMESTAMP)", "房源委托与预约流程", "发布房源时可选择委托经纪人。委托审核通过后对外展示；客户提交看房预约，由房源管理者处理。");
            java.nio.file.Path directory = java.nio.file.Path.of(storageRoot).resolve("contracts");
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Files.writeString(directory.resolve("demo-viewing-checklist.txt"),
                "栖境 Estate · 看房记录模板\\n仅为虚构演示资料，不是法律合同。\\n房源：\\n看房日期：\\n现场记录：\\n待确认事项：\\n", java.nio.charset.StandardCharsets.UTF_8);
            jdbc.update("INSERT INTO hetong(title,path) VALUES(?,?)", "看房记录模板（演示资料）", "demo-viewing-checklist.txt");
        };
    }
}
