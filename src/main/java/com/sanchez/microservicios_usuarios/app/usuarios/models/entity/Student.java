package com.sanchez.microservicios_usuarios.app.usuarios.models.entity;


import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "students")
public class Student {

    @Id
    private Long id;
    private String name;
    @Column("last_name")
    private String lastName;
    private String email;
    @CreatedDate
    @Column("created_at")
    private LocalDateTime createdAt;
    @LastModifiedDate
    @Column("updated_at")
    private LocalDateTime updatedAt;

    public Student() {
    }

    public Student(
                    //Long id,
                   String name,
                   String lastName,
                   String email
                   //LocalDateTime createdAt,
                   //LocalDateTime updatedAt
    ) {
        //this.id = id;
        this.name = name;
        this.lastName = lastName;
        this.email = email;
       // this.createdAt = createdAt;
       // this.updatedAt = updatedAt;
    }

   public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {

        if (this == o){
            return true;
        }
        if (!(o instanceof Student)) {
            return false;
        }
        Student s = (Student) o;
        return this.id != null && this.id.equals(s.getId());
    }
}
