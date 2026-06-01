package com.example.webthoitrang.Entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "BillHistory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BillId")
    @JsonIgnore
    private Bill bill;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "Note")
    private String note;

    @Column(name = "UpdateDate")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") 
    private LocalDateTime updateDate;

    
    @PrePersist
    protected void onCreate() {
        if (this.updateDate == null) {
            this.updateDate = LocalDateTime.now();
        }
    }
}