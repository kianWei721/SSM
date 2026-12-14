package com;

import com.dao.MyuserDao;
import com.pojo.MyuserQuery;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:estate;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "app.storage.root=target/test-uploads"
})
class BootContextTest {
    @Autowired MyuserDao users;
    @Autowired JdbcTemplate jdbc;

    @Test void loadsMapperAndQueriesFixture() {
        jdbc.execute("create table if not exists myuser (uid int primary key, name varchar(100), sex varchar(10), tel varchar(30), pic varchar(255), login varchar(100), pwd varchar(255), role varchar(30))");
        jdbc.update("delete from myuser");
        jdbc.update("insert into myuser(uid,login,role) values (?,?,?)", 1, "fixture", "普通用户");
        MyuserQuery query = new MyuserQuery();
        query.createCriteria().andLoginEqualTo("fixture");
        assertEquals(1, users.countByExample(query));
        assertEquals(1, users.selectByExample(query).get(0).getUid());
    }
}
