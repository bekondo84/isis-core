package com.teratech.actions;

import com.teratech.config.TenantContext;
import com.teratech.exceptions.ModelServiceException;
import com.teratech.actions.annotations.ActionMethod;
import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.metadata.ActionContextData;
import com.teratech.metadata.SearchColumn;
import com.teratech.model.PluginModel;
import com.teratech.model.cms.ActionModel;
import com.teratech.model.cms.ActionType;
import com.teratech.model.cms.MetaTypeModel;
import com.teratech.model.generic.AbstractItem;
import com.teratech.model.settings.FilterModel;
import com.teratech.tools.persistence.DAOUtilis;
import com.teratech.tools.persistence.RestrictionsContainer;
import com.teratech.utils.ApplicationConstans;
import com.teratech.utils.ClassUtils;
import org.apache.commons.lang.StringUtils;
import org.pf4j.PluginManager;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.*;

import static com.teratech.utils.ApplicationConstans.Actions.*;

public abstract class AbstractAction implements ActionService{
    public static final Logger LOGGER = LoggerFactory.getLogger(AbstractAction.class);
    public static final String NOT_DATA_IN_CONTEXT_ERROR = String.format("No Data found in the action context data");
    public static final String NO_TYPE_FOUND_IN_CONTEXT_ERROR = String.format("No class name found in the action context data");
    public static final String NO_PLUGIN_FOUND_CONTEXT_ERROR = "No plugin found with ID %s in the action context data";
    protected final PluginManager pluginManager;
    protected final FlexibleSearch flexibleSearch;
    protected final PersistenceManager persistenceManager;
    protected final TransactionTemplate transactionTemplate;

    /**
     *
     * @param pluginManager
     */
    protected AbstractAction(PluginManager pluginManager, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate) {
        this.pluginManager = pluginManager;
        this.flexibleSearch = flexibleSearch;
        this.persistenceManager = persistenceManager;
        this.transactionTemplate = transactionTemplate;
    }

    /** Execute action Node
     * @param action
     * @return
     */
    @Override
    public  ActionContextData invoke(ActionModel action, String methodName, ActionType methodType, ActionContextData context) throws Exception{

          if (Objects.isNull(action)) {
              throw new IllegalAccessException("Action to invoke can't be null");
          }
          Optional<Method> method = ClassUtils.getMethodsFor(getClass()).stream().filter(meth -> {
              if (meth.isAnnotationPresent(ActionMethod.class)) {
                  ActionMethod annot = meth.getAnnotation(ActionMethod.class);
                  return annot.value().equalsIgnoreCase(methodName) && annot.scope().equals(methodType);
              } else return false;
          }).findAny();
          if (method.isEmpty())
              throw new IllegalArgumentException(String.format("No method of name %s with type %s found for action %s", methodName, methodType, action.getCode()));

          //IF Action defined it own plugin replace the plugin by this one
          if (Objects.nonNull(action.getPlugin())) {
              context.put(PLUGIN, action.getPlugin().getId());
          }
          try {
                //Set CurrentTenant before execute SQL
                final String tenantId = getSessionTenant(context);
                if (StringUtils.isNotBlank(tenantId)) {
                    TenantContext.setCurrentTenant(tenantId);
                }
                LOGGER.info("Current tenant id is " + TenantContext.getCurrentTenant());

              if (method.get().isAnnotationPresent(Transactional.class)) {
                  return executeInTransaction(context, method);
              } else {
                  return (ActionContextData) method.get().invoke(this, context);
              }
          } finally {
              if (StringUtils.isNotBlank(getSessionTenant(context))) {
                  TenantContext.clear();
              }
          }
    }

    private ActionContextData executeInTransaction(ActionContextData context, Optional<Method> method) throws Exception {
        Transactional annot = method.get().getAnnotation(Transactional.class);
        PlatformTransactionManager txManager = Objects.requireNonNull(this.transactionTemplate.getTransactionManager(),"PlatformTransactionManager can't be null");
        try {
            TransactionTemplate localTxTemplate = new TransactionTemplate(txManager);
            //Set transaction properties
            localTxTemplate.setReadOnly(annot.readOnly());
            localTxTemplate.setIsolationLevel(annot.isolation().value());
            localTxTemplate.setPropagationBehavior(annot.propagation().value());
            localTxTemplate.setTimeout(annot.timeout());

            //Execute instruction in transaction context
            return localTxTemplate.execute(status -> {
                try {
                    return (ActionContextData) method.get().invoke(this, context);
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage(), e);
                }
            });
        } catch (RuntimeException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception ex) {
                throw ex;
            }
            throw new Exception(cause);
        }
    }

    /**
     * Create new instance
     * @param context
     * @return
     */
    @ActionMethod(value = "create", scope = ActionType.POST)
    public ActionContextData create(final ActionContextData context) throws Exception {
            final Class clazz = getClassFromContext(context);
            context.put(DATA, clazz.getDeclaredConstructor().newInstance());

            return context;
    }

    /**
     * Save or update new record in the database
     * @param context
     * @return
     */
    @ActionMethod(value = "save", scope = ActionType.POST)
    public ActionContextData saveOrUpdate(final ActionContextData context) throws Exception {
         final Object object =  context.get(DATA);

           final Class clazz = getClassFromContext(context);
           //Convert Json String to instance of clazz
           final ObjectMapper mapper = new ObjectMapper();
           Object entity = mapper.convertValue(object, clazz);
           //Check if an instace of this entity all ready existed
          Object oldEntity = flexibleSearch.find((AbstractItem) entity);

        try {
            transactionTemplate.setReadOnly(false);
           return transactionTemplate.execute(status -> {

               Object result = null;
               try {
                   result = persistenceManager.save((AbstractItem) entity);
               } catch (ModelServiceException | IllegalAccessException | NoSuchFieldException e) {
                   throw new RuntimeException(e);
               }
               //Update data context
               context.put(DATA, result);
               return context;
           });
       } catch (RuntimeException e) {
           throw new ModelServiceException(e);
       }
     }

     @ActionMethod(value = "customfilter", scope = ActionType.POST)
     public ActionContextData customFilter(ActionContextData context) throws Exception {
        final ObjectMapper mapper = new ObjectMapper();
         final Object filterObj =   context.get(FILTER);
         FilterModel filter = mapper.convertValue(filterObj, FilterModel.class);
         //Extraction des elements de pagination
         int startIndex = Objects.nonNull(context.get(START_INDEX)) ? (int) context.get(START_INDEX) : 0;
         int nbreOfItems = Objects.nonNull(context.get(PAGESIZE)) ? (int) context.get(PAGESIZE) : -1 ;

         List data = flexibleSearch.doSearch(filter.getValue(), new HashMap<>(), startIndex, nbreOfItems);
         context.put(NBREOFITEMS, flexibleSearch.count(filter.getValue()));
         context.put(DATA, data);

         return context;
     }
    /**
     * Fetch List of items
     * @param context
     * @return
     */
     @ActionMethod(value = "fetchitems", scope = ActionType.POST)
    public ActionContextData getItems (final ActionContextData context) throws Exception {
            final Object searchObject =  context.get(SEARCH_PREDICAT);
            final ObjectMapper mapper = new ObjectMapper();
            List<SearchColumn> searchs = new ArrayList<>();
            List<String> sortRules = new ArrayList<>();

            if (Objects.nonNull(searchObject)) {
                searchs = mapper.convertValue(searchObject, new TypeReference<List<SearchColumn>>() {
                });
            }
            final Object sortObject = context.get("sort");
            if (Objects.nonNull(sortObject)) {
                sortRules = mapper.convertValue(sortObject, new TypeReference<List<String>>() {});
            }

            Map<String, DAOUtilis.OrderType> sortCriteria = new HashMap<>();
            if (Objects.nonNull(sortRules)) {
                for (String rule : sortRules) {
                    if (rule.split(":")[1].equalsIgnoreCase("ASC")) {
                        sortCriteria.put(rule.split(":")[0], DAOUtilis.OrderType.ASC);
                    } else {
                        sortCriteria.put(rule.split(":")[0], DAOUtilis.OrderType.DESC);
                    }
                }
            }
            //Initialize restriction container
            final RestrictionsContainer container = RestrictionsContainer.newInstance();

            buildPredicatSearchCriteria(searchs, container);

            //Load class of entity
            final Class clazz = getClassFromContext(context);
            //Extraction des elements de pagination
            int startIndex = Objects.nonNull(context.get(START_INDEX)) ? (int) context.get(START_INDEX) : 0;
            int nbreOfItems = Objects.nonNull(context.get(PAGESIZE)) ? (int) context.get(PAGESIZE) : -1 ;

            //Fetch all data which map the criteria
            List datas = flexibleSearch.doSearch(clazz, container, sortCriteria, new HashSet<>(), startIndex, nbreOfItems);
            //Update the application context
            context.put(DATA, datas);
            //Fetch the number of items
            context.put(NBREOFITEMS, flexibleSearch.count(clazz, container));
            //Return the context
            return context;
    }

    @ActionMethod(value = "count", scope = ActionType.POST)
    public ActionContextData countItems (final ActionContextData context) throws Exception {
             final Object searchObject =  context.get(SEARCH_PREDICAT);
             final ObjectMapper mapper = new ObjectMapper();
             List<SearchColumn> searchs = new ArrayList<>();

             if (Objects.nonNull(searchObject)) {
                 searchs = mapper.convertValue(searchObject, new TypeReference<List<SearchColumn>>() {
                 });
             }
             //Initialize restriction container
             final RestrictionsContainer container = RestrictionsContainer.newInstance();

             buildPredicatSearchCriteria(searchs, container);

             //Load class of entity
             final Class clazz = getClassFromContext(context);
             //Fetch all data which map the criteria
             Long nbreItems = flexibleSearch.count(clazz, container);
             //Update the application context
             context.put(DATA, nbreItems);
             //Return the context
             return context;
    }

    /**
     * Fetch single Item
     * @param context
     * @return
     */
    @ActionMethod(value = "fetchitem", scope = ActionType.POST)
    public ActionContextData getItem (final ActionContextData context) throws Exception {
           final Object object =  context.get(DATA);
           final Class clazz = getClassFromContext(context);
           //Convert Json String to instance of clazz
           final ObjectMapper mapper = new ObjectMapper();
           //mapper.isEnabled(SerializationFeature.FA)
           Object entity = mapper.convertValue(object, clazz);
           //Update the data context with the entity data fetch from database
           context.put(DATA, flexibleSearch.find((AbstractItem) entity));
           return context;
    }

    /**
     *
     * @param context
     * @return
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ClassNotFoundException
     */
    protected Class getClassFromContext(ActionContextData context) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ClassNotFoundException {
        final String typeCode = (String) context.get(TYPECODE);
        final Object pluginObj =  context.get(PLUGIN);

        ObjectMapper mapper = new ObjectMapper();

        PluginModel plugin = mapper.convertValue(pluginObj, PluginModel.class);

        MetaTypeModel metaType = flexibleSearch.find(new MetaTypeModel(typeCode, plugin));

        if (Objects.isNull(metaType)) {
            throw new InstantiationException(String.format("No MetaType data found for typeCode %s", typeCode));
        }

        //final String pluginId = (String) context.get(PLUGIN);
        final String className = metaType.getClassName();
       // final String plugin = Objects.nonNull(metaType.getPlugin()) ? metaType.getPlugin().getId() : null;

        final Class clazz = getClassType(plugin.getId(), className);
        return clazz;
    }

    /**
     * Delete Items or list of items
     * @param context
     * @return
     */
   @ActionMethod(value = "delete", scope = ActionType.POST)
    public ActionContextData delete (final ActionContextData context) throws Exception {

       try {
           final Object object = context.get(DATA);
           transactionTemplate.setReadOnly(false);
           return transactionTemplate.execute(status -> {
               try {
                   final Class clazz = getClassFromContext(context);
                   //Convert Json String to instance of clazz
                   final ObjectMapper mapper = new ObjectMapper();
                   persistenceManager.delete(mapper.convertValue(object, clazz));
               } catch (Exception e) {
                   throw new RuntimeException(e);
               }
               return context;
           });
       } catch (RuntimeException ex) {
           throw  new ModelServiceException(ex);
       }
   }

    /**
     *
     * @param pluginId
     * @param className
     * @return
     * @throws ClassNotFoundException
     */
    protected Class getClassType(String pluginId, String className) throws ClassNotFoundException {
        PluginWrapper pluginWrapper = null ;
        if (!StringUtils.isBlank(pluginId)) {
            pluginWrapper = pluginManager.getPlugin(pluginId);
            assert Objects.nonNull(pluginWrapper) : String.format(NO_PLUGIN_FOUND_CONTEXT_ERROR, pluginId);
        }
        //Load class of entity
        final Class clazz = ClassUtils.loadClass(pluginWrapper, className);
        return clazz;
    }

    /**
     *
     * @param searchs
     * @param container
     * @throws ClassNotFoundException
     * @throws ParseException
     */
    protected static void buildPredicatSearchCriteria(List<SearchColumn> searchs, RestrictionsContainer container) throws ClassNotFoundException, ParseException {
        if (!CollectionUtils.isEmpty(searchs)) {
            for (SearchColumn search : searchs) {
                Class type = Class.forName(search.getType());
                Object value = search.getValue();

                if (Number.class.isAssignableFrom(type)) {
                    value = NumberFormat.getNumberInstance().parse(search.getValue());
                }
                switch (search.getCond().toUpperCase()) {
                    case "EQ" :
                        container.addEq(search.getFieldName(), search.getValue());
                        break;
                    case "NOTEQ":
                        container.addNotEq(search.getFieldName(), search.getValue());
                        break;
                    case "GE" :
                        container.addGe(search.getFieldName(), (Comparable)value);
                        break;
                    case "GT" :
                        container.addGt(search.getFieldName(), (Comparable)value);
                        break;
                    case "LT" :
                        container.addLt(search.getFieldName(), (Comparable)value);
                        break;
                    case "LE" :
                        container.addLe(search.getFieldName(), (Comparable)value);
                        break;
                    case "LIKE" :
                        container.addLike(search.getFieldName(), "%"+search.getValue()+"%");
                        break;
                    case "NOTLIKE" :
                        container.addNotLike(search.getFieldName(), "%"+search.getValue()+"%");
                        break;
                    case "ISEMPTY" :
                        container.addIsEmpty(search.getFieldName(), search.getValue());
                        break;
                    case "NOTEMPTY" :
                        container.addIsNotEmpty(search.getFieldName(), search.getValue());
                        break;
                    case "ISFALSE" :
                        container.addIsFalse(search.getFieldName());
                        break;
                    case "ISTRUE" :
                        container.addIsTrue(search.getFieldName());
                        break;
                }
            }
        }
    }


}
