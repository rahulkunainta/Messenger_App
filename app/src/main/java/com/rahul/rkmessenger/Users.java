package com.rahul.rkmessenger;

public class Users {
     String profilepic;
      String mail;
     String userName;
      String password;
     String userID;
     String lastMessage;
     String status;

    //  Empty constructor — needed for Firebase
    public Users() {
    }

    //  Full constructor used in registration.java
    public Users(String id, String namee, String emaill, String password, String CPassword, String imageuri) {
        this.userID = id;
        this.userName = namee;
        this.mail = emaill;
        this.password = password;
        this.profilepic = imageuri;
        this.status = "Hey there! I’m using RK Messenger.";
    }

    //  Getters and Setters
    public String getProfilepic() {
        return profilepic;
    }

    public void setProfilepic(String profilepic) {
        this.profilepic = profilepic;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}