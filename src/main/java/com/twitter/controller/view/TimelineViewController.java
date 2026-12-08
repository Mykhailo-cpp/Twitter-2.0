package com.twitter.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.twitter.controller.view.support.PostListAttributes;
import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.service.LikeService;
import com.twitter.service.TimelineService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class TimelineViewController {

    private final TimelineService timelineService;
    private final LikeService likeService;

    @GetMapping("/timeline")
    public String homeTimeline(@RequestParam(required = false) String cursor,
                               Authentication authentication, Model model) {
        String viewer = authentication.getName();
        PostListAttributes.fill(model,
                timelineService.homeTimeline(viewer, TimelineCursor.decode(cursor)),
                viewer, "/timeline", likeService);
        return "fragments/posts :: postList";
    }

    @GetMapping("/users/{username}/posts")
    public String userPosts(@PathVariable String username,
                            @RequestParam(required = false) String cursor,
                            Authentication authentication, Model model) {
        String viewer = authentication.getName();
        PostListAttributes.fill(model,
                timelineService.userPosts(username, TimelineCursor.decode(cursor)),
                viewer, "/users/" + username + "/posts", likeService);
        return "fragments/posts :: postList";
    }
}
