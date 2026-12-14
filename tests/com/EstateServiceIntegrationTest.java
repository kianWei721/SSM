package com;

import com.dao.*;
import com.domain.*;
import com.pojo.*;
import com.service.EstateService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:estate_domain;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=", "app.storage.root=target/test-uploads"
})
class EstateServiceIntegrationTest {
    @Autowired EstateService estate;
    @Autowired JdbcTemplate jdbc;
    @Autowired FangyuanDao listings;
    @Autowired YuyueDao appointments;
    Myuser owner, agent, customer, other;

    @BeforeEach void setup() {
        jdbc.execute("create table if not exists myuser(uid int primary key, name varchar(100), sex varchar(10), tel varchar(30), pic varchar(255), login varchar(100), pwd varchar(255), role varchar(30))");
        jdbc.execute("create table if not exists fangyuan(fid int auto_increment primary key, title varchar(200), saleprice decimal(18,2), rentprice decimal(18,2), huxing varchar(50), mianji double, chaoxiang varchar(50), louceng varchar(50), zhuangxiu varchar(50), type varchar(30), status varchar(30), faburenid int, weituorenid int, createtime timestamp, description varchar(2000), xujiacount int, pics varchar(1000), area varchar(100))");
        jdbc.execute("create table if not exists yuyue(yid int auto_increment primary key, uid int, tel varchar(30), fid int, ymessage varchar(1000), createtime timestamp, receive varchar(1000), receivetime timestamp, status varchar(30))");
        jdbc.update("delete from yuyue"); jdbc.update("delete from fangyuan"); jdbc.update("delete from myuser");
        owner = user(1, "普通用户"); agent = user(2, "经纪人"); customer = user(3, "普通用户"); other = user(4, "普通用户");
    }
    Myuser user(int id, String role) {
        jdbc.update("insert into myuser(uid,role,pwd) values (?,?,?)", id, role, "not-for-response");
        Myuser u = new Myuser(); u.setUid(id); u.setRole(role); return u;
    }
    Fangyuan input(Integer agentId) {
        Fangyuan f = new Fangyuan(); f.setTitle("Sample listing"); f.setType("二手房");
        f.setMianji(80.0); f.setSaleprice(BigDecimal.valueOf(100)); f.setWeituorenid(agentId);
        f.setStatus("已成交"); f.setFaburenid(999); return f;
    }
    @Test void delegationAndStateTransitionsAreAuthorized() {
        Fangyuan f = estate.publish(owner, input(2), null);
        assertNotNull(f.getFid()); assertEquals(1, f.getFaburenid());
        assertEquals("委托审核", f.getStatus());
        assertThrows(ResponseStatusException.class, () -> estate.visible(other, f.getFid()));
        assertThrows(ResponseStatusException.class, () -> estate.transition(owner, f.getFid(), ListingStatus.AVAILABLE));
        estate.transition(agent, f.getFid(), ListingStatus.AVAILABLE);
        assertEquals("未成交", estate.visible(null, f.getFid()).getStatus());
        assertNull(listings.selectByPrimaryKey(f.getFid()).getFaburen().getPwd());
        assertThrows(ResponseStatusException.class, () -> estate.transition(other, f.getFid(), ListingStatus.CLOSED));
        estate.transition(owner, f.getFid(), ListingStatus.CLOSED);
        assertThrows(ResponseStatusException.class, () -> estate.transition(owner, f.getFid(), ListingStatus.AVAILABLE));
    }
    @Test void appointmentIdentityAndDuplicateRequestAreProtected() {
        Fangyuan f = estate.publish(owner, input(null), null);
        Yuyue a = estate.requestAppointment(customer, f.getFid(), "13800000000", "visit");
        assertNotNull(a.getYid()); assertEquals(customer.getUid(), a.getUid());
        assertThrows(ResponseStatusException.class, () -> estate.requestAppointment(customer, f.getFid(), "13800000000", "again"));
        assertThrows(ResponseStatusException.class, () -> estate.appointment(other, a.getYid()));
        assertThrows(ResponseStatusException.class, () -> estate.decide(customer, a.getYid(), AppointmentStatus.ACCEPTED, null));
        estate.decide(owner, a.getYid(), AppointmentStatus.ACCEPTED, "OK");
        assertEquals("同意", appointments.selectByPrimaryKey(a.getYid()).getStatus());
        assertThrows(ResponseStatusException.class, () -> estate.decide(owner, a.getYid(), AppointmentStatus.REJECTED, null));
    }
    @Test void withdrawRetainsHistoryAndPreventsNewBookings() {
        Fangyuan f = estate.publish(owner, input(null), null);
        Yuyue a = estate.requestAppointment(customer, f.getFid(), "123456789", null);
        estate.withdrawAll(owner, new Integer[]{f.getFid()});
        assertEquals("已下架", listings.selectByPrimaryKey(f.getFid()).getStatus());
        assertThrows(ResponseStatusException.class, () -> estate.requestAppointment(other, f.getFid(), "123456789", null));
        assertThrows(ResponseStatusException.class, () -> estate.decide(owner, a.getYid(), AppointmentStatus.ACCEPTED, null));
        estate.decide(customer, a.getYid(), AppointmentStatus.CANCELLED, null);
        assertEquals("已取消", appointments.selectByPrimaryKey(a.getYid()).getStatus());
    }
}
