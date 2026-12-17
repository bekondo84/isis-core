package com.teratech.model.security;

import com.teratech.annotations.Action;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table (name = "bs_rigth")
public class UserRigthModel extends AbstractItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String code ;
    private String name;
    @Column(name = "can_read")
    private Boolean read;
     @Column(name = "can_write")
    private Boolean write;
     @Column(name = "can_delete")
    private Boolean delete ;

    public UserRigthModel() {
         createdAt = LocalDateTime.now();
    }

    public UserRigthModel(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public UserRigthModel setCode(String code) {
        this.code = code;
        return this;
    }

    public String getName() {
        return name;
    }

    public UserRigthModel setName(String name) {
        this.name = name;
        return this;
    }

    public Boolean getRead() {
        return read;
    }

    public UserRigthModel setRead(Boolean read) {
        this.read = read;
        return this;
    }

    public Boolean getWrite() {
        return write;
    }

    public UserRigthModel setWrite(Boolean write) {
        this.write = write;
        return this;
    }

    public Boolean getDelete() {
        return delete;
    }

    public UserRigthModel setDelete(Boolean delete) {
        this.delete = delete;
        return this;
    }

    public UserRigthModel setSeqnumber(Long seqnumber) {
        this.seqnumber = seqnumber;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserRigthModel that = (UserRigthModel) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }

    /**
     * Retour the primary key object
     *
     * @return
     */
    @Override
    public Object getPk() {
        return id;
    }

    /**
     * Build and convert the entity in String
     */
    @Override
    public void toStringValue() {
        stringValue = code;
    }
}
