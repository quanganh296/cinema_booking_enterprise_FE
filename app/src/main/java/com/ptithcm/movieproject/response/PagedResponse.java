package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PagedResponse<T> {
    @SerializedName("content")
    public List<T> content;

    @SerializedName("pageNo")
    public int pageNo;

    @SerializedName("pageSize")
    public int pageSize;

    @SerializedName("totalElements")
    public long totalElements;

    @SerializedName("totalPages")
    public int totalPages;

    @SerializedName("last")
    public boolean last;
}
