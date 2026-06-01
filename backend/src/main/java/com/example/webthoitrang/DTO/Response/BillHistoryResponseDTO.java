package com.example.webthoitrang.DTO.Response;

import com.example.webthoitrang.Entity.BillHistory;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class BillHistoryResponseDTO {
    private Integer id;
    private Integer status;
    private String note;
    private LocalDateTime updateDate;

    public static BillHistoryResponseDTO fromEntity(BillHistory history) {
        if (history == null) return null;
        return BillHistoryResponseDTO.builder()
                .id(history.getId())
                .status(history.getStatus())
                .note(history.getNote())
                .updateDate(history.getUpdateDate())
                .build();
    }
}