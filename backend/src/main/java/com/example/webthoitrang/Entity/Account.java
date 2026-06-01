package com.example.webthoitrang.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "Account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    
    @Column(name = "Code", insertable = false, updatable = false)
    private String code;

    
    @Column(name = "AvatarUrl", length = 255)
    private String avatarUrl;

    @Column(name = "Email", unique = true, nullable = false, length = 50)
    private String email;

    @Column(name = "Password", nullable = false, length = 255) 
    private String password;

    @Column(name = "FullName", nullable = false, length = 50)
    private String fullName;

    @Column(name = "CreateDate", updatable = false)
    private LocalDateTime createDate;

    @Column(name = "UpdateDate")
    private LocalDateTime updateDate;

    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "RoleId", nullable = false)
    private Role role;

    @Column(name = "Status")
    private Integer status;

    
    @JsonIgnore
    @OneToMany(mappedBy = "account", fetch = FetchType.LAZY)
    private List<Staff> staffList;

    
    @JsonIgnore
    @OneToOne(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Customer customer;

    @PrePersist
    protected void onCreate() {
        createDate = LocalDateTime.now();
        updateDate = LocalDateTime.now();
        if (status == null) {
            status = 1;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateDate = LocalDateTime.now();
    }

    
    public Integer getRoleId() {
        return this.role != null ? this.role.getId() : null;
    }
}