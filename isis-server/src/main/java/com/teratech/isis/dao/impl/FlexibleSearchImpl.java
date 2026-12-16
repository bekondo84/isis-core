package com.teratech.isis.dao.impl;

import com.teratech.dao.FlexibleSearch;
import com.teratech.isis.converter.GenericShallowConverter;
import com.teratech.model.generic.AbstractItem;
import com.teratech.tools.persistence.Predicat;
import com.teratech.tools.persistence.RestrictionsContainer;
import com.teratech.utils.ReflectionUtils;
import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Hibernate;
import org.hibernate.proxy.HibernateProxy;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static com.teratech.tools.persistence.DAOUtilis.*;

@Repository
public class FlexibleSearchImpl implements FlexibleSearch {

    @PersistenceContext
    private EntityManager em ;

    /**
     * @param clazz
     * @return
     */
    @Override
    public <T extends AbstractItem> T find(Class<T> clazz, Object pk) {
        EntityGraph<T> graph = em.createEntityGraph(clazz);

        buildEntityGraph(graph, clazz, 5, new HashSet<>());

        Map<String, Object> hints = new HashMap<>();
        hints.put("jakarta.persistence.fetchgraph", graph);

        return em.find(clazz, pk, hints);
    }

    /**
     *
     * @param currentGraph
     * @param entityClass
     * @param remainingDepth
     * @param activePath
     */
    private void buildEntityGraph(Graph<?> currentGraph,
                                  Class<?> entityClass,
                                  int remainingDepth,
                                  Set<String> activePath) {
        if (remainingDepth <= 0 || entityClass == null || entityClass == Object.class) {
            return;
        }

        for (Field field : ReflectionUtils.getDeclaredFields(entityClass)) {
            if (!isRelationField(field)) {
                continue;
            }

            String attrName = field.getName();
            String nextPath = activePath.isEmpty() ? attrName : activePath + "." + attrName;

            // Évite les cycles infinis sur le même chemin de navigation
            if (activePath.contains(attrName)) {
                continue;
            }

            Subgraph<?> subgraph = currentGraph.addSubgraph(attrName);

            Set<String> nextActivePath = new HashSet<>(activePath);
            nextActivePath.add(attrName);

            Class<?> targetClass = getTargetClass(field);
            buildEntityGraph(subgraph, targetClass, remainingDepth - 1, nextActivePath);
        }
    }

    private boolean isRelationField(Field field) {
        return field.isAnnotationPresent(OneToMany.class)
                || field.isAnnotationPresent(ManyToMany.class)
                || field.isAnnotationPresent(OneToOne.class)
                || field.isAnnotationPresent(ManyToOne.class);
    }

    private Class<?> getTargetClass(Field field) {
        // Si c'est une collection (List<UserGroupModel>), on extrait le type générique
        if (Collection.class.isAssignableFrom(field.getType())) {
            ParameterizedType type = (ParameterizedType) field.getGenericType();
            return (Class<?>) type.getActualTypeArguments()[0];
        }
        return field.getType();
    }

    /**
     * Find Object base on the entity unique field
     *
     * @param entity
     * @return
     */
    @Override
    public <T extends AbstractItem> T find(T entity) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        return (T) find(entity.getClass(), entity.getPk());
    }


    /**
     * Return Entities which macth the criteria set in the restriction container
     *
     * @param entityClass
     * @param container   :container of predicate
     * @param orders      : Result orders criteria
     * @param properties  : Lazy properties to load
     * @param firstResult : first result
     * @param maxResult   : max result
     * @return
     */
    @Override
    public List doSearch(Class<?> entityClass, RestrictionsContainer container, Map<String, OrderType> orders, Set<String> properties, int firstResult, int maxResult) throws IllegalAccessException {
        assert Objects.nonNull(container):"Restriction Container can't be null";
        assert Objects.nonNull(entityClass): "Entity Class can't be null";

        TypedQuery query = buildTypedQueryFrom(entityClass, container, orders, properties, firstResult, maxResult);

        return  resetLazyFields(properties, query.getResultList());
    }

     /**
     * Return Entities which macth the criteria set in the restriction container
     *
     * @param entityClass
     * @param container   :container of predicat
     * @param orders      : Result orders criteria
     * @param properties  : Lazy properties to load
     * @param hints       :
     * @param firstResult : first result
     * @param maxResult   : max result
     * @return
     */
    @Override
    public List doSearch(Class<?> entityClass, RestrictionsContainer container, Map<String, OrderType> orders, Set<String> properties, Map<String, Object> hints, int firstResult, int maxResult) throws IllegalAccessException {
        assert Objects.nonNull(container):"Restriction Container can't be null";
        assert Objects.nonNull(entityClass): "Entity Class can't be null";

        TypedQuery query = buildTypedQueryFrom(entityClass, container, orders, properties, firstResult, maxResult);

        if (CollectionUtils.isEmpty(hints)) {
            hints.keySet().forEach(entry  -> query.setHint(entry , hints.get(entry)));
        }
        return resetLazyFields(properties, query.getResultList());
    }

    /**
     * Execute criteriq Query
     *
     * @param criteriaQuery : Criteria Query
     * @param parameters    : Map of parameters
     * @return
     */
    @Override
    public List doSearch(CriteriaQuery<?> criteriaQuery, Map<String, Object> parameters) throws IllegalAccessException {
        assert Objects.nonNull(criteriaQuery):"Criteria Query can't be null";

        TypedQuery<?> query =  em.createQuery(criteriaQuery);
        addQueryParameters(query , parameters);

        return resetLazyFields(new HashSet<>(), query.getResultList());
    }

    /**
     * Execute Query base on Query
     *
     * @param queryString : Query String
     * @param parameters  : Map of parameters
     * @return
     */
    @Override
    public List doSearch(String queryString, Map<String, Object> parameters , int firstResult , int maxResult) throws IllegalAccessException {
        assert StringUtils.isNotBlank(queryString):"Query can't be null";

        final Query query = em.createQuery(queryString);

        query.setFirstResult(0);

        if (firstResult > 0) {
            query.setFirstResult(firstResult);
        }
        if(maxResult >0){
            query.setMaxResults(maxResult);
        }

        addQueryParameters(query , parameters);
        Set properties = new HashSet<>();
        return resetLazyFields(properties, query.getResultList());
    }

    @Override
    public long count(String queryString) {
        final Query query = em.createQuery(queryString);
        return query.getResultList().size();
    }

    /**
     * Number of entities which match the criteria
     *
     * @param entityClass
     * @param container
     * @return
     */
    @Override
    public long count(Class<?> entityClass, RestrictionsContainer container) {
        List<Predicat> predicates = container.getPredicats();
        CriteriaBuilder criteriaBuilder = em.getCriteriaBuilder();
        final CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
        final Root<?> root = criteriaQuery.from(entityClass);
        root.alias("ROOT");
        criteriaQuery.select(criteriaBuilder.countDistinct(root));

        if(!CollectionUtils.isEmpty(predicates) ){
            addPredicates(criteriaBuilder ,root ,criteriaQuery , predicates);
        }
        TypedQuery<Long> query = em.createQuery(criteriaQuery);

        return query.getSingleResult();
    }

    @Override
    public long getSequence(String seq_name) {
        final String query = "SELECT nextval('" + seq_name + "')";
        return (long) em.createQuery(query).getSingleResult();
    }

    /**
     *
     * @param entityClass
     * @param container
     * @param orders
     * @param properties
     * @param firstResult
     * @param maxResult
     * @return
     */
    private TypedQuery buildTypedQueryFrom(Class<?> entityClass, RestrictionsContainer container, Map<String, OrderType> orders, Set<String> properties, int firstResult, int maxResult) {
        final List<Predicat> predicats = container.getPredicats();
        final CriteriaBuilder criteriaBuilder = em.getCriteriaBuilder();
        final CriteriaQuery criteriaQuery = criteriaBuilder.createQuery(entityClass);
        final Root root = criteriaQuery.from(entityClass);

        root.alias("ROOT");
        criteriaQuery.select(root);

        if (!CollectionUtils.isEmpty(predicats)) {
            addPredicates(criteriaBuilder, root, criteriaQuery, predicats);
        }

        if (!CollectionUtils.isEmpty(orders)) {
            addOrders(criteriaBuilder, root, criteriaQuery, orders);
        }

        if (!CollectionUtils.isEmpty(properties)) {
            addProperties(root, criteriaQuery, properties);
        }

        TypedQuery query = em.createQuery(criteriaQuery);

        query.setFirstResult(0);

        if (firstResult > 0) {
            query.setFirstResult(firstResult);
        }
        if(maxResult >0){
            query.setMaxResults(maxResult);
        }
        return query;
    }

    /**
     *
     * @param properties
     * @param result
     * @return
     * @throws IllegalAccessException
     */
    private List<?> resetLazyFields(Set<String> properties, List<?> result) throws IllegalAccessException {
        if (result == null) {
            return null;
        }
        GenericShallowConverter converter = new GenericShallowConverter();
        return converter.toBasicCopy(result);
    }

    private boolean isLazyCollectionField(Field field) {
        if (field.isAnnotationPresent(ElementCollection.class)) {
            return field.getAnnotation(ElementCollection.class).fetch() == FetchType.LAZY;
        }
        if (field.isAnnotationPresent(ManyToMany.class)) {
            return field.getAnnotation(ManyToMany.class).fetch() == FetchType.LAZY;
        }
        if (field.isAnnotationPresent(OneToMany.class)) {
            return field.getAnnotation(OneToMany.class).fetch() == FetchType.LAZY;
        }
        return false;
    }

    private Object emptyCollectionForType(Class<?> fieldType) {
        if (Set.class.isAssignableFrom(fieldType) || LinkedHashSet.class.isAssignableFrom(fieldType)) {
            return new LinkedHashSet<>();
        }
        if (HashSet.class.isAssignableFrom(fieldType)) {
            return new HashSet<>();
        }
        if (LinkedList.class.isAssignableFrom(fieldType)) {
            return new LinkedList<>();
        }
        return new ArrayList<>();
    }

    /**
     *
     * @param entity
     * @param field
     * @param container
     * @throws IllegalAccessException
     */
    private static void buildPrimaryKeysRestriction(Object entity, Field field, RestrictionsContainer container) throws IllegalAccessException {
        if (field.isAnnotationPresent(Id.class)) {
            if (String.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (String) field.get(entity));
            } else if (Integer.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (Integer) field.get(entity));
            } else if (Short.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (Short) field.get(entity));
            } else if (Long.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (Long) field.get(entity));
            } else if (Float.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (Float) field.get(entity));
            } else if (Double.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (Double) field.get(entity));
            } else if (BigInteger.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (BigInteger) field.get(entity));
            } else if (BigDecimal.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (BigDecimal) field.get(entity));
            } else if (Character.class.isAssignableFrom(field.getType())) {
                container.addEq(field.getName(), (Character) field.get(entity));
            }
        }
    }

    /**
     *
     * @param clazz
     * @return
     */
    private List<Field> getEntityFields(Class clazz) {
        List<Field> fields  = new ArrayList<>();
        Class current = clazz;

        while (!current.equals(Object.class)) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
            current = current.getSuperclass();
        }
        return fields;
    }


}
