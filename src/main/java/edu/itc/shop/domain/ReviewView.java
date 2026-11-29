package edu.itc.shop.domain;

public record ReviewView(Long id, String author, int stars, String text) {
    public static ReviewView of(Review r) {
        return new ReviewView(r.getId(), r.getAuthor(), r.getStars(), r.getText());
    }
}