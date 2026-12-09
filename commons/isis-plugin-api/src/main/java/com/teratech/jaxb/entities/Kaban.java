//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v3.0.2 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source. 
// Généré le : 2026.12.09 à 11:52:50 AM CET 
//


package com.teratech.jaxb.entities;

import jakarta.xml.bind.annotation.*;


/**
 * <p>Classe Java pour Kaban complex type.
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.
 * 
 * <pre>
 * &lt;complexType name="Kaban"&gt;
 *   &lt;complexContent&gt;
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&gt;
 *       &lt;all&gt;
 *         &lt;element name="extras" type="{http://www.isis.cm/config/isis-kaban}extras" minOccurs="0"/&gt;
 *         &lt;element ref="{http://www.isis.cm/config/isis-states}states" minOccurs="0"/&gt;
 *         &lt;element ref="{http://www.isis.cm/config/isis-actions}actions" minOccurs="0"/&gt;
 *         &lt;element name="dragAction" type="{http://www.isis.cm/config/isis-actions}action" minOccurs="0"/&gt;
 *       &lt;/all&gt;
 *       &lt;attribute name="title" use="required" type="{http://www.w3.org/2001/XMLSchema}string" /&gt;
 *       &lt;attribute name="subtitle" type="{http://www.w3.org/2001/XMLSchema}string" /&gt;
 *       &lt;attribute name="image" type="{http://www.w3.org/2001/XMLSchema}string" /&gt;
 *       &lt;attribute name="imageLayout" type="{http://www.isis.cm/config/isis-kaban}ImageLayoutType" default="thumbnail" /&gt;
 *       &lt;attribute name="statusField" type="{http://www.w3.org/2001/XMLSchema}string" /&gt;
 *       &lt;attribute name="colorField" type="{http://www.w3.org/2001/XMLSchema}string" /&gt;
 *       &lt;attribute name="sortBy" type="{http://www.w3.org/2001/XMLSchema}string" /&gt;
 *       &lt;attribute name="sortDirection" type="{http://www.isis.cm/config/isis-kaban}SortDirectionType" default="asc" /&gt;
 *       &lt;attribute name="draggable" type="{http://www.w3.org/2001/XMLSchema}boolean" default="true" /&gt;
 *       &lt;attribute name="quickCreate" type="{http://www.w3.org/2001/XMLSchema}boolean" default="true" /&gt;
 *       &lt;attribute name="hideEmptyColumns" type="{http://www.w3.org/2001/XMLSchema}boolean" default="false" /&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Kaban", namespace = "http://www.isis.cm/config/isis-kaban", propOrder = {

})
public class Kaban {

    protected Extras extras;
    @XmlElement(namespace = "http://www.isis.cm/config/isis-states")
    protected States states;
    @XmlElement(namespace = "http://www.isis.cm/config/isis-actions")
    protected Actions actions;
    protected Action dragAction;
    @XmlAttribute(name = "title", required = true)
    protected String title;
    @XmlAttribute(name = "subtitle")
    protected String subtitle;
    @XmlAttribute(name = "image")
    protected String image;
    @XmlAttribute(name = "imageLayout")
    protected ImageLayoutType imageLayout;
    @XmlAttribute(name = "statusField")
    protected String statusField;
    @XmlAttribute(name = "colorField")
    protected String colorField;
    @XmlAttribute(name = "sortBy")
    protected String sortBy;
    @XmlAttribute(name = "sortDirection")
    protected SortDirectionType sortDirection;
    @XmlAttribute(name = "draggable")
    protected Boolean draggable;
    @XmlAttribute(name = "quickCreate")
    protected Boolean quickCreate;
    @XmlAttribute(name = "hideEmptyColumns")
    protected Boolean hideEmptyColumns;

    /**
     * Obtient la valeur de la propriété extras.
     * 
     * @return
     *     possible object is
     *     {@link Extras }
     *     
     */
    public Extras getExtras() {
        return extras;
    }

    /**
     * Définit la valeur de la propriété extras.
     * 
     * @param value
     *     allowed object is
     *     {@link Extras }
     *     
     */
    public void setExtras(Extras value) {
        this.extras = value;
    }

    /**
     * Obtient la valeur de la propriété states.
     * 
     * @return
     *     possible object is
     *     {@link States }
     *     
     */
    public States getStates() {
        return states;
    }

    /**
     * Définit la valeur de la propriété states.
     * 
     * @param value
     *     allowed object is
     *     {@link States }
     *     
     */
    public void setStates(States value) {
        this.states = value;
    }

    /**
     * Obtient la valeur de la propriété actions.
     * 
     * @return
     *     possible object is
     *     {@link Actions }
     *     
     */
    public Actions getActions() {
        return actions;
    }

    /**
     * Définit la valeur de la propriété actions.
     * 
     * @param value
     *     allowed object is
     *     {@link Actions }
     *     
     */
    public void setActions(Actions value) {
        this.actions = value;
    }

    /**
     * Obtient la valeur de la propriété dragAction.
     * 
     * @return
     *     possible object is
     *     {@link Action }
     *     
     */
    public Action getDragAction() {
        return dragAction;
    }

    /**
     * Définit la valeur de la propriété dragAction.
     * 
     * @param value
     *     allowed object is
     *     {@link Action }
     *     
     */
    public void setDragAction(Action value) {
        this.dragAction = value;
    }

    /**
     * Obtient la valeur de la propriété title.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTitle() {
        return title;
    }

    /**
     * Définit la valeur de la propriété title.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTitle(String value) {
        this.title = value;
    }

    /**
     * Obtient la valeur de la propriété subtitle.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSubtitle() {
        return subtitle;
    }

    /**
     * Définit la valeur de la propriété subtitle.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSubtitle(String value) {
        this.subtitle = value;
    }

    /**
     * Obtient la valeur de la propriété image.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getImage() {
        return image;
    }

    /**
     * Définit la valeur de la propriété image.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setImage(String value) {
        this.image = value;
    }

    /**
     * Obtient la valeur de la propriété imageLayout.
     * 
     * @return
     *     possible object is
     *     {@link ImageLayoutType }
     *     
     */
    public ImageLayoutType getImageLayout() {
        if (imageLayout == null) {
            return ImageLayoutType.THUMBNAIL;
        } else {
            return imageLayout;
        }
    }

    /**
     * Définit la valeur de la propriété imageLayout.
     * 
     * @param value
     *     allowed object is
     *     {@link ImageLayoutType }
     *     
     */
    public void setImageLayout(ImageLayoutType value) {
        this.imageLayout = value;
    }

    /**
     * Obtient la valeur de la propriété statusField.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getStatusField() {
        return statusField;
    }

    /**
     * Définit la valeur de la propriété statusField.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setStatusField(String value) {
        this.statusField = value;
    }

    /**
     * Obtient la valeur de la propriété colorField.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getColorField() {
        return colorField;
    }

    /**
     * Définit la valeur de la propriété colorField.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setColorField(String value) {
        this.colorField = value;
    }

    /**
     * Obtient la valeur de la propriété sortBy.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSortBy() {
        return sortBy;
    }

    /**
     * Définit la valeur de la propriété sortBy.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSortBy(String value) {
        this.sortBy = value;
    }

    /**
     * Obtient la valeur de la propriété sortDirection.
     * 
     * @return
     *     possible object is
     *     {@link SortDirectionType }
     *     
     */
    public SortDirectionType getSortDirection() {
        if (sortDirection == null) {
            return SortDirectionType.ASC;
        } else {
            return sortDirection;
        }
    }

    /**
     * Définit la valeur de la propriété sortDirection.
     * 
     * @param value
     *     allowed object is
     *     {@link SortDirectionType }
     *     
     */
    public void setSortDirection(SortDirectionType value) {
        this.sortDirection = value;
    }

    /**
     * Obtient la valeur de la propriété draggable.
     * 
     * @return
     *     possible object is
     *     {@link Boolean }
     *     
     */
    public boolean isDraggable() {
        if (draggable == null) {
            return true;
        } else {
            return draggable;
        }
    }

    /**
     * Définit la valeur de la propriété draggable.
     * 
     * @param value
     *     allowed object is
     *     {@link Boolean }
     *     
     */
    public void setDraggable(Boolean value) {
        this.draggable = value;
    }

    /**
     * Obtient la valeur de la propriété quickCreate.
     * 
     * @return
     *     possible object is
     *     {@link Boolean }
     *     
     */
    public boolean isQuickCreate() {
        if (quickCreate == null) {
            return true;
        } else {
            return quickCreate;
        }
    }

    /**
     * Définit la valeur de la propriété quickCreate.
     * 
     * @param value
     *     allowed object is
     *     {@link Boolean }
     *     
     */
    public void setQuickCreate(Boolean value) {
        this.quickCreate = value;
    }

    /**
     * Obtient la valeur de la propriété hideEmptyColumns.
     * 
     * @return
     *     possible object is
     *     {@link Boolean }
     *     
     */
    public boolean isHideEmptyColumns() {
        if (hideEmptyColumns == null) {
            return false;
        } else {
            return hideEmptyColumns;
        }
    }

    /**
     * Définit la valeur de la propriété hideEmptyColumns.
     * 
     * @param value
     *     allowed object is
     *     {@link Boolean }
     *     
     */
    public void setHideEmptyColumns(Boolean value) {
        this.hideEmptyColumns = value;
    }

}
