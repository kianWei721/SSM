package com.controller;

import com.domain.*;
import com.pojo.*;
import com.service.EstateService;
import com.dao.FangyuanDao;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class EstateApiController {
    private final EstateService estate;
    private final FangyuanDao listings;
    public EstateApiController(EstateService estate, FangyuanDao listings) { this.estate = estate; this.listings = listings; }

    public record ListingInput(String title, String type, BigDecimal salePrice, BigDecimal rentPrice, Double areaSize,
                               String area, String description, Integer agentId) {
        Fangyuan entity() {
            Fangyuan row = new Fangyuan();
            row.setTitle(title); row.setType(type); row.setSaleprice(salePrice); row.setRentprice(rentPrice);
            row.setMianji(areaSize); row.setArea(area); row.setDescription(description); row.setWeituorenid(agentId);
            return row;
        }
    }
    public record ListingView(Integer id, String title, String type, String status, BigDecimal salePrice,
                              BigDecimal rentPrice, Double areaSize, String area, String description, String pictures, Integer publisherId, Integer agentId) {
        static ListingView of(Fangyuan f) { return new ListingView(f.getFid(), f.getTitle(), f.getType(), f.getStatus(),
            f.getSaleprice(), f.getRentprice(), f.getMianji(), f.getArea(), f.getDescription(), f.getPics(), f.getFaburenid(), f.getWeituorenid()); }
    }
    public record PageResult<T>(List<T> items, int page, int size, int total) {}
    public record AppointmentInput(Integer listingId, String phone, String message) {}
    public record AppointmentView(Integer id, Integer listingId, String status, String message, String reply, Date createdAt, String phone, String listingTitle) {
        static AppointmentView of(Yuyue y) { return new AppointmentView(y.getYid(), y.getFid(),
            y.getStatus() == null ? AppointmentStatus.PENDING.value() : y.getStatus(), y.getYmessage(), y.getReceive(), y.getCreatetime(), y.getTel(), y.getFangyuan() == null ? null : y.getFangyuan().getTitle()); }
    }
    public record ListingTransition(ListingStatus status) {}
    public record AppointmentDecision(AppointmentStatus status, String reply) {}

    @GetMapping("/listings")
    public PageResult<ListingView> listings(@RequestParam(defaultValue="1") int page,
            @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword, @RequestParam(required=false) String type) {
        com.util.Page bounds = new com.util.Page();
        bounds.setCurrentPage(page); bounds.setSize(size);
        FangyuanQuery query = new FangyuanQuery();
        var criteria = query.createCriteria().andStatusEqualTo(ListingStatus.AVAILABLE.value());
        if (keyword != null && !keyword.isBlank()) criteria.andTitleLike("%" + keyword.strip() + "%");
        if (type != null && !type.isBlank()) criteria.andTypeEqualTo(type);
        query.setOrderByClause("fid desc"); query.setPageNo(bounds.getCurrentPage()); query.setPageSize(bounds.getSize());
        return new PageResult<>(listings.selectByExample(query).stream().map(ListingView::of).toList(),
            bounds.getCurrentPage(), bounds.getSize(), listings.countByExample(query));
    }

    @GetMapping("/listings/mine")
    public List<ListingView> myListings(HttpServletRequest request) {
        return estate.myListings(actor(request)).stream().map(ListingView::of).toList();
    }

    @GetMapping("/listings/{id}")
    public ListingView listing(@PathVariable Integer id, HttpServletRequest request) {
        return ListingView.of(estate.visible(actor(request), id));
    }

    // Require a non-simple custom header for browser writes; no cross-origin access is configured.
    @PostMapping(value="/listings", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ListingView publish(@RequestBody ListingInput input, HttpServletRequest request) {
        return ListingView.of(estate.publish(actor(request), input.entity(), null));
    }

    @PutMapping(value="/listings/{id}", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void edit(@PathVariable Integer id, @RequestBody ListingInput input, HttpServletRequest request) {
        estate.edit(actor(request), id, input.entity(), null);
    }

    @PatchMapping(value="/listings/{id}/status", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void transition(@PathVariable Integer id, @RequestBody ListingTransition input, HttpServletRequest request) {
        estate.transition(actor(request), id, input.status());
    }

    @PostMapping(value="/appointments", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentView request(@RequestBody AppointmentInput input, HttpServletRequest request) {
        return AppointmentView.of(estate.requestAppointment(actor(request), input.listingId(), input.phone(), input.message()));
    }

    @GetMapping("/appointments/mine")
    public List<AppointmentView> mine(HttpServletRequest request) {
        return estate.myAppointments(actor(request)).stream().map(AppointmentView::of).toList();
    }

    @GetMapping("/appointments/managed")
    public List<AppointmentView> managed(HttpServletRequest request) {
        return estate.managedAppointments(actor(request)).stream().map(AppointmentView::of).toList();
    }

    @GetMapping("/appointments/{id}")
    public AppointmentView appointment(@PathVariable Integer id, HttpServletRequest request) {
        return AppointmentView.of(estate.appointment(actor(request), id));
    }

    @PatchMapping(value="/appointments/{id}/status", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void decide(@PathVariable Integer id, @RequestBody AppointmentDecision input, HttpServletRequest request) {
        estate.decide(actor(request), id, input.status(), input.reply());
    }

    private Myuser actor(HttpServletRequest request) {
        var session = request.getSession(false);
        return session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
    }
}
