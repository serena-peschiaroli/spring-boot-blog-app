package com.serpes.springbootblogapp.models;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity  //  this class is a JPA entity.
public class Post {
    // id as primary key
    @Id
    //specifies that id shoyuld be automatically generated using database sequence
    @GeneratedValue(strategy= GenerationType.SEQUENCE)
    private Long id;

    @NotBlank(message = "Title cannot be empty")
    private String title;

    //specifies that body coluymn should be stored as text type
    @Column(columnDefinition= "TEXT")
    @NotBlank(message = "Title cannot be empty")
    private String body;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    //TODO: define  fetch strategies lazy || eager

    //reverse relationship with account, many to one
    //ensures that every post must be associated with an account
    @NotNull
    @ManyToOne
    //specifies the foreign key column that will link posts to accounts
    @JoinColumn(name = "account_id", referencedColumnName = "id", nullable = false)
    private Account account;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }


    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", title='" + title + "'" +
                ", body='" + body + "'" +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
