package com.teratech.model.security;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ACTION")
public class UserActionRigthModel extends AbstractUserRigthModel{

    private boolean available;

    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }
}
