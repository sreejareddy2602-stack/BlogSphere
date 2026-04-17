package com.blogsphere.model;

public class Post {
    private int    id;
    private int    userId;
    private String authorName;
    private String category;
    private String title;
    private String excerpt;
    private String content;
    private String imgUrl;
    private String createdAt;

    public Post() {}

    // Getters
    public int    getId()          { return id; }
    public int    getUserId()      { return userId; }
    public String getAuthorName()  { return authorName; }
    public String getCategory()    { return category; }
    public String getTitle()       { return title; }
    public String getExcerpt()     { return excerpt; }
    public String getContent()     { return content; }
    public String getImgUrl()      { return imgUrl; }
    public String getCreatedAt()   { return createdAt; }

    // Setters
    public void setId(int v)            { id = v; }
    public void setUserId(int v)        { userId = v; }
    public void setAuthorName(String v) { authorName = v; }
    public void setCategory(String v)   { category = v; }
    public void setTitle(String v)      { title = v; }
    public void setExcerpt(String v)    { excerpt = v; }
    public void setContent(String v)    { content = v; }
    public void setImgUrl(String v)     { imgUrl = v; }
    public void setCreatedAt(String v)  { createdAt = v; }

    // Convert to JSON
    public String toJson() {
        return String.format(
            "{\"id\":%d,\"userId\":%d,\"author\":\"%s\"," +
            "\"category\":\"%s\",\"title\":\"%s\"," +
            "\"excerpt\":\"%s\",\"content\":\"%s\"," +
            "\"imgUrl\":\"%s\",\"createdAt\":\"%s\"}",
            id, userId,
            e(authorName), e(category), e(title),
            e(excerpt), e(content), e(imgUrl), e(createdAt)
        );
    }

    private String e(String s) {
        return s == null ? "" :
            s.replace("\\", "\\\\")
             .replace("\"", "\\\"")
             .replace("\n", "\\n");
    }
}