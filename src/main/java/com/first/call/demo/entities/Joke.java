package com.first.call.demo.entities;

public class Joke {

    private String title;

    private String content;

    private String rating;

    public Joke(String title, String content, String rating) {
        this.title = title;
        this.content = content;
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    @Override
    public String toString() {
        return  "Joke [Title=" + title + 
                ", Content=" + content + 
                ", rating=" + rating + "]";
    }

}
