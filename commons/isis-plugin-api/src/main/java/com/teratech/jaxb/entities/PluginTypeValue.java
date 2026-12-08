//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v3.0.2 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source. 
// Généré le : 2026.12.08 à 03:08:08 PM CET 
//


package com.teratech.jaxb.entities;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlEnumValue;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour PluginTypeValue.
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.
 * <pre>
 * &lt;simpleType name="PluginTypeValue"&gt;
 *   &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string"&gt;
 *     &lt;enumeration value="addon"/&gt;
 *     &lt;enumeration value="library"/&gt;
 *     &lt;enumeration value="webapp"/&gt;
 *   &lt;/restriction&gt;
 * &lt;/simpleType&gt;
 * </pre>
 * 
 */
@XmlType(name = "PluginTypeValue", namespace = "http://www.isis.cm/config/plugin")
@XmlEnum
public enum PluginTypeValue {

    @XmlEnumValue("addon")
    ADDON("addon"),
    @XmlEnumValue("library")
    LIBRARY("library"),
    @XmlEnumValue("webapp")
    WEBAPP("webapp");
    private final String value;

    PluginTypeValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static PluginTypeValue fromValue(String v) {
        for (PluginTypeValue c: PluginTypeValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
