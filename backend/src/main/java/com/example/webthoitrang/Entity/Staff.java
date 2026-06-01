package com.example.webthoitrang.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate; 


@Entity
@Getter 
@Setter 
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "Staff")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Code", insertable = false, updatable = false)
    private String code;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accountId", referencedColumnName = "id")
    @JsonIgnore
    private Account account;

    @Column(name = "accountId", insertable = false, updatable = false)
    private Integer accountId;
    
    @Column(name = "Name", nullable = false)
    private String name;
    
    @Column(name = "PhoneNumber")
    private String phoneNumber;

    @Column(name = "Email")
    private String email;

    @Column(name = "Gender")
    private Boolean gender;

    
    @Column(name = "BirthDate")
    private LocalDate birthDate; 
}