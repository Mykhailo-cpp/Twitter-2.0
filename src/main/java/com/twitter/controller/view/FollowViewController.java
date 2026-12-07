package com.twitter.controller.view;

import java.util.List;

import com.twitter.controller.view.support.FollowBoxAttributes;
import com.twitter.dto.follow.FollowUserView;
import com.twitter.dto.user.UserRowView;
import com.twitter.dto.user.UserView;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.twitter.exception.UserNotFoundException;
import com.twitter.model.User;
import com.twitter.service.FollowService;
import com.twitter.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class FollowViewController {

    private static final String ROW_VIEW = "row";

    private final FollowService followService;
    private final UserService userService;

    @PostMapping("/users/{username}/follow")
    public String follow(@PathVariable String username,
                         @RequestParam(defaultValue = "profile") String view,
                         Authentication authentication, Model model) {
        followService.follow(authentication.getName(), username);
        return render(username, view, authentication.getName(), model);
    }

    @DeleteMapping("/users/{username}/follow")
    public String unfollow(@PathVariable String username,
                           @RequestParam(defaultValue = "profile") String view,
                           Authentication authentication, Model model) {
        followService.unfollow(authentication.getName(), username);
        return render(username, view, authentication.getName(), model);
    }

    @GetMapping("/users/{username}/followers")
    public String followers(@PathVariable String username, Authentication authentication, Model model) {
        User owner = requireUser(username);
        String viewer = authentication.getName();
        fillList(model, owner, "Followers of @" + owner.getUsername(),
                "Nobody follows @" + owner.getUsername() + " yet.",
                followService.followers(owner.getUsername(), viewer), viewer);
        return "follow-list";
    }

    @GetMapping("/users/{username}/following")
    public String following(@PathVariable String username, Authentication authentication, Model model) {
        User owner = requireUser(username);
        String viewer = authentication.getName();
        fillList(model, owner, "Followed by @" + owner.getUsername(),
                "@" + owner.getUsername() + " does not follow anyone yet.",
                followService.following(owner.getUsername(), viewer), viewer);
        return "follow-list";
    }

    private String render(String username, String view, String viewer, Model model) {
        User target = requireUser(username);
        if (ROW_VIEW.equals(view)) {
            model.addAttribute("target", target.getUsername());
            model.addAttribute("following", followService.isFollowing(viewer, target.getUsername()));
            return "fragments/follow :: rowButton";
        }
        FollowBoxAttributes.fill(model, followService, target, viewer);
        return "fragments/follow :: followBox";
    }

    private void fillList(Model model, User owner, String heading, String emptyText,
                          List<FollowUserView> entries, String viewer) {
        model.addAttribute("owner", UserView.from(owner));
        model.addAttribute("heading", heading);
        model.addAttribute("emptyText", emptyText);
        model.addAttribute("rows", entries.stream().map(entry -> UserRowView.from(entry, viewer)).toList());
    }

    private User requireUser(String username) {
        return userService.findByUsername(username).orElseThrow(() -> new UserNotFoundException(username));
    }
}
