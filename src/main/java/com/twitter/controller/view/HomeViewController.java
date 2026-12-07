package com.twitter.controller.view;

import com.twitter.dto.post.CreatePostRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.twitter.dto.post.PostView;
import com.twitter.service.PostService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeViewController {

    private final PostService postService;

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        String viewer = authentication.getName();
        model.addAttribute("form", new CreatePostRequest());
        model.addAttribute("posts", postService.findLatestByAuthor(viewer).stream()
                .map(post -> PostView.from(post, viewer))
                .toList());
        return "home";
    }
}
