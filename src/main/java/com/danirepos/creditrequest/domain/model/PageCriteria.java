package com.danirepos.creditrequest.domain.model;

public record PageCriteria(int page, int size) {
    public PageCriteria {
        if (page < 0) {
            page = 0;
        }
        if (size < 1) {
            size = 20;
        }
        if (size > 100) {
            size = 100;
        }
    }
}
