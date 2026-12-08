package com.twitter.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.twitter.service.LikeService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class LikeViewController {

    private final LikeService likeService;

    @PostMapping("/posts/{id}/like")
    public String like(@PathVariable long id, Authentication authentication, Model model) {
        likeService.like(authentication.getName(), id);
        return renderButton(id, authentication.getName(), model);
    }

    @DeleteMapping("/posts/{id}/like")
    public String unlike(@PathVariable long id, Authentication authentication, Model model) {
        likeService.unlike(authentication.getName(), id);
        return renderButton(id, authentication.getName(), model);
    }

    private String renderButton(long id, String viewer, Model model) {
        model.addAttribute("postId", id);
        model.addAttribute("likeCount", likeService.likeCount(id));
        model.addAttribute("liked", likeService.isLiked(viewer, id));
        return "fragments/posts :: likeButton";
    }
}
