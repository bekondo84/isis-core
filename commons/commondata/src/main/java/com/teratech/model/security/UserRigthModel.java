package com.teratech.model.security;

import com.teratech.annotations.Action;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@DiscriminatorValue("MENU")
public class UserRigthModel extends AbstractUserRigthModel {

    @Column(name = "can_read")
    private Boolean read;
     @Column(name = "can_write")
    private Boolean write;
     @Column(name = "can_delete")
    private Boolean delete ;

    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    @Override
    public void setCode(String code) {
        super.setCode(code);
    }

    @Override
    public void setName(String name) {
        super.setName(name);
    }

    public UserRigthModel() {
         createdAt = LocalDateTime.now();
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


}
