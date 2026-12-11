package com.teratech.model.platform;

import com.teratech.annotations.Action;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Action("platformDefaultAction")
@Entity
@Table(name = "adm_platform_info")
public class PlatformInfoModel extends AbstractItem {

    @Id
    private String artifact ;
    private String name ;
    @Column(name = "groupId")
    private String group ;
    private String version;

    public String getArtifact() {
        return artifact;
    }

    public void setArtifact(String artifact) {
        this.artifact = artifact;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @Override
    public Object getPk() {
        return artifact;
    }

    @Override
    public void toStringValue() {
         stringValue = name;
    }
}
