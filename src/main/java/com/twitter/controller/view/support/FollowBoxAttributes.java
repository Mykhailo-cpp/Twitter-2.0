package com.twitter.controller.view.support;

import org.springframework.ui.Model;

import com.twitter.dto.user.UserView;
import com.twitter.model.User;
import com.twitter.service.FollowService;

public final class FollowBoxAttributes {

    private FollowBoxAttributes() {
    }

    public static void fill(Model model, FollowService followService, User target, String viewerUsername) {
        String username = target.getUsername();
        boolean isSelf = username.equals(viewerUsername);

        model.addAttribute("profile", UserView.from(target));
        model.addAttribute("followerCount", followService.countFollowers(username));
        model.addAttribute("followingCount", followService.countFollowing(username));
        model.addAttribute("canFollow", !isSelf);
        model.addAttribute("following", !isSelf && followService.isFollowing(viewerUsername, username));
    }
}
