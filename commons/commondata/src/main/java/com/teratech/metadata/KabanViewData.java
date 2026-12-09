package com.teratech.metadata;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KabanViewData implements Serializable {

    private String titleField;
    private String subtitleField;
    private String imageField;
    private String imageLayout;
    private String statusField;
    private String colorField;
    private String sortBy;
    private String sortDirection;
    private Boolean draggable ;
    private Boolean hideEmptyColumns;
    private StatesData states;
    private List<String> extraFields = new ArrayList<>();
    private ActionData draggedAction;
    private List<ActionData> actions = new ArrayList<>();

    public KabanViewData() {
    }

    public String getTitleField() {
        return titleField;
    }

    public KabanViewData setTitleField(String titleField) {
        this.titleField = titleField;
        return this;
    }

    public String getSubtitleField() {
        return subtitleField;
    }

    public KabanViewData setSubtitleField(String subtitleField) {
        this.subtitleField = subtitleField;
        return this;
    }

    public String getImageField() {
        return imageField;
    }

    public KabanViewData setImageField(String imageField) {
        this.imageField = imageField;
        return this;
    }

    public String getImageLayout() {
        return imageLayout;
    }

    public KabanViewData setImageLayout(String imageLayout) {
        this.imageLayout = imageLayout;
        return this;
    }

    public String getStatusField() {
        return statusField;
    }

    public KabanViewData setStatusField(String statusField) {
        this.statusField = statusField;
        return this;
    }

    public String getColorField() {
        return colorField;
    }

    public KabanViewData   setColorField(String colorField) {
        this.colorField = colorField;
        return this;
    }

    public String getSortBy() {
        return sortBy;
    }

    public KabanViewData setSortBy(String sortBy) {
        this.sortBy = sortBy;
        return this;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public KabanViewData setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
        return this;
    }

    public Boolean getDraggable() {
        return draggable;
    }

    public KabanViewData setDraggable(Boolean draggable) {
        this.draggable = draggable;
        return this;
    }

    public Boolean getHideEmptyColumns() {
        return hideEmptyColumns;
    }

    public KabanViewData setHideEmptyColumns(Boolean hideEmptyColumns) {
        this.hideEmptyColumns = hideEmptyColumns;
        return this;
    }

    public KabanViewData addExtraField(String extraField) {
        this.extraFields.add(extraField);
        return this;
    }

    public List<String> getExtraFields() {
        return Collections.unmodifiableList(extraFields);
    }

    public void setExtraFields(List<String> extraFields) {
        this.extraFields = extraFields;
    }

    public StatesData getStates() {
        return states;
    }

    public void setStates(StatesData states) {
        this.states = states;
    }

    public ActionData getDraggedAction() {
        return draggedAction;
    }

    public KabanViewData setDraggedAction(ActionData draggedAction) {
        this.draggedAction = draggedAction;
        return this;
    }

    public List<ActionData> getActions() {
        return actions;
    }

    public KabanViewData setActions(List<ActionData> actions) {
        this.actions = actions;
        return this;
    }
    public  KabanViewData addAction(ActionData action) {
        this.actions.add(action);
        return this;
    }
}
