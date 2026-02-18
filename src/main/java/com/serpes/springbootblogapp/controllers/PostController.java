package com.serpes.springbootblogapp.controllers;

import com.serpes.springbootblogapp.models.Account;
import com.serpes.springbootblogapp.models.Post;
import com.serpes.springbootblogapp.services.AccountService;
import com.serpes.springbootblogapp.services.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Controller
public class PostController {
    //injects the PostService instance
     @Autowired
    private PostService postService;

     @Autowired
    private AccountService accountService;

     @GetMapping("/posts/{id}")
    public String getPost(@PathVariable Long id, Model model){
         //find the post by id and result is wrapped in an Optional
         Optional<Post> optionalPost = postService.getById(id);
         //if the post exists, retrieve it from the Optional wrapper.
         if(optionalPost.isPresent()){
             Post post = optionalPost.get();
             // add the retrieved post to the model and makes post object available
             model.addAttribute("post", post);
             return "post";

         }else{
             return "404";
         }
     }

     @GetMapping("/posts/new")
     @PreAuthorize("isAuthenticated()")
    public String createNewPost(Model model, Authentication authentication){
         Optional<Account> optionalAccount = accountService.findByEmail(authentication.getName());
                 if(optionalAccount.isPresent()){
                     Post post = new Post();
                     post.setAccount(optionalAccount.get());
                     model.addAttribute("post", post);
                     return "post_new";
                 }else{
                     return "redirect:/";
                 }
     }

     @PostMapping("/posts/new")
     @PreAuthorize("isAuthenticated()")
    public String saveNewPost(@ModelAttribute Post post, Authentication authentication){
         Account account = accountService.findByEmail(authentication.getName())
                 .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
         post.setAccount(account);
         Post savedPost = postService.save(post);
         return "redirect:/posts/" + savedPost.getId();
     }


     @GetMapping("/posts/{id}/edit")
    @PreAuthorize("isAuthenticated()")
    public String getPostForEdit(@PathVariable Long id, Model model, Authentication authentication){

         //find post by id
         Optional<Post> optionalPost = postService.getById(id);
         if(optionalPost.isPresent()){
             Post post = optionalPost.get();
             if (!canModifyPost(authentication, post)) {
                 throw new ResponseStatusException(HttpStatus.FORBIDDEN);
             }
             model.addAttribute("post", post);
             return "post_edit";

         }else {
             return "404";
         }
     }

    @PostMapping("/posts/{id}")
    @PreAuthorize("isAuthenticated()")
    public String updatePost(@PathVariable Long id, Post post, BindingResult result, Model model, Authentication authentication){
         Optional<Post> optionalPost = postService.getById(id);
         if(optionalPost.isPresent()){
             Post existingPost = optionalPost.get();
             if (!canModifyPost(authentication, existingPost)) {
                 throw new ResponseStatusException(HttpStatus.FORBIDDEN);
             }

             existingPost.setTitle(post.getTitle());
             existingPost.setBody(post.getBody());

             postService.save(existingPost);
         }
         return "redirect:/posts/" + id;
     }





    @GetMapping("/posts/{id}/delete")
    @PreAuthorize("isAuthenticated()")
    public String deletePost(@PathVariable Long id, Authentication authentication){
         Optional<Post> optionalPost = postService.getById(id);
         if(optionalPost.isPresent()) {
             Post post = optionalPost.get();
             if (!canModifyPost(authentication, post)) {
                 throw new ResponseStatusException(HttpStatus.FORBIDDEN);
             }
             postService.delete(post);
             return "redirect:/";
         }else{
             return "404";
         }
    }

    private boolean canModifyPost(Authentication authentication, Post post) {
         if (authentication == null || post.getAccount() == null || post.getAccount().getEmail() == null) {
             return false;
         }

         String currentUserEmail = authentication.getName();
         boolean isOwner = post.getAccount().getEmail().equalsIgnoreCase(currentUserEmail);
         boolean isAdmin = authentication.getAuthorities().stream()
                 .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
         return isOwner || isAdmin;
    }

}
