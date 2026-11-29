package edu.itc.shop.web;

import edu.itc.shop.domain.*;
import edu.itc.shop.service.ReviewService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class ReviewController {
    private final ReviewService service;
    public ReviewController(ReviewService service) { this.service = service; }

    @PostMapping("/api/reviews")
    public ResponseEntity<ReviewView> create(Authentication auth, @Valid @RequestBody ReviewRequest req) {
        ReviewView v = service.add(auth.getName(), req);
        return ResponseEntity.created(URI.create("/api/products/" + req.productId() + "/reviews")).body(v);
    }

    @GetMapping("/api/products/{id}/reviews")
    public List<ReviewView> list(@PathVariable @Positive long id) {
        return service.list(id);
    }
}