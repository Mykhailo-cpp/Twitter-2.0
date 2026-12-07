package com.twitter.controller.view.support;

import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.dto.timeline.TimelinePage;
import org.springframework.ui.Model;

import com.twitter.dto.post.PostView;

public final class PostListAttributes {

    private PostListAttributes() {
    }

    public static void fill(Model model, TimelinePage page, String viewerUsername, String moreUrl) {
        model.addAttribute("posts", page.posts().stream()
                .map(post -> PostView.from(post, viewerUsername))
                .toList());
        model.addAttribute("nextCursor", page.next().map(TimelineCursor::encode).orElse(null));
        model.addAttribute("moreUrl", moreUrl);
    }
}
