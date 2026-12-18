package com.resala.mokaf7a.classes;

public class User {
    public String branch;
    public String email;
    public String name;     // from 2.1 (users who signed up before have none)
    public Boolean isSuper; // set by hand in the Firebase console only; may delete

    public User() {
        // no default branch: a record without one must not read as مركزي (sees every branch)
    }

    public User(String branch, String email) {
        this.branch = branch;
        this.email = email;
    }
}

