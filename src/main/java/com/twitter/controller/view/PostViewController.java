package com.twitter.controller.view;

import com.twitter.dto.post.CreatePostRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.twitter.dto.post.PostView;
import com.twitter.model.Post;
import com.twitter.service.PostService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class PostViewController {

    private final PostService postService;

    @PostMapping("/posts")
    public String create(@Valid @ModelAttribute("form") CreatePostRequest form, BindingResult result,
                         Authentication authentication, HttpServletResponse response, Model model) {
        if (result.hasErrors()) {
            response.setHeader("HX-Retarget", "#composer");
            response.setHeader("HX-Reswap", "outerHTML");
            return "fragments/posts :: composer";
        }
        String viewer = authentication.getName();
        Post post = postService.createPost(viewer, form.getText());
        model.addAttribute("post", PostView.from(post, viewer));
        return "fragments/posts :: postCard";
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id, Authentication authentication) {
        postService.deletePost(id, authentication.getName());
        return ResponseEntity.ok().build();
    }
}
