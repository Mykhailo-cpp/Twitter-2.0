package com.twitter.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.twitter.controller.view.support.PostListAttributes;
import com.twitter.dto.post.CreatePostRequest;
import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.service.LikeService;
import com.twitter.service.TimelineService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeViewController {

    private final TimelineService timelineService;
    private final LikeService likeService;

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        String viewer = authentication.getName();
        model.addAttribute("form", new CreatePostRequest());
        PostListAttributes.fill(model,
                timelineService.homeTimeline(viewer, TimelineCursor.START),
                viewer, "/timeline", likeService);
        return "home";
    }
}
