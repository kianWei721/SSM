package com.service;

import com.dao.*;
import com.domain.*;
import com.pojo.*;
import com.security.AccountAccess;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class EstateService {
    private static final Set<String> TYPES = Set.of("新房", "二手房", "出租房");
    private final FangyuanDao listings;
    private final YuyueDao appointments;
    private final MyuserDao users;

    public EstateService(FangyuanDao listings, YuyueDao appointments, MyuserDao users) {
        this.listings = listings;
        this.appointments = appointments;
        this.users = users;
    }

    public static Myuser requireActor(Myuser actor) {
        if (actor == null || actor.getUid() == null) throw error(HttpStatus.UNAUTHORIZED, "Login required");
        return actor;
    }

    public boolean canManage(Myuser actor, Fangyuan listing) {
        return actor != null && actor.getUid() != null && (AccountAccess.isAdmin(actor)
            || Objects.equals(actor.getUid(), listing.getFaburenid())
            || Objects.equals(actor.getUid(), listing.getWeituorenid()));
    }

    public Fangyuan find(Integer id) {
        if (id == null) throw error(HttpStatus.BAD_REQUEST, "Listing id required");
        Fangyuan listing = listings.selectByPrimaryKey(id);
        if (listing == null) throw error(HttpStatus.NOT_FOUND, "Listing not found");
        return listing;
    }

    public Fangyuan manageable(Myuser actor, Integer id) {
        requireActor(actor);
        Fangyuan listing = find(id);
        if (!canManage(actor, listing)) throw error(HttpStatus.FORBIDDEN, "Listing access denied");
        return listing;
    }

    public Fangyuan visible(Myuser actor, Integer id) {
        Fangyuan listing = find(id);
        if (!ListingStatus.AVAILABLE.value().equals(listing.getStatus()) && !canManage(actor, listing))
            throw error(HttpStatus.NOT_FOUND, "Listing not found");
        return listing;
    }

    @Transactional
    public Fangyuan publish(Myuser actor, Fangyuan input, String pictures) {
        requireActor(actor);
        validateListing(input);
        Integer agent = input.getWeituorenid() == null ? actor.getUid() : input.getWeituorenid();
        if (!actor.getUid().equals(agent)) {
            Myuser assignee = users.selectByPrimaryKey(agent);
            if (assignee == null || !"经纪人".equals(assignee.getRole()))
                throw error(HttpStatus.BAD_REQUEST, "Invalid assigned agent");
        }
        Fangyuan row = details(input);
        row.setFaburenid(actor.getUid());
        row.setWeituorenid(agent);
        row.setPics(pictures);
        row.setCreatetime(new Date());
        row.setXujiacount(0);
        row.setStatus(actor.getUid().equals(agent) || AccountAccess.isAdmin(actor)
            ? ListingStatus.AVAILABLE.value() : ListingStatus.PENDING.value());
        if (listings.insertSelective(row) != 1) throw conflict();
        return row;
    }

    @Transactional
    public void edit(Myuser actor, Integer id, Fangyuan input, String pictures) {
        lock(id);
        Fangyuan current = manageable(actor, id);
        ListingStatus state = listingState(current);
        if (state == ListingStatus.CLOSED || state == ListingStatus.WITHDRAWN) throw conflict();
        validateListing(input);
        Fangyuan row = details(input);
        row.setFid(id);
        row.setPics(pictures);
        // Neither ownership, status, counters nor timestamps can be mass-assigned.
        if (listings.updateByPrimaryKeySelective(row) != 1) throw conflict();
    }

    @Transactional
    public void transition(Myuser actor, Integer id, ListingStatus next) {
        lock(id);
        Fangyuan current = manageable(actor, id);
        ListingStatus previous = listingState(current);
        if (next == ListingStatus.AVAILABLE && !(AccountAccess.isAdmin(actor)
                || ("经纪人".equals(actor.getRole()) && actor.getUid().equals(current.getWeituorenid()))))
            throw error(HttpStatus.FORBIDDEN, "Approval requires assigned agent or administrator");
        if (next == null || !previous.permits(next)) throw conflict();
        if (listings.transition(id, previous.value(), next.value()) != 1) throw conflict();
    }

    @Transactional
    public void withdrawAll(Myuser actor, Integer[] ids) {
        requireActor(actor);
        if (ids == null || ids.length == 0) throw error(HttpStatus.BAD_REQUEST, "Listing ids required");
        for (Integer id : java.util.Arrays.stream(ids).distinct().sorted().toList()) {
            transition(actor, id, ListingStatus.WITHDRAWN);
        }
    }

    @Transactional
    public Yuyue requestAppointment(Myuser actor, Integer fid, String phone, String message) {
        requireActor(actor);
        lock(fid);
        Fangyuan listing = find(fid);
        if (listingState(listing) != ListingStatus.AVAILABLE) throw conflict();
        if (canManage(actor, listing)) throw error(HttpStatus.BAD_REQUEST, "Cannot book own listing");
        if (phone == null || phone.isBlank() || phone.length() > 30 || (message != null && message.length() > 1000))
            throw error(HttpStatus.BAD_REQUEST, "Invalid appointment details");
        YuyueQuery query = new YuyueQuery();
        query.createCriteria().andUidEqualTo(actor.getUid()).andFidEqualTo(fid).andStatusEqualTo(AppointmentStatus.PENDING.value());
        query.or().andUidEqualTo(actor.getUid()).andFidEqualTo(fid).andStatusIsNull();
        if (appointments.countByExample(query) != 0) throw conflict();
        Yuyue row = new Yuyue();
        row.setUid(actor.getUid()); row.setFid(fid); row.setTel(phone); row.setYmessage(message);
        row.setCreatetime(new Date()); row.setStatus(AppointmentStatus.PENDING.value());
        if (appointments.insertSelective(row) != 1) throw conflict();
        return row;
    }

    public Yuyue appointment(Myuser actor, Integer id) {
        requireActor(actor);
        if (id == null) throw error(HttpStatus.BAD_REQUEST, "Appointment id required");
        Yuyue row = appointments.selectByPrimaryKey(id);
        if (row == null) throw error(HttpStatus.NOT_FOUND, "Appointment not found");
        if (!Objects.equals(actor.getUid(), row.getUid()) && !canManage(actor, find(row.getFid())))
            throw error(HttpStatus.FORBIDDEN, "Appointment access denied");
        return row;
    }

    @Transactional
    public void decide(Myuser actor, Integer id, AppointmentStatus next, String reply) {
        Yuyue row = appointment(actor, id);
        lock(row.getFid());
        Fangyuan listing = find(row.getFid());
        if (next == AppointmentStatus.CANCELLED) {
            if (!Objects.equals(actor.getUid(), row.getUid()) && !AccountAccess.isAdmin(actor))
                throw error(HttpStatus.FORBIDDEN, "Only requester or administrator may cancel");
        } else if (!canManage(actor, listing)) {
            throw error(HttpStatus.FORBIDDEN, "Only listing manager may decide");
        }
        if (next == AppointmentStatus.ACCEPTED && listingState(listing) != ListingStatus.AVAILABLE) throw conflict();
        if (reply != null && reply.length() > 1000) throw error(HttpStatus.BAD_REQUEST, "Reply too long");
        AppointmentStatus previous;
        try { previous = AppointmentStatus.from(row.getStatus()); }
        catch (IllegalArgumentException e) { throw conflict(); }
        if (!previous.permits(next) || appointments.decide(id, next.value(), reply) != 1) throw conflict();
    }

    @Transactional
    public void cancelAll(Myuser actor, Integer[] ids) {
        requireActor(actor);
        if (ids == null || ids.length == 0) throw error(HttpStatus.BAD_REQUEST, "Appointment ids required");
        for (Integer id : java.util.Arrays.stream(ids).distinct().sorted().toList())
            decide(actor, id, AppointmentStatus.CANCELLED, null);
    }

    public List<Fangyuan> myListings(Myuser actor) {
        requireActor(actor);
        FangyuanQuery query = new FangyuanQuery();
        if (!AccountAccess.isAdmin(actor)) {
            query.createCriteria().andFaburenidEqualTo(actor.getUid());
            query.or().andWeituorenidEqualTo(actor.getUid());
        }
        query.setOrderByClause("fid desc");
        query.setPageNo(1); query.setPageSize(100);
        return listings.selectByExample(query);
    }

    public List<Yuyue> managedAppointments(Myuser actor) {
        requireActor(actor);
        return appointments.selectManaged(actor.getUid(), AccountAccess.isAdmin(actor));
    }

    public List<Yuyue> myAppointments(Myuser actor) {
        requireActor(actor);
        YuyueQuery query = new YuyueQuery();
        query.createCriteria().andUidEqualTo(actor.getUid());
        query.setOrderByClause("yid desc");
        query.setPageNo(1); query.setPageSize(100);
        return appointments.selectByExample(query);
    }

    @Transactional
    public void report(Myuser actor, Integer id) {
        requireActor(actor);
        visible(actor, id);
        if (listings.report(id) != 1) throw conflict();
    }

    private void lock(Integer id) {
        if (id == null) throw error(HttpStatus.BAD_REQUEST, "Listing id required");
        if (listings.lockById(id) == null) throw error(HttpStatus.NOT_FOUND, "Listing not found");
    }
    private ListingStatus listingState(Fangyuan listing) {
        try { return ListingStatus.from(listing.getStatus()); }
        catch (IllegalArgumentException e) { throw conflict(); }
    }
    private static void validateListing(Fangyuan input) {
        if (input.getTitle() == null || input.getTitle().isBlank() || input.getTitle().length() > 200
            || input.getType() == null || !TYPES.contains(input.getType())
            || input.getMianji() == null || !Double.isFinite(input.getMianji()) || input.getMianji() <= 0)
            throw error(HttpStatus.BAD_REQUEST, "Invalid listing details");
        BigDecimal price = "出租房".equals(input.getType()) ? input.getRentprice() : input.getSaleprice();
        if (price == null || price.signum() <= 0) throw error(HttpStatus.BAD_REQUEST, "Price must be positive");
    }
    private static Fangyuan details(Fangyuan source) {
        Fangyuan row = new Fangyuan();
        row.setTitle(source.getTitle()); row.setType(source.getType());
        row.setSaleprice(source.getSaleprice()); row.setRentprice(source.getRentprice());
        row.setHuxing(source.getHuxing()); row.setMianji(source.getMianji());
        row.setChaoxiang(source.getChaoxiang()); row.setLouceng(source.getLouceng());
        row.setZhuangxiu(source.getZhuangxiu()); row.setDescription(source.getDescription());
        row.setArea(source.getArea());
        return row;
    }
    private static ResponseStatusException conflict() { return error(HttpStatus.CONFLICT, "Invalid or concurrent state transition"); }
    private static ResponseStatusException error(HttpStatus status, String message) { return new ResponseStatusException(status, message); }
}
