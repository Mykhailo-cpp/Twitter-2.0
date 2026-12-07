package com.twitter.dto.post;

import com.twitter.model.Post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreatePostRequest {

    @NotBlank(message = "Write something first")
    @Size(max = Post.MAX_LENGTH, message = "Posts can be at most 280 characters")
    private String text;
}
