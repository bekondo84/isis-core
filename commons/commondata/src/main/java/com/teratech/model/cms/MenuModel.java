package com.teratech.model.cms;

import com.teratech.annotations.Action;
import jakarta.persistence.*;

@Action("platformDefaultAction")
@Entity
@DiscriminatorValue("MENU")
public class MenuModel extends AbstractMenu {


}
