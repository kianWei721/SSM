package com.service;

import com.dao.*;
import com.pojo.*;
import com.domain.ListingStatus;
import com.security.AccountAccess;
import java.util.Date;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResourceHubService {
    private final EstateService estate;
    private final FangyuanDao listings;
    private final GuanzhuDao favorites;
    private final PinglunDao comments;
    private final BaikeDao articles;
    private final HetongDao templates;
    private final FileStorage storage;

    public ResourceHubService(EstateService estate, FangyuanDao listings, GuanzhuDao favorites,
            PinglunDao comments, BaikeDao articles, HetongDao templates, FileStorage storage) {
        this.estate = estate; this.listings = listings; this.favorites = favorites; this.comments = comments;
        this.articles = articles; this.templates = templates; this.storage = storage;
    }

    @Transactional
    public void favorite(Myuser actor, Integer listingId) {
        EstateService.requireActor(actor);
        if (listingId == null || listings.lockById(listingId) == null) throw notFound();
        Fangyuan listing = estate.visible(actor, listingId);
        if (!ListingStatus.AVAILABLE.value().equals(listing.getStatus())) throw conflict();
        GuanzhuQuery query = favoriteQuery(actor.getUid(), listingId);
        if (favorites.countByExample(query) != 0) return;
        Guanzhu row = new Guanzhu(); row.setUid(actor.getUid()); row.setFid(listingId);
        if (favorites.insertSelective(row) != 1) throw conflict();
    }

    @Transactional
    public void unfavorite(Myuser actor, Integer listingId) {
        EstateService.requireActor(actor);
        if (listingId == null) throw invalid("Listing id required");
        favorites.deleteByExample(favoriteQuery(actor.getUid(), listingId));
    }

    @Transactional
    public void removeFavoriteById(Myuser actor, Integer gid) {
        EstateService.requireActor(actor);
        if (gid == null) throw invalid("Favorite id required");
        GuanzhuQuery query = new GuanzhuQuery();
        query.createCriteria().andGidEqualTo(gid).andUidEqualTo(actor.getUid());
        favorites.deleteByExample(query);
    }

    public List<Fangyuan> favorites(Myuser actor) {
        EstateService.requireActor(actor);
        GuanzhuQuery query = new GuanzhuQuery();
        query.createCriteria().andUidEqualTo(actor.getUid());
        query.setOrderByClause("gid desc"); query.setPageNo(1); query.setPageSize(100);
        return favorites.selectByExample(query).stream().map(Guanzhu::getFangyuan)
            .filter(java.util.Objects::nonNull)
            .filter(f -> ListingStatus.AVAILABLE.value().equals(f.getStatus()) || estate.canManage(actor, f))
            .toList();
    }

    public boolean isFavorite(Myuser actor, Integer fid) {
        EstateService.requireActor(actor);
        if (fid == null) throw invalid("Listing id required");
        return favorites.countByExample(favoriteQuery(actor.getUid(), fid)) != 0;
    }

    public List<Pinglun> comments(Myuser actor, Integer fid) {
        estate.visible(actor, fid);
        PinglunQuery query = new PinglunQuery();
        query.createCriteria().andFidEqualTo(fid);
        query.setOrderByClause("pid desc"); query.setPageNo(1); query.setPageSize(100);
        return comments.selectByExample(query);
    }

    @Transactional
    public Pinglun comment(Myuser actor, Integer fid, String content) {
        EstateService.requireActor(actor);
        if (fid == null || listings.lockById(fid) == null) throw notFound();
        Fangyuan listing = estate.visible(actor, fid);
        if (!ListingStatus.AVAILABLE.value().equals(listing.getStatus())) throw conflict();
        Pinglun row = new Pinglun();
        row.setUid(actor.getUid()); row.setFid(fid); row.setContent(text(content, 1000));
        row.setCreatetime(new Date());
        if (comments.insertSelective(row) != 1) throw conflict();
        return row;
    }

    @Transactional
    public void deleteComment(Myuser actor, Integer pid) {
        EstateService.requireActor(actor);
        if (pid == null) throw invalid("Comment id required");
        Pinglun row = comments.selectByPrimaryKey(pid);
        if (row == null) throw notFound();
        if (!AccountAccess.isAdmin(actor) && !actor.getUid().equals(row.getUid())) throw forbidden();
        PinglunQuery query = new PinglunQuery();
        var criteria = query.createCriteria().andPidEqualTo(pid);
        if (!AccountAccess.isAdmin(actor)) criteria.andUidEqualTo(actor.getUid());
        if (comments.deleteByExample(query) != 1) throw conflict();
    }

    public List<Baike> articles() {
        BaikeQuery query = new BaikeQuery(); query.setOrderByClause("bid desc");
        query.setPageNo(1); query.setPageSize(100); return articles.selectByExample(query);
    }

    @Transactional
    public Baike saveArticle(Myuser actor, Integer id, String title, String content) {
        AccountService.requireAdmin(actor);
        Baike row = new Baike(); row.setTitle(text(title, 200)); row.setDaan(text(content, 4000));
        if (id == null) {
            row.setCreatetime(new Date());
            if (articles.insertSelective(row) != 1) throw conflict();
        } else {
            row.setBid(id);
            if (articles.updateByPrimaryKeySelective(row) != 1) throw notFound();
        }
        return row;
    }

    @Transactional
    public void deleteArticle(Myuser actor, Integer id) {
        AccountService.requireAdmin(actor);
        if (id == null || articles.deleteByPrimaryKey(id) != 1) throw notFound();
    }

    public List<Hetong> templates(Myuser actor) {
        EstateService.requireActor(actor);
        HetongQuery query = new HetongQuery(); query.setOrderByClause("hid desc");
        query.setPageNo(1); query.setPageSize(100); return templates.selectByExample(query);
    }

    public Resource download(Myuser actor, Integer id) {
        EstateService.requireActor(actor);
        Hetong row = id == null ? null : templates.selectByPrimaryKey(id);
        if (row == null || row.getPath() == null) throw notFound();
        return storage.readContract(row.getPath());
    }

    @Transactional
    public Hetong uploadTemplate(Myuser actor, String title, MultipartFile file) {
        AccountService.requireAdmin(actor);
        Hetong row = new Hetong(); row.setTitle(text(title, 200));
        if (file == null || file.isEmpty()) throw invalid("Template file required");
        row.setPath(storage.storeContract(file));
        if (templates.insertSelective(row) != 1) throw conflict();
        return row;
    }

    @Transactional
    public void deleteTemplate(Myuser actor, Integer id) {
        AccountService.requireAdmin(actor);
        // Remove metadata only. Physical-file retention/cleanup is a separate operation.
        if (id == null || templates.deleteByPrimaryKey(id) != 1) throw notFound();
    }

    private GuanzhuQuery favoriteQuery(Integer uid, Integer fid) {
        GuanzhuQuery query = new GuanzhuQuery(); query.createCriteria().andUidEqualTo(uid).andFidEqualTo(fid); return query;
    }
    private static String text(String value, int max) {
        if (value == null || value.isBlank() || value.length() > max) throw invalid("Invalid text length");
        return value.strip();
    }
    private static ResponseStatusException invalid(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND); }
    private static ResponseStatusException forbidden() { return new ResponseStatusException(HttpStatus.FORBIDDEN); }
    private static ResponseStatusException conflict() { return new ResponseStatusException(HttpStatus.CONFLICT); }
}
