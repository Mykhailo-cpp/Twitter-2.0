package com.twitter.controller.view.support;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.ui.Model;

import com.twitter.dto.post.PostView;
import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.dto.timeline.TimelinePage;
import com.twitter.model.Post;
import com.twitter.service.LikeService;

public final class PostListAttributes {

    private PostListAttributes() {
    }

    public static void fill(Model model, TimelinePage page, String viewerUsername, String moreUrl,
                            LikeService likes) {
        List<Long> ids = page.posts().stream().map(Post::getId).toList();
        Map<Long, Long> counts = likes.likeCounts(ids);
        Set<Long> liked = likes.likedByViewer(viewerUsername, ids);

        model.addAttribute("posts", page.posts().stream()
                .map(post -> PostView.from(post, viewerUsername,
                        counts.getOrDefault(post.getId(), 0L), liked.contains(post.getId())))
                .toList());
        model.addAttribute("nextCursor", page.next().map(TimelineCursor::encode).orElse(null));
        model.addAttribute("moreUrl", moreUrl);
    }
}
