package com.twitter.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.twitter.dto.PostView;
import com.twitter.dto.UserView;
import com.twitter.exception.UserNotFoundException;
import com.twitter.model.User;
import com.twitter.service.PostService;
import com.twitter.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final PostService postService;

    @GetMapping("/users/{username}")
    public String profile(@PathVariable String username, Authentication authentication, Model model) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        String viewer = authentication.getName();

        model.addAttribute("profile", UserView.from(user));
        model.addAttribute("postCount", postService.countByAuthor(user.getUsername()));
        model.addAttribute("posts", postService.findLatestByAuthor(user.getUsername()).stream()
                .map(post -> PostView.from(post, viewer))
                .toList());
        return "profile";
    }
}
