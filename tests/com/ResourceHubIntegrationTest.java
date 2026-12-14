package com;

import com.dao.GuanzhuDao;
import com.pojo.GuanzhuQuery;
import com.pojo.Myuser;
import com.service.ResourceHubService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:hub_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.sql.init.mode=always", "spring.sql.init.schema-locations=classpath:demo/schema.sql",
    "app.storage.root=target/hub-test-uploads"
})
class ResourceHubIntegrationTest {
    @Autowired ResourceHubService hub;
    @Autowired JdbcTemplate jdbc;
    @Autowired GuanzhuDao favorites;
    Myuser owner, buyer, other, admin;
    @BeforeEach void setup() {
        for (String table : new String[]{"guanzhu","pinglun","baike","hetong","yuyue","fangyuan","myuser"})
            jdbc.execute("delete from " + table);
        owner = user(1,"经纪人"); buyer = user(2,"普通用户"); other = user(3,"普通用户"); admin = user(4,"管理员");
        jdbc.update("insert into fangyuan(fid,title,status,type,faburenid,weituorenid) values(?,?,?,?,?,?)", 10,"Demo","未成交","二手房",1,1);
    }
    Myuser user(int id, String role) {
        jdbc.update("insert into myuser(uid,name,login,pwd,role) values(?,?,?,?,?)",id,"User "+id,"u"+id,"fixture",role);
        Myuser u = new Myuser(); u.setUid(id); u.setRole(role); return u;
    }
    @Test void favoriteIsIdempotentAndPrivate() {
        hub.favorite(buyer,10); hub.favorite(buyer,10);
        GuanzhuQuery query = new GuanzhuQuery(); query.createCriteria().andUidEqualTo(2).andFidEqualTo(10);
        assertEquals(1, favorites.countByExample(query));
        assertTrue(hub.isFavorite(buyer,10)); assertFalse(hub.isFavorite(other,10));
        hub.unfavorite(other,10); assertTrue(hub.isFavorite(buyer,10));
        hub.unfavorite(buyer,10); assertFalse(hub.isFavorite(buyer,10));
    }
    @Test void commentsAndArticleMutationsRespectRoles() {
        var comment = hub.comment(buyer,10,"Test comment");
        assertNotNull(comment.getPid());
        assertNull(hub.comments(null,10).get(0).getMyuser().getPwd());
        assertThrows(ResponseStatusException.class, () -> hub.deleteComment(other,comment.getPid()));
        hub.deleteComment(admin,comment.getPid());
        assertTrue(hub.comments(null,10).isEmpty());
        assertThrows(ResponseStatusException.class, () -> hub.saveArticle(buyer,null,"Title","Body"));
        var article = hub.saveArticle(admin,null,"Title","Body");
        assertNotNull(article.getBid());
        hub.saveArticle(admin,article.getBid(),"Edited","Body");
        assertEquals("Edited",hub.articles().get(0).getTitle());
    }
    @Test void templateAccessRequiresLoginAndAdminWrites() {
        assertThrows(ResponseStatusException.class, () -> hub.templates(null));
        assertThrows(ResponseStatusException.class, () -> hub.uploadTemplate(buyer,"Demo",null));
        assertThrows(ResponseStatusException.class, () -> hub.download(buyer,123));
    }
}
