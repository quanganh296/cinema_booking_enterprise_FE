package com.ptithcm.movieproject.response;

import java.util.List;

public class PagedResponseMovieResponseDTO {
    private List<MovieResponseDTO> content;
    private Integer pageNo;
    private Integer pageSize;
    private Long totalElements;
    private Integer totalPages;
    private Boolean last;

    public PagedResponseMovieResponseDTO() {}

    public List<MovieResponseDTO> getContent() { return content; }
    public void setContent(List<MovieResponseDTO> content) { this.content = content; }

    public Integer getPageNo() { return pageNo; }
    public void setPageNo(Integer pageNo) { this.pageNo = pageNo; }

    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }

    public Long getTotalElements() { return totalElements; }
    public void setTotalElements(Long totalElements) { this.totalElements = totalElements; }

    public Integer getTotalPages() { return totalPages; }
    public void setTotalPages(Integer totalPages) { this.totalPages = totalPages; }

    public Boolean getLast() { return last; }
    public void setLast(Boolean last) { this.last = last; }
}
