package edu.itc.shop.service;

import edu.itc.shop.domain.*;
import edu.itc.shop.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewService {
    private final ReviewRepository reviews;
    private final ProductRepository products;

    public ReviewService(ReviewRepository reviews, ProductRepository products) {
        this.reviews = reviews; this.products = products;
    }

    public ReviewView add(String author, ReviewRequest r) {
        if (!products.existsById(r.productId())) throw new ProductNotFoundException(r.productId());
        return ReviewView.of(reviews.save(new Review(r.productId(), author, r.stars(), r.text())));
    }

    @Transactional(readOnly = true)
    public List<ReviewView> list(long productId) {
        if (!products.existsById(productId)) throw new ProductNotFoundException(productId);
        return reviews.findByProductIdOrderByIdAsc(productId).stream().map(ReviewView::of).toList();
    }
}