package com.work.project.response;

import java.util.List;

public class GetResponse<T> {
    public Long current_page;
    public Long total;
    public List<T> data;

    public GetResponse(Long current_page, Long total, List data) {
        this.current_page = current_page;
        this.total = total;
        this.data = data;
    }

    @Override
    public String toString() {
        return "GetResponse{" +
                "current_page=" + current_page +
                ", total=" + total +
                ", data=" + data +
                '}';
    }
}
