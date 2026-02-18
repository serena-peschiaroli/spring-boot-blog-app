package com.serpes.springbootblogapp.config;

import com.serpes.springbootblogapp.models.Account;
import com.serpes.springbootblogapp.models.Authority;
import com.serpes.springbootblogapp.models.Post;
import com.serpes.springbootblogapp.repository.AuthorityRepository;
import com.serpes.springbootblogapp.services.AccountService;
import com.serpes.springbootblogapp.services.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

//implements CommandLineRunner to populate the database with initial data when appp starts
@Component
public class SeedData implements CommandLineRunner {

    //injects Postservice to perform CRUD
    @Autowired
    private PostService postService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AuthorityRepository authorityRepository;




    // retrieves all existing posts from the database.
    @Override
    public void run(String... args) throws Exception{
        seedAuthorities();

        List<Post> posts = postService.getAll();
        //if the repository is empty seeds data

        if(posts.size() == 0) {

            //adding account to seeder

            Account account1 = new Account();

            Account account2 = new Account();

            account1.setFirstName("user");
            account1.setLastName("user");
            account1.setEmail("user.user@domain.com");
            account1.setPassword("password");
            Set<Authority> authorities1 = new HashSet<>();
            authorityRepository.findById("ROLE_USER").ifPresent(authorities1::add);
            account1.setAuthorities(authorities1);

            account2.setFirstName("admin");
            account2.setLastName("admin");
            account2.setEmail("admin.admin@domain.com");
            account2.setPassword("password");
            Set<Authority> authorities2 = new HashSet<>();
            authorityRepository.findById("ROLE_ADMIN").ifPresent(authorities2::add);
            account2.setAuthorities(authorities2);

            accountService.save(account1);
            accountService.save(account2);

            //create and setting new post
            Post post1 = new Post();
            post1.setTitle(("Title of post 1"));
            post1.setBody("This is the body of post 1");
            post1.setAccount(account1);

            Post post2 = new Post();
            post2.setTitle("Title of post 2");
            post2.setBody("This is the body of post 2");
            post2.setAccount(account2);

            //saving post
            postService.save(post1);
            postService.save(post2);

        }
    }

    private void seedAuthorities() {
        if (authorityRepository.findById("ROLE_USER").isEmpty()) {
            Authority roleUser = new Authority();
            roleUser.setName("ROLE_USER");
            authorityRepository.save(roleUser);
        }

        if (authorityRepository.findById("ROLE_ADMIN").isEmpty()) {
            Authority roleAdmin = new Authority();
            roleAdmin.setName("ROLE_ADMIN");
            authorityRepository.save(roleAdmin);
        }
    }
}
