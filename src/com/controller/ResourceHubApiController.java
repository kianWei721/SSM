package com.controller;

import com.pojo.*;
import com.service.ResourceHubService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ResourceHubApiController {
    private final ResourceHubService hub;
    public ResourceHubApiController(ResourceHubService hub) { this.hub = hub; }
    public record CommentInput(String content) {}
    public record CommentView(Integer id, Integer authorId, String author, String content, Date createdAt) {
        static CommentView of(Pinglun row) {
            return new CommentView(row.getPid(), row.getUid(), row.getMyuser() == null ? null : row.getMyuser().getName(), row.getContent(), row.getCreatetime());
        }
    }
    public record ArticleInput(String title, String content) {}
    public record ArticleView(Integer id, String title, String content, Date createdAt) {
        static ArticleView of(Baike row) { return new ArticleView(row.getBid(), row.getTitle(), row.getDaan(), row.getCreatetime()); }
    }
    public record TemplateView(Integer id, String title) {
        static TemplateView of(Hetong row) { return new TemplateView(row.getHid(), row.getTitle()); }
    }

    @GetMapping("/favorites")
    public List<EstateApiController.ListingView> favorites(HttpServletRequest request) {
        return hub.favorites(actor(request)).stream().map(EstateApiController.ListingView::of).toList();
    }
    @GetMapping("/favorites/{fid}")
    public Map<String,Boolean> favoriteState(@PathVariable Integer fid, HttpServletRequest request) {
        return Map.of("saved", hub.isFavorite(actor(request), fid));
    }
    @PutMapping(value="/favorites/{fid}", headers="X-Estate-Request=1")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void favorite(@PathVariable Integer fid, HttpServletRequest request) { hub.favorite(actor(request), fid); }
    @DeleteMapping(value="/favorites/{fid}", headers="X-Estate-Request=1")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfavorite(@PathVariable Integer fid, HttpServletRequest request) { hub.unfavorite(actor(request), fid); }

    @GetMapping("/listings/{fid}/comments")
    public List<CommentView> comments(@PathVariable Integer fid, HttpServletRequest request) {
        return hub.comments(actor(request), fid).stream().map(CommentView::of).toList();
    }
    @PostMapping(value="/listings/{fid}/comments", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentView comment(@PathVariable Integer fid, @RequestBody CommentInput input, HttpServletRequest request) {
        return CommentView.of(hub.comment(actor(request), fid, input.content()));
    }
    @DeleteMapping(value="/comments/{id}", headers="X-Estate-Request=1")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Integer id, HttpServletRequest request) { hub.deleteComment(actor(request), id); }

    @GetMapping("/articles")
    public List<ArticleView> articles() { return hub.articles().stream().map(ArticleView::of).toList(); }
    @PostMapping(value="/articles", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleView createArticle(@RequestBody ArticleInput input, HttpServletRequest request) {
        return ArticleView.of(hub.saveArticle(actor(request), null, input.title(), input.content()));
    }
    @PutMapping(value="/articles/{id}", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editArticle(@PathVariable Integer id, @RequestBody ArticleInput input, HttpServletRequest request) {
        hub.saveArticle(actor(request), id, input.title(), input.content());
    }
    @DeleteMapping(value="/articles/{id}", headers="X-Estate-Request=1")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArticle(@PathVariable Integer id, HttpServletRequest request) { hub.deleteArticle(actor(request), id); }

    @GetMapping("/templates")
    public List<TemplateView> templates(HttpServletRequest request) {
        return hub.templates(actor(request)).stream().map(TemplateView::of).toList();
    }
    @GetMapping("/templates/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Integer id, HttpServletRequest request) {
        Resource resource = hub.download(actor(request), id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header("X-Content-Type-Options", "nosniff")
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename(resource.getFilename(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
            .body(resource);
    }
    @PostMapping(value="/templates", headers="X-Estate-Request=1", consumes="multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public TemplateView upload(@RequestParam String title, @RequestParam MultipartFile file, HttpServletRequest request) {
        return TemplateView.of(hub.uploadTemplate(actor(request), title, file));
    }
    @DeleteMapping(value="/templates/{id}", headers="X-Estate-Request=1")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTemplate(@PathVariable Integer id, HttpServletRequest request) { hub.deleteTemplate(actor(request), id); }
    private Myuser actor(HttpServletRequest request) {
        var session = request.getSession(false);
        return session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
    }
}
