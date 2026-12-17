package com.teratech.isis.services.impl;

import com.teratech.annotations.*;
import com.teratech.dao.FlexibleSearch;
import com.teratech.jaxb.entities.Action;
import com.teratech.model.PluginModel;
import com.teratech.model.settings.SettingsModel;
import com.teratech.services.DashboardDataService;
import com.teratech.utils.ReflectionUtils;
import com.teratech.jaxb.entities.*;
import com.teratech.metadata.*;
import com.teratech.model.cms.MenuItemModel;
import com.teratech.model.cms.MetaTypeModel;
import com.teratech.services.I18NService;
import com.teratech.services.JAXBService;
import com.teratech.services.MetaDataService;
import com.teratech.services.impl.JAXBServiceImpl;
import jakarta.persistence.*;
import jakarta.xml.bind.JAXBException;
import org.pf4j.PluginManager;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MetaDataServiceImpl implements MetaDataService {

    private static final Logger LOG = LoggerFactory.getLogger(MetaDataServiceImpl.class);

    private final PluginManager pluginManager;
    private JAXBService jaxbService;
    private final FlexibleSearch flexibleSearch;
    private final I18NService i18NService;
    private final DashboardDataService dashboardDataService;

    @Autowired
    public MetaDataServiceImpl(PluginManager pluginManager, FlexibleSearch flexibleSearch, I18NService i18NService, DashboardDataService dashboardDataService) {
        this.pluginManager = pluginManager;
        this.flexibleSearch = flexibleSearch;
        this.i18NService = i18NService;
        this.dashboardDataService = dashboardDataService;
        jaxbService = new JAXBServiceImpl();
    }

    /**
     * Build MetaData From Navigation Node
     * @param menuItem
     * @return
     * @throws ClassNotFoundException
     * @throws JAXBException
     */
    @Override
    public MetaData buildMetaDataFrom(MenuItemModel menuItem) throws Exception {

        //Get Type code
        MetaTypeModel metaType = (MetaTypeModel) flexibleSearch.find(new MetaTypeModel(menuItem.getType(), menuItem.getPlugin()));
        if (Objects.isNull(metaType))
            throw new IllegalArgumentException(String.format("No MetaType found for type code %s", menuItem.getType()));

        return buildMetaDataFrom(metaType);
    }




    /**
     * Build MetaData From Navigation Node
     *
     * @param metaType
     * @return
     * @throws ClassNotFoundException
     * @throws JAXBException
     */
    @Override
    public MetaData buildMetaDataFrom(MetaTypeModel metaType) throws Exception {
        PluginWrapper wrapper = null ;
        final List<String> allReadyProcess = new ArrayList<>();
        final Map<String, MetaData> createMeta = new HashMap<>();

        final String pluginid = Objects.nonNull(metaType.getPlugin()) ? metaType.getPlugin().getId() : null;
        if (StringUtils.isNotBlank(pluginid)) {
            wrapper = pluginManager.getPlugin(pluginid);

            assert Objects.nonNull(wrapper) : String.format("No Plugin found with ID %s ", pluginid);
        }
        Class clazz =  null;

        if (Objects.isNull(wrapper)) {
            clazz = Class.forName(metaType.getClassName());
        } else {
            clazz = wrapper.getPluginClassLoader().loadClass(metaType.getClassName());
        }

        return buildMetaDataFrom(clazz, metaType.getPlugin(), wrapper, metaType.getTemplate(), createMeta, allReadyProcess, true);
    }

    /**
     * Build MetaData From Class definition
     * @param clazz
     * @param wrapper
     * @param templatename
     * @param principal :
     * @return
     * @throws JAXBException
     */
    @Override
    public MetaData buildMetaDataFrom(Class clazz, PluginModel plugin, PluginWrapper wrapper, String templatename, Map<String, MetaData> createMeta, List<String> allReadyProcess, boolean principal) throws Exception {
        final MetaData metaData = new MetaData(clazz.getName(), clazz.getSimpleName().replaceFirst("Model$", ""));

        if (clazz.isAnnotationPresent(com.teratech.annotations.Action.class)) {
            com.teratech.annotations.Action annot = (com.teratech.annotations.Action) clazz.getAnnotation(com.teratech.annotations.Action.class);
            metaData.setAction(annot.value());
        }

        if (clazz.isAnnotationPresent(MetaDataConf.class)) {
            MetaDataConf annot = (MetaDataConf) clazz.getAnnotation(MetaDataConf.class);
            if (Objects.nonNull(annot.action())) {
                metaData.setAction(annot.action().value());
            }
            metaData.setCanCreate(annot.canCreate());
            metaData.setCanUpdate(annot.canUpdate());
            metaData.setCanDelete(annot.canDelete());
        }

        if (Modifier.isAbstract(clazz.getModifiers())) {
            metaData.setCanCreate(false);
            metaData.setCanDelete(false);
            metaData.setCanUpdate(false);
        }
        //Set PageSize
        setPageSize(metaData);
        final EditorAreaData editorArea = new EditorAreaData();
        metaData.setEditorarea(editorArea);
        final ListViewData listView = new ListViewData();
        metaData.setListView(listView);
        //Check if there is a template with name : templatename
        Context template = jaxbService.getTemplateFromResources(wrapper, templatename);
        //Liste des entités dejà traités
        allReadyProcess.add(clazz.getName());
        //Extract all declared fields of this class and it superclass
        List<Field> fields = getDeclaredFieldsFrom(clazz);

        if (Objects.nonNull(template)) {
            metaData.setAction(template.getAction());
            if (Objects.nonNull(template.getViewMode())) {
                metaData.setViewMode(template.getViewMode());
            }
            if (Objects.isNull(template.getDashbord())) {
                //Build ListView Data
                buildListView(plugin, wrapper, template, metaData, fields, createMeta, allReadyProcess);
                //Build EditorArea Data
                buildEditorArea(plugin, wrapper, template, metaData, fields, createMeta, allReadyProcess, principal);
                //Build Kaban View
                buildKabanView(wrapper, template, metaData);
                buildCalendarView (template, metaData);
            } else {
                //Build Dashbord View
               // dashboardDataService.buildDashboardData(wrapper, template);
            }
        } else  {
            List<Field> processFields = fields.stream().filter(f -> !Arrays.asList("stringValue", "seqnumber").contains(f.getName())).collect(Collectors.toUnmodifiableList());
            //Build Editor Area
            buildEditorArea(plugin, wrapper, clazz, metaData, processFields, createMeta, allReadyProcess, principal);
            //Build ListView Data
            buildListView(plugin, wrapper, clazz, metaData, processFields, createMeta , allReadyProcess, principal);
        }

        return metaData;
    }

    private void buildCalendarView(Context template, MetaData metaData) {
          if (Objects.nonNull(template.getCalendar())) {
              final CalendarData calendar = new CalendarData();
              calendar.setEnd_field(template.getCalendar().getEnd());
              calendar.setStart_field(template.getCalendar().getStart());
              calendar.setId_field(template.getCalendar().getId());
              calendar.setTitle_field(template.getCalendar().getTitle());
              calendar.setCategory_field(template.getCalendar().getCategory());
              metaData.setCalendarView(calendar);
          }
    }

    private void setPageSize(MetaData metaData) {
        try {
            SettingsModel settings = flexibleSearch.find(new SettingsModel("PAGE_SIZE"));
            metaData.setPageSize(Short.valueOf(settings.getValue()));
        } catch (Exception e) {
            metaData.setPageSize(Short.valueOf("20"));
        }
    }

    /**
     *
     * @param wrapper
     * @param template
     * @param metaData

    private void buildDashboard(PluginWrapper wrapper, Context template, MetaData metaData) {

        DashboardData dashboardMeta = new DashboardData();
        metaData.setDashboardView(dashboardMeta);
        Dashbord dashbord = template.getDashbord();
        dashboardMeta.setName(dashbord.getName());
        dashboardMeta.setTitle(i18NService.getMessage(wrapper, dashbord.getName()));

        if (CollectionUtils.isEmpty(dashbord.getSection()))
             return;

        for (DashboardSectionType sectionType : dashbord.getSection()) {
            SectionData sectionData = new SectionData(sectionType.getName(), i18NService.getMessage(wrapper, sectionType.getName()), sectionType.getColumns().intValue(), sectionType.isHeader());
            dashboardMeta.addSection(sectionData);
            processDashbordFields(wrapper, sectionType.getField(), sectionData);
            //Process SubType
             if (CollectionUtils.isEmpty(sectionType.getSection()))
                 continue;
             for (DashboardSubSectionType subSectionType : sectionType.getSection()) {
                  SectionData subSectionData = new SectionData(subSectionType.getName(), i18NService.getMessage(wrapper, subSectionType.getName()), subSectionType.getColumns().intValue(), subSectionType.isHeader());
                  sectionData.addSection(subSectionData);
                  processDashbordFields(wrapper, subSectionType.getField(), subSectionData);
             }
        }
    }
     */
    /**
     *
     * @param wrapper
     * @param items
     * @param sectionData
     */
    private void processDashbordFields(PluginWrapper wrapper, List<DashboardItem> items, SectionData sectionData) {
        for (DashboardItem dashboardItem : items) {
            MetaColumn column = new MetaColumn("Dashbord", dashboardItem.getName());
            sectionData.addField(column);
            column.setLabel(i18NService.getMessage(wrapper, dashboardItem.getName()));
            column.setWidget(dashboardItem.getType().value());
            int refresh = Objects.nonNull(dashboardItem.getRefresh()) ? dashboardItem.getRefresh().intValue() : 0 ;
            column.setMax(refresh);
            column.setMin(refresh);
        }
    }

    private void buildKabanView(PluginWrapper wrapper, Context template, MetaData metaData) {
        if (Objects.isNull(template)
                || Objects.isNull(template.getKaban()))
            return;
        Kaban kaban = template.getKaban();
        KabanViewData kabanViewData = new KabanViewData();
        kabanViewData.setTitleField(kaban.getTitle())
                .setSubtitleField(kaban.getSubtitle())
                .setImageField(kaban.getImage())
                .setImageLayout(Objects.nonNull(kaban.getImageLayout()) ? kaban.getImageLayout().value() : null)
                .setStatusField(kaban.getStatusField())
                .setColorField(kaban.getColorField())
                .setSortBy(kaban.getSortBy())
                .setSortDirection(Objects.nonNull(kaban.getSortDirection())? kaban.getSortDirection().value() : null)
                .setDraggable(kaban.isDraggable())
                .setHideEmptyColumns(kaban.isHideEmptyColumns());
        if (Objects.nonNull(kaban.getStates())) {
            final StatesData statesData = new StatesData();
            statesData.setField(kaban.getStates().getField());
            statesData.setVisibleWhen(kaban.getStates().getVisibleWhen());
            for (State state : kaban.getStates().getState()) {
                StatesData.StateData stateData = new StatesData.StateData(state.getCode(), i18NService.getMessage(wrapper, state.getCode()), state.getColor());
                stateData.setVisibleWhen(state.getVisibleWhen());
                statesData.addState(stateData);
            }
            kabanViewData.setStates(statesData);
        }

        if (Objects.nonNull(kaban.getExtras())) {
            for (String extraField : kaban.getExtras().getExtra()) {
                kabanViewData.addExtraField(extraField);
            }
        }

        if (Objects.nonNull(kaban.getDragAction())) {
            kabanViewData.setDraggedAction(buildActionData(wrapper, kaban.getDragAction()));
        }
        if (Objects.nonNull(kaban.getActions())) {
            for (Action action : kaban.getActions().getAction()) {
                kabanViewData.addAction(buildActionData(wrapper, action));
            }
        }

        metaData.setKabanView(kabanViewData);
    }

    private void buildEditorArea(PluginModel plugin, PluginWrapper wrapper, Class clazz, MetaData metaData, List<Field> fields, Map<String, MetaData> createMeta, List<String> allReadyProcess, boolean principal) throws Exception {
         FormData formData = new FormData();
        metaData.getEditorarea().setForm(formData);
        metaData.setFormViewTitle(i18NService.getMessage(wrapper, metaData.getTypeCode().concat(".form.title")));
        List<Field> simpleFields = fields.stream().filter(field -> !Collection.class.isAssignableFrom(field.getType())).collect(Collectors.toUnmodifiableList());
        List<Field> collectionsFields = fields.stream().filter(field -> Collection.class.isAssignableFrom(field.getType())).collect(Collectors.toUnmodifiableList());
        int index = 1 ;
        SectionData commonSection = new SectionData("hac.commons.section", i18NService.getMessage(wrapper, "hac.commons.section"), 3);
        MetaDataConf annot = null;
        if (clazz.isAnnotationPresent(MetaDataConf.class)) {
            annot = (MetaDataConf) clazz.getAnnotation(MetaDataConf.class);
        }
        if (Objects.nonNull(annot)) {
            commonSection.setColumns(annot.columns());
        }
        commonSection.setPosition(index);
        //commonSection.setTitle(i18NService.getMessage(wrapper, commonSection.));
        formData.addSection(commonSection);
        for (Field field : simpleFields) {
            MetaColumn column = new MetaColumn(field.getType().getName(), field.getName());
            column.setLabel(getMessage(wrapper, metaData, field));
            commonSection.addField(column);
            setDefaultWidget(field, column);

            setFieldContraints(field, column);
            //Case of ManyToOne
            if (field.isAnnotationPresent(ManyToOne.class)) {
                setComplexTypeField(plugin, wrapper, field, column, createMeta, allReadyProcess);
            }
        }
        //Process List fields
        /*if (principal) */{
            for (Field field : collectionsFields) {
                SectionData sectionData = new SectionData(field.getName(), i18NService.getMessage(wrapper, field.getName()), 1);

                if (Objects.nonNull(annot)) {
                    sectionData.setColumns(annot.columns());
                }
                index +=1;
                sectionData.setPosition(index);
                formData.addSection(sectionData);
                Class<?> elementType = ReflectionUtils.getGenericType(field);//getCollectionDeclaredType(field);
                MetaColumn column = new MetaColumn(elementType.getName(), field.getName());
                column.setLabel(getMessage(wrapper, metaData, field));
                setFieldContraints(field, column);
                sectionData.addField(column);
                setDefaultWidget(field, column);
                setComplexTypeField(plugin, wrapper, field, column, createMeta, allReadyProcess);
            }
        }

    }

    /**
     *
     * @param field
     * @param column
     */
    private static void setFieldContraints(Field field, MetaColumn column) {
        if (field.isAnnotationPresent(Id.class)) {
            column.setUnique(true);
            column.setPrimaryKey(true);
            column.setMandatory(true);
        } else if (field.isAnnotationPresent(Column.class)) {
            Column annot = field.getAnnotation(Column.class);
            column.setMandatory(!annot.nullable());
            column.setUnique(annot.unique());
        } else if (field.isAnnotationPresent(JoinColumn.class)) {
            JoinColumn annot = field.getAnnotation(JoinColumn.class);
            column.setMandatory(!annot.nullable());
        } else if (field.isAnnotationPresent(Nullable.class)) {
            Nullable annot = field.getAnnotation(Nullable.class);
            column.setMandatory(!annot.value());
        }
    }

    private static Class<?> getCollectionDeclaredType(Field field) {
       // System.out.println("Field name : "+field.getName());
        ParameterizedType type = (ParameterizedType) field.getGenericType();
        Class<?> elementType = (Class<?>) type.getActualTypeArguments()[0];
        return elementType;
    }

    /**
     *
     * @param metaData
     * @param fields
     */
    private void buildListView(PluginModel plugin, PluginWrapper wrapper, Class clazz, MetaData metaData, List<Field> fields, Map<String, MetaData> createMeta, List<String> allReadyProcess, boolean principal) throws Exception {
        final ListViewData listViewData = metaData.getListView();
        //Set ListEditor Title
        metaData.setListViewTitle(i18NService.getMessage(wrapper, metaData.getTypeCode().concat(".list.title")));

        List<Field> managedFields = fields.stream().filter(field -> !Collection.class.isAssignableFrom(field.getType()))
                .collect(Collectors.toUnmodifiableList());

        for (Field field : managedFields) {
            MetaColumn column = new MetaColumn(field.getType().getName(), field.getName());
            SearchColumn searchColumn = new SearchColumn(field.getType().getName(), field.getName(), null);
            listViewData.addColumn(column);
            //listViewData.addSearch(searchColumn);
            column.setLabel(getMessage(wrapper, metaData, field));
            setDefaultWidget(field, column);
            setFieldContraints(field, column);
            //Build Search Field
             listViewData.addSearch(buildSearchField(wrapper, field, metaData));
             //Specific for ManyToOne annotated field
            if (field.isAnnotationPresent(ManyToOne.class)) {
                setComplexTypeField(plugin, wrapper, field, column, createMeta, allReadyProcess);
            }
        }
    }

    /**
     *
     * @param template
     * @param meta
     * @param fields
     */
    private void buildEditorArea(PluginModel plugin, PluginWrapper wrapper, Context template, MetaData meta, List<Field> fields, Map<String, MetaData> createMeta, List<String> allReadyProcess, boolean principal) throws Exception {
        //Fields use to build Table column
        final EditorAreaData editorArea = meta.getEditorarea();

        if (Objects.isNull(template)
            || Objects.isNull(template.getEditorArea())
            ||  Objects.isNull(template.getEditorArea().getComponent())) {//Not editorErea for this template
            return;
        }
        //add editor title
        meta.setFormViewTitle(i18NService.getMessage(wrapper, meta.getTypeCode().concat(".form.title")));
        EditorArea editor = template.getEditorArea();
        meta.setCanCreate(editor.isCreate());
        meta.setCanUpdate(editor.isUpdate());
        meta.setCanDelete(editor.isDelete());
        meta.setCreateOnField(editor.isCreateOnField());
        meta.setActiveFollower(editor.isFollower());
        meta.setActiveFileLink(editor.isFilelink());
        meta.setSearchKey(editor.getSearchKey());
        //Build Common Form
        FormData commonForm = new FormData();
        editorArea.setForm(commonForm);
        CommonType commonType = editor.getComponent().getCommon();
        if (Objects.nonNull(commonType)) {
            FormType formType = commonType.getForm();
            buildForm(plugin, wrapper, meta, commonForm, formType, fields, createMeta, allReadyProcess, principal);
        }
        //Process of Tab Component
        if (!CollectionUtils.isEmpty(editor.getComponent().getTab())) {
            for (TabType tabType : editor.getComponent().getTab()) {
                //TODO build tabe type name
                TabData tabData = new TabData(tabType.getName(), i18NService.getMessage(wrapper, tabType.getName()));
                editorArea.addTab(tabData);
                buildTab(plugin, wrapper, meta, tabData, tabType, fields, createMeta, allReadyProcess, principal);
            }
        }
        buildActionsData(wrapper, editor, editorArea);
        buildShutcutsData(wrapper, editor, editorArea);
        buildStatesData(wrapper, editor, editorArea);
    }

    /**
     *
     * @param wrapper
     * @param editor
     * @param editorArea
     */
    private void buildActionsData(PluginWrapper wrapper, EditorArea editor, EditorAreaData editorArea) {
        if (Objects.nonNull(editor.getActions())
          && !CollectionUtils.isEmpty(editor.getActions().getAction())) {
            final ActionsData actionsData = new ActionsData();
            actionsData.setVisibleWhen(editor.getActions().getVisibleWhen());

            for (Action action : editor.getActions().getAction()) {
                ActionData actionData = buildActionData(wrapper, action);
                if (actionData.isValidate()) {
                    actionsData.addAction(actionData);
                }
            }
            editorArea.setActions(actionsData);
        }
    }

    /**
     *
     * @param wrapper
     * @param editor
     * @param editorArea
     */
    private void buildStatesData(PluginWrapper wrapper, EditorArea editor, EditorAreaData editorArea) {

        if (Objects.nonNull(editor.getStates())) {
            final StatesData statesData = new StatesData();
            statesData.setField(editor.getStates().getField());
            statesData.setVisibleWhen(editor.getStates().getVisibleWhen());
            for (State state : editor.getStates().getState()) {
                StatesData.StateData stateData = new StatesData.StateData(state.getCode(), i18NService.getMessage(wrapper, state.getCode()), state.getColor());
                stateData.setVisibleWhen(state.getVisibleWhen());
                statesData.addState(stateData);
            }
            editorArea.setStates(statesData);
        }
    }

    /**
     * Build the shutcuts components
     * @param wrapper
     * @param editor
     * @param editorArea
     */
    private void buildShutcutsData(PluginWrapper wrapper, EditorArea editor, EditorAreaData editorArea) {
        if (Objects.nonNull(editor.getShutcuts())) {
            final ShutCutsData shutCutsData = new ShutCutsData();
            shutCutsData.setVisibleWhen(editor.getShutcuts().getVisibleWhen());
            editorArea.setShutcuts(shutCutsData);
            for (Shutcut shutcut : editor.getShutcuts().getShutcut()) {
                ShutCutData shutcutData = new ShutCutData(shutcut.getCode(), 0, shutcut.getIcon());
                shutcutData.setType(shutcut.getType());
                shutcutData.setLabel(i18NService.getMessage(wrapper, shutcut.getCode()));
                shutcutData.setViewMode(shutcut.getViewMode().value());
                shutcutData.setVisibleWhen(shutcut.getVisibleWhen());
                if (Objects.nonNull(shutcut.getColor())) {
                    shutcutData.setColor(shutcut.getColor().value());
                }
                //Process of filters
                if (Objects.nonNull(shutcut.getFilters())) {
                   final List<Filter> filters = shutcut.getFilters().getFilter().stream().filter(filter -> Objects.nonNull(filter.getNature())
                            && Objects.nonNull(filter.getType()) && Objects.nonNull(filter.getOperator())
                            && StringUtils.isNotBlank(filter.getSource()) && StringUtils.isNotBlank(filter.getTarget()))
                           .collect(Collectors.toList());
                    for (Filter filter : shutcut.getFilters().getFilter()) {
                       FilterData data = new FilterData(filter.getSource(), filter.getTarget(), filter.getOperator().value());
                       data.setNature(filter.getNature().value());
                       data.setType(filter.getType().value());
                       shutcutData.addFilter(data);
                    }
                }
                shutCutsData.addShutcut(shutcutData);
            }
        }
    }

    /**
     *
     * @param wrapper
     * @param tabData
     * @param tabType
     * @param fields
     */
    private void buildTab(PluginModel plugin, PluginWrapper wrapper, MetaData meta, TabData tabData, TabType tabType, List<Field> fields, Map<String, MetaData> createMeta, List<String> allReadyProcess, boolean principal) throws Exception {
             FormData formData = new FormData();
             tabData.setForm(formData);
             buildForm(plugin, wrapper, meta, formData, tabType.getForm(), fields, createMeta, allReadyProcess, principal);
    }

    /**
     * Build Form form FormType
     * @param formData
     * @param formType
     * @param fields
     */
    private void buildForm(PluginModel plugin, PluginWrapper wrapper, MetaData meta, FormData formData, FormType formType, List<Field> fields, Map<String, MetaData> createMeta, List<String> allReadyProcess, boolean principal) throws Exception {
         //System.out.println(String.format("----------MetaDataServiceImpl.buildForm ------------------ %s", formType.getSection().size()));
        formType.getSection().sort(new Comparator<SectionType>() {
            @Override
            public int compare(SectionType o1, SectionType o2) {
                return Long.compare(o1.getPosition(), o2.getPosition());
            }
        });
        for (SectionType sectionType : formType.getSection()) {
             SectionData sectionData = new SectionData(sectionType.getName(), sectionType.getName(), sectionType.getColumns().intValue());
             sectionData.setVisibleWhen(sectionType.getVisibleWhen());
             formData.addSection(sectionData);
             buildSection(plugin, wrapper, meta, sectionData, sectionType, fields, createMeta, allReadyProcess, principal);
         }
    }

    /**
     * Build Section
     * @param sectionData
     * @param sectionType
     * @param fields
     */
    private void buildSection(PluginModel plugin, PluginWrapper wrapper, MetaData meta, SectionData sectionData, SectionType sectionType, List<Field> fields, Map<String, MetaData> createMeta, List<String> allReadyProcess, boolean principal) throws Exception {
            buildSubsectionType(plugin, wrapper, meta, sectionData, sectionType, fields, createMeta, allReadyProcess, principal);

            if (Objects.nonNull(sectionType)
                    && !CollectionUtils.isEmpty(sectionType.getSection())) {
                sortSections(sectionType);
                for (SubSectionType subSectionType : sectionType.getSection()) {
                    SectionData subSectionData = new SectionData(sectionType.getName(), sectionType.getName(), subSectionType.getColumns().intValue());
                    sectionData.addSection(subSectionData);
                    buildSubsectionType(plugin, wrapper, meta, subSectionData, subSectionType, fields, createMeta, allReadyProcess, principal);
                }
            }
    }

    private static void sortSections(SectionType sectionType) {
        sectionType.getSection().sort(new Comparator<SubSectionType>() {
            @Override
            public int compare(SubSectionType o1, SubSectionType o2) {
                return Long.compare(o1.getPosition(), o2.getPosition());
            }
        });
    }

    /**
     *
     * @param sectionData
     * @param sectionType
     * @param fields
     */
    private void buildSubsectionType(PluginModel plugin, PluginWrapper wrapper, MetaData meta, SectionData sectionData, SubSectionType sectionType, List<Field> fields, Map<String, MetaData> createMeta, List<String> allReadyProcess, boolean principal) throws Exception {
        sectionData.setColumns(sectionType.getColumns().intValue());
        sectionData.setHeader(sectionType.isHeader());
        sectionData.setName(sectionType.getName());
        sectionData.setVisibleWhen(sectionType.getVisibleWhen());
        //TODO : build sectionData title
        sectionData.setTitle(i18NService.getMessage(wrapper, sectionData.getName()));
        Map<String, FieldType> fieldTypeMap = sectionType.getField().stream().collect(Collectors.toMap(FieldType::getQualifier, fieldType -> fieldType));
        final Set<String> managedFieldNames = fieldTypeMap.keySet();
        List<Field> managedFields =  fields.stream().filter(field -> managedFieldNames.contains(field.getName())).collect(Collectors.toUnmodifiableList());
        //System.out.println("buildSubsectionType "+" section name : "+sectionData.getName()+"  : "+managedFields.size());

        for (Field field : managedFields) {
            final MetaColumn column = new MetaColumn(field.getType().getName(), field.getName());
            //TODO Label of
            column.setLabel(getMessage(wrapper, meta, field));
            if(Collection.class.isAssignableFrom(field.getType()))
                //column.setType(getCollectionDeclaredType(field).getName());
                column.setType(ReflectionUtils.getGenericType(field).getName());

            sectionData.addField(column);
            setDefaultWidget(field, column);
            setFieldContraints(field, column);

            FieldType fieldType = fieldTypeMap.get(field.getName());
            column.setVisibleWhen(fieldType.getVisibleWhen());
            column.setDependsOn(fieldType.getDependsOn());
            column.setSequence((short) fieldType.getPosition());
            if (Objects.nonNull(fieldType.getWidget())) {
                column.setWidget(fieldType.getWidget().value());
            }
            column.setEditable(fieldType.isEditable());
            column.setUpdatable(fieldType.isUpdatable());
            column.setDeletable(fieldType.isDeletable());
            column.setDependsOn(fieldType.getDependsOn());
            //column.setVisibleWhen(fieldType.getVisibleWhen());
            //Gestion des actions
            if (Objects.nonNull(fieldType.getActions())) {
                    final ActionsData actionsData = new ActionsData();
                    actionsData.setVisibleWhen(fieldType.getActions().getVisibleWhen());
                    column.setActions(actionsData);
                    for (Action action : fieldType.getActions().getAction()) {
                        ActionData actionData = buildActionData(wrapper, action);

                        if (actionData.isValidate()) {
                            actionsData.addAction(actionData);
                        }
                    }
            }
            /*if (principal)*/ {//This is done just for the principal
                if (field.isAnnotationPresent(ManyToOne.class)
                        || field.isAnnotationPresent(OneToMany.class)
                        || field.isAnnotationPresent(ManyToMany.class)
                        || field.isAnnotationPresent(OneToOne.class)) {
                    setComplexTypeField(plugin, wrapper, field, column, createMeta, allReadyProcess);
                }
            }
            //TODO Traitement des filters

            if (Objects.nonNull(fieldType.getFilters())
               && !CollectionUtils.isEmpty(fieldType.getFilters().getFilter())) {
                for (FilterType filterType : fieldType.getFilters().getFilter()) {
                    if (Objects.nonNull(filterType.getOperator())) {
                        FilterData filter = new FilterData(filterType.getSource(), filterType.getValue(), filterType.getOperator().value());
                       column.addFilter(filter);
                    }//End if (Objects.nonNull(filterType.getOperator()))
                }
            }
        }
    }

    /***
     *
     * @param action
     * @return
     */
    private  ActionData buildActionData(PluginWrapper wrapper, Action action) {
        ActionData actionData = new ActionData(i18NService.getMessage(wrapper, action.getCode()) , action.getCode(), action.getIcon());
        actionData.setType(action.getType().value());
        if (Objects.nonNull(action.getColor())) {
            actionData.setColor(action.getColor().value());
        }
        actionData.setOpeation(action.getOperation().value());
        actionData.setPosition(action.getPosition().value());
        actionData.setAction(action.getAction());
        actionData.setMethod(action.getMethod());
        actionData.setAskconfirmation(action.isAskconfirmation());
        actionData.setTypeCode(action.getTypeCode());
        actionData.setVisibleWhen(action.getVisibleWhen());
        if (StringUtils.isNotBlank(action.getMessageKey())) {
            actionData.setConfirmMessage(i18NService.getMessage(wrapper, action.getMessageKey()));
        }
        return actionData;
    }

    /**
     * @param template
     * @param meta
     * @param fields
     */
    private void buildListView(PluginModel plugin, PluginWrapper wrapper, Context template, MetaData meta, List<Field> fields, Map<String, MetaData> createMeta, List<String> allReadyProcess) throws Exception {
        //Fields use to build Table column
        final List<Field> managedFields = new ArrayList<>();
        Map<String, ColumnType> columnsTypeMap = new HashMap();
        Map<String, SearchField> searchColumnMap = new HashMap();

        //If template is define the template config take the lead
        if (Objects.isNull(template)
                || Objects.isNull(template.getListView())
                || Objects.isNull(template.getListView().getList())
                || CollectionUtils.isEmpty(template.getListView().getList().getColumn())) {
            return; //No ListView for this metadata
        }
        //Build the list of template column
        columnsTypeMap = template.getListView().getList().getColumn().stream().collect(Collectors.toMap(ColumnType::getQualifier,
                columnType -> columnType));

        if (Objects.nonNull(template.getListView().getSearch())
            && !CollectionUtils.isEmpty(template.getListView().getSearch().getField())) {
            searchColumnMap = template.getListView().getSearch().getField().stream().collect(Collectors.toMap(SearchField::getName, val -> val));
        }

        final Set<String> columnsTypeNameKeys = columnsTypeMap.keySet();

        for (ColumnType columnType : template.getListView().getList().getColumn()) {
            //if (!columnType.isShow())
              //  continue;
            managedFields.addAll(fields.stream()
                    .filter(field -> field.getName().equalsIgnoreCase(columnType.getQualifier()))
                    .collect(Collectors.toUnmodifiableList()));
        }

        ListViewData listView = meta.getListView();
        //Set ListEditor Title
        meta.setListViewTitle(i18NService.getMessage(wrapper, meta.getTypeCode().concat(".list.title")));
        //managedColumns contains ListView Columns or class columns
        for (Field field : managedFields) {
            MetaColumn column = buildListColumn(field, columnsTypeMap);
            column.setLabel(getMessage(wrapper, meta, field));
            listView.addColumn(column);
            setFieldContraints(field, column);
            //setDefaultWidget(field, column);
            if (column.getSearch()) {
                listView.addSearch(buildSearchField(wrapper, field, meta));
            }
            if (field.isAnnotationPresent(ManyToOne.class)) {
                setComplexTypeField(plugin, wrapper, field, column, createMeta, allReadyProcess);
            }

        }

        //Build Action List
        if (Objects.nonNull(template.getListView().getActions())) {
            Actions actions = template.getListView().getActions();
            final ActionsData actionsData = new ActionsData();
            actionsData.setVisibleWhen(actions.getVisibleWhen());
            listView.setActions(actionsData);
            for (Action action : template.getListView().getActions().getAction()) {
                ActionData actionData = buildActionData(wrapper, action);
                if (actionData.isValidate()) {
                    actionsData.addAction(actionData);
                }
            }
        }

    }

    private String getMessage(PluginWrapper wrapper, MetaData meta, Field field) {
        return i18NService.getMessage(wrapper, meta.getTypeCode().concat(".").concat(field.getName()));
    }

    /**
     *
     * @param wrapper
     * @param field
     * @param column
     * @throws JAXBException
     */
    private void setComplexTypeField(PluginModel plugin, PluginWrapper wrapper, Field field, MetaColumn column, Map<String, MetaData> createMeta, List<String> allReadyProcess) throws Exception {
        Class fieldClass = field.getType();

        if (Collection.class.isAssignableFrom(fieldClass)) {
            fieldClass = ReflectionUtils.getGenericType(field);//getCollectionDeclaredType(field);
        }

        if (allReadyProcess.contains(fieldClass.getName())) {//Sto processing this field was previously process
            column.setMeta(createMeta.get(fieldClass.getName()));
            return;
        }
        allReadyProcess.add(fieldClass.getName());

        String typeCode = fieldClass.getSimpleName().replaceFirst("Model$", "");
        MetaTypeModel metaType = null ;
        String fieldtemplate = null;
        String fieldPluginId = null;

        try {
              metaType = flexibleSearch.find(new MetaTypeModel(typeCode, plugin));
              fieldtemplate = metaType.getTemplate();
              fieldPluginId = Objects.nonNull(metaType.getPlugin()) ? metaType.getPlugin().getId() :  null;
        } catch (Exception e) {
            WCMS wcms = fieldClass.isAnnotationPresent(WCMS.class) ? (WCMS) fieldClass.getAnnotation(WCMS.class) : null;
            fieldtemplate = Objects.nonNull(wcms) ? wcms.template() : null;
            fieldPluginId = Objects.nonNull(wcms) ? wcms.plugin() : null;

        }

        PluginWrapper fieldWrapper = wrapper;
        if (StringUtils.isNotBlank(fieldPluginId)) {
            fieldWrapper = pluginManager.getPlugin(fieldPluginId);
        }
        getWcms result = new getWcms(fieldtemplate, fieldWrapper);
        MetaData meta = buildMetaDataFrom(fieldClass, plugin, result.fieldWrapper(), result.templatename(), createMeta, allReadyProcess, false);
        column.setMeta(meta);
        createMeta.put(fieldClass.getName(), meta);
    }

    /**
     * Record which map wrapper and templatename
     * @param templatename
     * @param fieldWrapper
     */
    private record getWcms(String templatename, PluginWrapper fieldWrapper) {
    }

    /**
     *
     * @return
     */
    private SearchColumn buildSearchField(PluginWrapper wrapper, Field field, MetaData meta) {
        return new SearchColumn(field.getType().getName(), getMessage(wrapper, meta, field),field.getType().getName());
    }

    /**
     *
     * @param field
     * @param columnsTypeMap
     * @return
     */
    private static MetaColumn buildListColumn(Field field, Map<String, ColumnType> columnsTypeMap) {
        MetaColumn column = new MetaColumn(field.getType().getName(), field.getName());
        setDefaultWidget(field, column);

        if (columnsTypeMap.containsKey(field.getName())) {//Use the template declaration
            ColumnType columnType = columnsTypeMap.get(field.getName());

            if (Objects.nonNull(columnType.getWidget())) {
                column.setWidget(columnType.getWidget().value());
            }
            column.setSearch(columnType.isSearch());
            column.setSequence((short) columnType.getPosition());
            column.setEditable(columnType.isEditable());
            column.setUpdatable(columnType.isUpdatable());
            column.setShow(columnType.isShow());

            if (Objects.nonNull(columnType.getPattern()) && CollectionUtils.isEmpty(columnType.getPattern().getField())) {
                PatternData pattern = new PatternData(columnType.getPattern().getSeparator(), columnType.getPattern().getField().stream()
                        .map(patternField -> patternField.getName()).collect(Collectors.toUnmodifiableList()));
                column.setPattern(pattern);
            }
        }
        return column;
    }

    /**
     *
     * @param field
     * @param column
     */
    private static void setDefaultWidget(Field field, MetaColumn column) {
        //Set defalt Many to one widget
        if (field.isAnnotationPresent(ManyToOne.class)) {
            column.setWidget("manytoone");
        }
        if (field.isAnnotationPresent(OneToMany.class)) {
            column.setWidget("onetomany");
        }
        if (field.isAnnotationPresent(ManyToMany.class)) {
            column.setWidget("manytomany");
        }
        if (Arrays.asList(int.class, short.class, long.class, double.class, float.class, double.class, Long.class, Integer.class
        , Short.class, BigDecimal.class, Float.class, Double.class, BigInteger.class).contains(field.getType()))
            column.setWidget("number");
       else if (field.getType().isAssignableFrom(LocalDate.class))
            column.setWidget("date");
        else if (field.getType().isAssignableFrom(LocalDateTime.class))
            column.setWidget("datetime-local");
        else if (field.getType().isAssignableFrom(Boolean.class)
                || field.getType().equals(boolean.class))
            column.setWidget("switch");
        else if (field.isAnnotationPresent(Media.class))
            column.setWidget("media");
        else if (field.isAnnotationPresent(Image.class))
            column.setWidget("image");
        else if (field.isAnnotationPresent(File.class))
            column.setWidget("file");
        else if (field.isAnnotationPresent(Combobox.class))
            column.setWidget("combobox");
        else if (field.isAnnotationPresent(Password.class))
            column.setWidget("password");
        else if (field.getType().isAssignableFrom(String.class))
            column.setWidget("text");

    }


    /**
     *
     * @param clazz
     * @return  All declared fields for clazz and all it direct and undirect parent
     */
    private static List<Field> getDeclaredFieldsFrom(Class clazz) {
        List<Field> fields = new ArrayList<>();
        Class currentClass = clazz;
        while (!Object.class.equals(currentClass)) {
            Field[] declaredFields = currentClass.getDeclaredFields();
            for (Field field : declaredFields) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    fields.add(field);
                }
            }
            currentClass = currentClass.getSuperclass();
        }
        return fields;
    }
}
