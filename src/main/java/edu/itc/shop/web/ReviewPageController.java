package edu.itc.shop.web;

import edu.itc.shop.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ReviewPageController {
    private final ReviewService service;
    public ReviewPageController(ReviewService service) { this.service = service; }

    @GetMapping("/products/{id}/reviews.html")
    public String page(@PathVariable long id, Model model) {
        model.addAttribute("productId", id);
        model.addAttribute("reviews", service.list(id));
        return "reviews";
    }
}