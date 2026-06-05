package com.ptithcm.movieproject.response;

public class GenreResponse {
    private Integer id;
    private String name;
    private String slug;

    public GenreResponse() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
}
