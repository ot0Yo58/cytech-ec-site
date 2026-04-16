package com.example.cytechec.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.cytechec.dto.ReviewForm;
import com.example.cytechec.entity.Review;
import com.example.cytechec.repository.ReviewRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    /**
     * 口コミ登録
     */
    public Review save(Integer userId, ReviewForm form) {
        Review review = new Review();
        review.setUserId(userId);
        review.setProductId(form.getProductId());
        review.setRating(form.getRating());
        review.setComment(form.getComment());
        review.setDummyUserName(form.getDummyUserName());
        review.setReviewImgPath(form.getReviewImgPath());
        review.setEmail(form.getEmail());

        return reviewRepository.save(review);
    }

    /**
     * 商品ごとの口コミ一覧取得
     */
    public List<Review> findByProductId(Integer productId) {
        return reviewRepository.findByProductId(productId);
    }
}