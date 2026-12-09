//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v3.0.2 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source. 
// Généré le : 2026.12.09 à 11:52:50 AM CET 
//


package com.teratech.jaxb.entities;

import com.isis.generated.ExplorerTree;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementDecl;
import jakarta.xml.bind.annotation.XmlRegistry;

import javax.xml.namespace.QName;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the com.isis.generated package. 
 * <p>An ObjectFactory allows you to programatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private final static QName _Actions_QNAME = new QName("http://www.isis.cm/config/isis-actions", "actions");
    private final static QName _States_QNAME = new QName("http://www.isis.cm/config/isis-states", "states");
    private final static QName _Shutcuts_QNAME = new QName("http://www.isis.cm/config/isis-shutcut", "shutcuts");
    private final static QName _ExplorerTree_QNAME = new QName("http://www.isis.cm/config/explorer-tree", "explorer-tree");
    private final static QName _Kaban_QNAME = new QName("http://www.isis.cm/config/isis-kaban", "kaban");
    private final static QName _Search_QNAME = new QName("http://www.isis.cm/config/isis-search", "search");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: com.isis.generated
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link Controllers }
     * 
     */
    public Controllers createControllers() {
        return new Controllers();
    }

    /**
     * Create an instance of {@link Services }
     * 
     */
    public Services createServices() {
        return new Services();
    }

    /**
     * Create an instance of {@link FieldType }
     * 
     */
    public FieldType createFieldType() {
        return new FieldType();
    }

    /**
     * Create an instance of {@link Controllers.Controller }
     * 
     */
    public Controllers.Controller createControllersController() {
        return new Controllers.Controller();
    }

    /**
     * Create an instance of {@link Actions }
     * 
     */
    public Actions createActions() {
        return new Actions();
    }

    /**
     * Create an instance of {@link Action }
     * 
     */
    public Action createAction() {
        return new Action();
    }

    /**
     * Create an instance of {@link Calendar }
     * 
     */
    public Calendar createCalendar() {
        return new Calendar();
    }

    /**
     * Create an instance of {@link Dashbord }
     * 
     */
    public Dashbord createDashbord() {
        return new Dashbord();
    }

    /**
     * Create an instance of {@link Charts }
     * 
     */
    public Charts createCharts() {
        return new Charts();
    }

    /**
     * Create an instance of {@link KpiCards }
     * 
     */
    public KpiCards createKpiCards() {
        return new KpiCards();
    }

    /**
     * Create an instance of {@link WorflowKpiCards }
     * 
     */
    public WorflowKpiCards createWorflowKpiCards() {
        return new WorflowKpiCards();
    }

    /**
     * Create an instance of {@link AbstractDashboardSection }
     * 
     */
    public AbstractDashboardSection createAbstractDashboardSection() {
        return new AbstractDashboardSection();
    }

    /**
     * Create an instance of {@link AbstractDashboardItem }
     * 
     */
    public AbstractDashboardItem createAbstractDashboardItem() {
        return new AbstractDashboardItem();
    }

    /**
     * Create an instance of {@link CardItem }
     * 
     */
    public CardItem createCardItem() {
        return new CardItem();
    }

    /**
     * Create an instance of {@link ChartItem }
     * 
     */
    public ChartItem createChartItem() {
        return new ChartItem();
    }

    /**
     * Create an instance of {@link BarChart }
     * 
     */
    public BarChart createBarChart() {
        return new BarChart();
    }

    /**
     * Create an instance of {@link LineChart }
     * 
     */
    public LineChart createLineChart() {
        return new LineChart();
    }

    /**
     * Create an instance of {@link DoughnutChart }
     * 
     */
    public DoughnutChart createDoughnutChart() {
        return new DoughnutChart();
    }

    /**
     * Create an instance of {@link PieChart }
     * 
     */
    public PieChart createPieChart() {
        return new PieChart();
    }

    /**
     * Create an instance of {@link ActivityLogs }
     * 
     */
    public ActivityLogs createActivityLogs() {
        return new ActivityLogs();
    }

    /**
     * Create an instance of {@link EditorArea }
     * 
     */
    public EditorArea createEditorArea() {
        return new EditorArea();
    }

    /**
     * Create an instance of {@link EditorAreaType }
     * 
     */
    public EditorAreaType createEditorAreaType() {
        return new EditorAreaType();
    }

    /**
     * Create an instance of {@link States }
     * 
     */
    public States createStates() {
        return new States();
    }

    /**
     * Create an instance of {@link Shutcuts }
     * 
     */
    public Shutcuts createShutcuts() {
        return new Shutcuts();
    }

    /**
     * Create an instance of {@link CommonType }
     * 
     */
    public CommonType createCommonType() {
        return new CommonType();
    }

    /**
     * Create an instance of {@link FormType }
     * 
     */
    public FormType createFormType() {
        return new FormType();
    }

    /**
     * Create an instance of {@link TabType }
     * 
     */
    public TabType createTabType() {
        return new TabType();
    }

    /**
     * Create an instance of {@link SubSectionType }
     * 
     */
    public SubSectionType createSubSectionType() {
        return new SubSectionType();
    }

    /**
     * Create an instance of {@link SectionType }
     * 
     */
    public SectionType createSectionType() {
        return new SectionType();
    }

    /**
     * Create an instance of {@link FilterType }
     * 
     */
    public FilterType createFilterType() {
        return new FilterType();
    }

    /**
     * Create an instance of {@link Shutcut }
     * 
     */
    public Shutcut createShutcut() {
        return new Shutcut();
    }

    /**
     * Create an instance of {@link Filters }
     * 
     */
    public Filters createFilters() {
        return new Filters();
    }

    /**
     * Create an instance of {@link Filter }
     * 
     */
    public Filter createFilter() {
        return new Filter();
    }

    /**
     * Create an instance of {@link State }
     * 
     */
    public State createState() {
        return new State();
    }

    /**
     * Create an instance of {@link com.isis.generated.ExplorerTree }
     * 
     */
    public com.isis.generated.ExplorerTree createExplorerTree() {
        return new com.isis.generated.ExplorerTree();
    }

    /**
     * Create an instance of {@link NavigationNode }
     * 
     */
    public NavigationNode createNavigationNode() {
        return new NavigationNode();
    }

    /**
     * Create an instance of {@link Kaban }
     * 
     */
    public Kaban createKaban() {
        return new Kaban();
    }

    /**
     * Create an instance of {@link Extras }
     * 
     */
    public Extras createExtras() {
        return new Extras();
    }

    /**
     * Create an instance of {@link ListView }
     * 
     */
    public ListView createListView() {
        return new ListView();
    }

    /**
     * Create an instance of {@link ListViewType }
     * 
     */
    public ListViewType createListViewType() {
        return new ListViewType();
    }

    /**
     * Create an instance of {@link Search }
     * 
     */
    public Search createSearch() {
        return new Search();
    }

    /**
     * Create an instance of {@link TemplateType }
     * 
     */
    public TemplateType createTemplateType() {
        return new TemplateType();
    }

    /**
     * Create an instance of {@link ColumnType }
     * 
     */
    public ColumnType createColumnType() {
        return new ColumnType();
    }

    /**
     * Create an instance of {@link Pattern }
     * 
     */
    public Pattern createPattern() {
        return new Pattern();
    }

    /**
     * Create an instance of {@link PatternField }
     * 
     */
    public PatternField createPatternField() {
        return new PatternField();
    }

    /**
     * Create an instance of {@link SearchField }
     * 
     */
    public SearchField createSearchField() {
        return new SearchField();
    }

    /**
     * Create an instance of {@link Context }
     * 
     */
    public Context createContext() {
        return new Context();
    }

    /**
     * Create an instance of {@link Plugin }
     * 
     */
    public Plugin createPlugin() {
        return new Plugin();
    }

    /**
     * Create an instance of {@link PluginType }
     * 
     */
    public PluginType createPluginType() {
        return new PluginType();
    }

    /**
     * Create an instance of {@link ContactType }
     * 
     */
    public ContactType createContactType() {
        return new ContactType();
    }

    /**
     * Create an instance of {@link MediasType }
     * 
     */
    public MediasType createMediasType() {
        return new MediasType();
    }

    /**
     * Create an instance of {@link DependsType }
     * 
     */
    public DependsType createDependsType() {
        return new DependsType();
    }

    /**
     * Create an instance of {@link MediaType }
     * 
     */
    public MediaType createMediaType() {
        return new MediaType();
    }

    /**
     * Create an instance of {@link DependType }
     * 
     */
    public DependType createDependType() {
        return new DependType();
    }

    /**
     * Create an instance of {@link Services.Service }
     * 
     */
    public Services.Service createServicesService() {
        return new Services.Service();
    }

    /**
     * Create an instance of {@link FieldType.Filters }
     * 
     */
    public FieldType.Filters createFieldTypeFilters() {
        return new FieldType.Filters();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Actions }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link Actions }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.isis.cm/config/isis-actions", name = "actions")
    public JAXBElement<Actions> createActions(Actions value) {
        return new JAXBElement<Actions>(_Actions_QNAME, Actions.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link States }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link States }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.isis.cm/config/isis-states", name = "states")
    public JAXBElement<States> createStates(States value) {
        return new JAXBElement<States>(_States_QNAME, States.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Shutcuts }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link Shutcuts }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.isis.cm/config/isis-shutcut", name = "shutcuts")
    public JAXBElement<Shutcuts> createShutcuts(Shutcuts value) {
        return new JAXBElement<Shutcuts>(_Shutcuts_QNAME, Shutcuts.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link com.isis.generated.ExplorerTree }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link com.isis.generated.ExplorerTree }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.isis.cm/config/explorer-tree", name = "explorer-tree")
    public JAXBElement<com.isis.generated.ExplorerTree> createExplorerTree(com.isis.generated.ExplorerTree value) {
        return new JAXBElement<com.isis.generated.ExplorerTree>(_ExplorerTree_QNAME, ExplorerTree.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Kaban }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link Kaban }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.isis.cm/config/isis-kaban", name = "kaban")
    public JAXBElement<Kaban> createKaban(Kaban value) {
        return new JAXBElement<Kaban>(_Kaban_QNAME, Kaban.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Search }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link Search }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.isis.cm/config/isis-search", name = "search")
    public JAXBElement<Search> createSearch(Search value) {
        return new JAXBElement<Search>(_Search_QNAME, Search.class, null, value);
    }

}
