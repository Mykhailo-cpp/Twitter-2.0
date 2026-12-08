package com.twitter.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.twitter.controller.view.support.FollowBoxAttributes;
import com.twitter.controller.view.support.PostListAttributes;
import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.exception.UserNotFoundException;
import com.twitter.model.User;
import com.twitter.service.FollowService;
import com.twitter.service.LikeService;
import com.twitter.service.PostService;
import com.twitter.service.TimelineService;
import com.twitter.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ProfileViewController {

    private final UserService userService;
    private final PostService postService;
    private final TimelineService timelineService;
    private final FollowService followService;
    private final LikeService likeService;

    @GetMapping("/users/{username}")
    public String profile(@PathVariable String username, Authentication authentication, Model model) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        String viewer = authentication.getName();

        FollowBoxAttributes.fill(model, followService, user, viewer);
        model.addAttribute("postCount", postService.countByAuthor(user.getUsername()));
        PostListAttributes.fill(model,
                timelineService.userPosts(user.getUsername(), TimelineCursor.START),
                viewer, "/users/" + user.getUsername() + "/posts", likeService);
        return "profile";
    }
}
