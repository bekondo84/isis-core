package com.teratech.model.cms;

import com.teratech.annotations.Action;
import jakarta.persistence.*;

@Entity
@DiscriminatorValue("MENU")
public class MenuModel extends AbstractMenu {


}
