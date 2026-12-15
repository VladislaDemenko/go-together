package com.gotogether.dto;

import com.gotogether.entity.JoinRequest;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class RequestPage {
    private List<JoinRequest> content;
    private long totalElements;
}