package com.teratech.isis.actions;

import com.teratech.actions.AbstractAction;
import com.teratech.actions.annotations.Action;
import com.teratech.actions.annotations.ActionMethod;
import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.exceptions.ApplicationException;
import com.teratech.exceptions.ModelServiceException;
import com.teratech.jaxb.*;
import com.teratech.jaxb.Process;
import com.teratech.metadata.ActionContextData;
import com.teratech.model.cms.ActionType;
import com.teratech.model.definition.*;
import com.teratech.services.I18NService;
import com.teratech.services.JAXBService;
import com.teratech.services.impl.JAXBServiceImpl;
import com.teratech.utils.ApplicationConstans;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;
import org.apache.commons.lang.StringUtils;
import org.jspecify.annotations.NonNull;
import org.pf4j.PluginManager;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import javax.xml.datatype.Duration;
import javax.xml.datatype.XMLGregorianCalendar;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.teratech.exceptions.ApplicationException.*;

@Action("workflowDefAction")
public class WorkflowDefAction extends AbstractAction {
    public static final Logger LOGGER = LoggerFactory.getLogger(WorkflowDefAction.class);
    protected final JAXBService jaxbService = new JAXBServiceImpl();
    protected final I18NService i18NService;

    /**
     *
     * @param pluginManager
     * @param flexibleSearch
     * @param persistenceManager
     * @param transactionTemplate
     */
    protected WorkflowDefAction(PluginManager pluginManager, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate, I18NService i18NService) {
        super(pluginManager, flexibleSearch, persistenceManager, transactionTemplate);
        this.i18NService = i18NService;
    }

    @ActionMethod(value = "validate", scope = ActionType.POST)
    @Transactional
    public ActionContextData validate (ActionContextData context) throws Exception {
        final WorkflowDefModel workflowDef = getWorkflowDefModel(context);

        if (Objects.nonNull(workflowDef.getState())
          && workflowDef.getState().getCode().equals(WorkflowDefState.LOAD.getCode())) {
            throw new ApplicationException(NOT_ACCEPTABLE, i18NService.getMessage("error.workflowdef.illegalstate"));
        }
        final Process businessProcess = getBusinessProcessFromDataContext(workflowDef);
        try {
            validate (businessProcess);
            workflowDef.setState(flexibleSearch.find(WorkflowDefState.VALID));
            workflowDef.setResult(StringUtils.EMPTY);
        } catch (ApplicationException exception) {
            workflowDef.setState(flexibleSearch.find(WorkflowDefState.INVALID));
            workflowDef.setResult(exception.getMessage());
        }
        persistenceManager.save(workflowDef);
        context.put(ApplicationConstans.Actions.DATA, workflowDef);
        return  context;
    }

    @Transactional
    @ActionMethod(value = "unload", scope = ActionType.POST)
    public ActionContextData unload (ActionContextData context) throws Exception {
        final WorkflowDefModel workflowDef = getWorkflowDefModel(context);

        if (Objects.nonNull(workflowDef.getState())
          &&  !workflowDef.getState().getCode().equals(WorkflowDefState.LOAD.getCode())) {
            throw new ApplicationException(NOT_ACCEPTABLE, i18NService.getMessage("error.workflowdef.illegalstate03"));
        }
        //Clean SequenceFlow
        final String cleanSequenceFlow = "DELETE FROM SequenceFlowDefModel seq WHERE seq.workflow.id = :workflowId ";
        persistenceManager.executeUpdate(cleanSequenceFlow, Map.of("workflowId", workflowDef.getId()));
        final String cleanTasks = "DELETE FROM TaskDefModel task WHERE task.workflow.id = :workflowId ";
        persistenceManager.executeUpdate(cleanTasks, Map.of("workflowId", workflowDef.getId()));
        workflowDef.setState(flexibleSearch.find(WorkflowDefState.UNLOAD));
        persistenceManager.save(workflowDef);
        context.put(ApplicationConstans.Actions.DATA, workflowDef);
        return context;
    }

    @ActionMethod(value = "load", scope = ActionType.POST)
    @Transactional
    public ActionContextData load (ActionContextData context) throws Exception {
        final WorkflowDefModel workflowDef = getWorkflowDefModel(context);

        if (Objects.nonNull(workflowDef.getState()) && workflowDef.getState().getCode().equals(WorkflowDefState.LOAD.getCode())) {
            throw  new ApplicationException(NOT_ACCEPTABLE, i18NService.getMessage("error.workflowdef.illegalstate02"));
        }
        final Process businessProcess = getBusinessProcessFromDataContext(workflowDef);
        try {
            validate (businessProcess);
        } catch (ApplicationException exception) {
            workflowDef.setState(flexibleSearch.find(WorkflowDefState.INVALID));
            workflowDef.setResult(exception.getMessage());
            persistenceManager.save(workflowDef);
            context.put(ApplicationConstans.Actions.DATA, workflowDef);
            return  context;
        }
        //Creation de toutes les tâches
        //Build all task nodes
        List<JAXBElement> taskNodes = businessProcess.getStartEventOrUserTaskOrServiceTask().stream()
                .filter(jabx -> !(jabx.getValue() instanceof SequenceFlow))
                .collect(Collectors.toUnmodifiableList());
        for (JAXBElement jaxb : taskNodes) {
            processNodeElement(jaxb, workflowDef);
            processUserTaskElements(jaxb, workflowDef);
            processServiceTaskElements(jaxb, workflowDef);
            processGateway(jaxb, workflowDef);
            processTimerEvents(jaxb, workflowDef);
            processIntermediateCatchEvent(jaxb, workflowDef);
            processBoundaryEvents(jaxb, workflowDef);
        }
        //Extract sequence nodes
        List<SequenceFlow> sequenceFlows = businessProcess.getStartEventOrUserTaskOrServiceTask()
                .stream().filter(jaxb -> jaxb.getValue() instanceof SequenceFlow)
                .map(jaxb -> (SequenceFlow) jaxb.getValue())
                .collect(Collectors.toUnmodifiableList());
        //Process sequenceFlow Node
        processSequenceFlow(sequenceFlows, workflowDef);
        workflowDef.setState(flexibleSearch.find(WorkflowDefState.LOAD));
        workflowDef.setResult(StringUtils.EMPTY);
        persistenceManager.save(workflowDef);
        context.put(ApplicationConstans.Actions.DATA, workflowDef);

        return  context;
    }

    /**
     *
     * @param sequenceFlows
     * @param workflowDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private void processSequenceFlow(List<SequenceFlow> sequenceFlows, WorkflowDefModel workflowDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        for (SequenceFlow sequenceFlow : sequenceFlows) {
            SequenceFlowDefModel sequenceFlowDef = new SequenceFlowDefModel(sequenceFlow.getId());
            sequenceFlowDef.setCondition(sequenceFlow.getCondition());
            sequenceFlowDef.setStandard(sequenceFlow.isDefault());
            sequenceFlowDef.setSourceRef(flexibleSearch.find(new TaskDefModel(getAttachedToRef(sequenceFlow.getSourceRef()))));
            sequenceFlowDef.setTargetRef(flexibleSearch.find(new TaskDefModel(getAttachedToRef(sequenceFlow.getTargetRef()))));
            sequenceFlowDef.setWorkflow(workflowDef);
            LOGGER.info(sequenceFlow.toString());
            persistenceManager.save(sequenceFlowDef);
        }
    }

    /**
     *
     * @param jaxb
     * @param workflowDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private void processBoundaryEvents(JAXBElement jaxb, WorkflowDefModel workflowDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        if (jaxb.getValue() instanceof BoundaryEvent boundaryEvent) {
             TaskDefModel taskDef = new TaskDefModel(boundaryEvent.getId(), boundaryEvent.getName());
             taskDef.setAttachedToRef(getAttachedToRef(boundaryEvent.getAttachedToRef()));
             taskDef.setCancelActivity(boundaryEvent.isCancelActivity());
             taskDef.setTaskType(flexibleSearch.find(TaskTypeModel.BOUNDARYEVENT));
             setEventType(boundaryEvent.getMessageEventDefinition(), boundaryEvent.getSignalEventDefinition(), boundaryEvent.getTimerEventDefinition(),  taskDef);
             taskDef.setWorkflow(workflowDef);
             persistenceManager.save(taskDef);
        }
    }

    private String getAttachedToRef (Object task) {
        if(task instanceof Node)
                return ((Node)task).getId();
        else if(task instanceof UserTask)
                return ((UserTask)task).getId();
        else if(task instanceof ServiceTask)
                return ((ServiceTask)task).getId();
        else if(task instanceof Gateway)
                return ((Gateway)task).getId();
        else if(task instanceof TimerEvent)
                return ((TimerEvent)task).getId();
        else if (task instanceof TimerEvent) {
            return ((TimerEvent)task).getId();
        } else if (task instanceof IntermediateCatchEvent) {
            return ((IntermediateCatchEvent)task).getId();
        } else if (task instanceof BoundaryEvent) {
            return ((BoundaryEvent)task).getId();
        }
        return null;
    }


    /**
     *
     * @param jaxb
     * @param workflowDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private void processIntermediateCatchEvent(JAXBElement jaxb, WorkflowDefModel workflowDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        if (jaxb.getValue() instanceof IntermediateCatchEvent catchEvent) {
            TaskDefModel taskDef = new TaskDefModel(catchEvent.getId(), catchEvent.getName());
            taskDef.setTaskType(flexibleSearch.find(TaskTypeModel.INTERMEDIATECATCHEVENT));
            setEventType(catchEvent.getMessageEventDefinition(), catchEvent.getSignalEventDefinition(), catchEvent.getTimerEventDefinition(), taskDef);
            taskDef.setWorkflow(workflowDef);
            persistenceManager.save(taskDef);
        }
    }

    /**
     *
     * @param messageDefinition
     * @param signalDefinition
     * @param timerDefinition
     * @param taskDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    private void setEventType(MessageDefinition messageDefinition, SignalDefinition signalDefinition, TimerDefinition timerDefinition, TaskDefModel taskDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        if (Objects.nonNull(messageDefinition)) {
            taskDef.setMessageRef(messageDefinition.getMessageRef());
            taskDef.setCorrelationKey(messageDefinition.getCorrelationKey());
            taskDef.setEventType(flexibleSearch.find(EventTypeModel.MESSAGEEVENT));
        } else if (Objects.nonNull(signalDefinition)) {
            taskDef.setSignalRef(signalDefinition.getSignalRef());
            taskDef.setEventType(flexibleSearch.find(EventTypeModel.SIGNALVENT));
        } else if (Objects.nonNull(timerDefinition)) {
            taskDef.setEventType(flexibleSearch.find(EventTypeModel.TIMEEVENT));
            setTimerDefinition(timerDefinition.getTimeDate(), timerDefinition.getTimeDuration(), timerDefinition.getTimeCycle(), taskDef);
        }
    }

    /**
     *
     * @param jaxb
     * @param workflowDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private void processTimerEvents(JAXBElement jaxb, WorkflowDefModel workflowDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        if (jaxb.getValue() instanceof TimerEvent timerEvent) {
            TaskDefModel taskDef = new TaskDefModel(timerEvent.getId(), timerEvent.getName());
            TaskTypeModel taskType = flexibleSearch.find(TaskTypeModel.TIMEREVENT);
            taskDef.setTaskType(taskType);
            setTimerDefinition(timerEvent.getTimeDate(), timerEvent.getTimeDuration(), timerEvent.getTimeCycle(), taskDef);
            taskDef.setWorkflow(workflowDef);
            persistenceManager.save(taskDef);
        }
    }

    /**
     *
     * @param calendar
     * @param duration
     * @param cronExpression
     * @param taskDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    private void setTimerDefinition(XMLGregorianCalendar calendar, Duration duration, String cronExpression , TaskDefModel taskDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        TimerCycleModel timerCycle = null;
        if (Objects.nonNull(calendar)) {
            timerCycle = TimerCycleModel.DATE;
            taskDef.setDueDate(LocalDateTime.of(calendar.getYear(), calendar.getMonth(), calendar.getDay(), calendar.getHour(), calendar.getMinute(), calendar.getSecond()));
        } else if (Objects.nonNull(duration)) {
            timerCycle = TimerCycleModel.DURATION;
            taskDef.setDuration((int) java.time.Duration.parse(duration.toString()).getSeconds());
        } else if (StringUtils.isNotBlank(cronExpression)) {
            timerCycle = TimerCycleModel.CYCLE;
            taskDef.setTimeExpression(cronExpression);
        }
        timerCycle = flexibleSearch.find(timerCycle);
        taskDef.setCycle(timerCycle);
    }

    /**
     *
     * @param jaxb
     * @param workflowDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private void processGateway(JAXBElement jaxb, WorkflowDefModel workflowDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        if ( jaxb.getValue() instanceof Gateway gateway) {
              TaskDefModel taskDefModel = new TaskDefModel(gateway.getId(), gateway.getName());
              TaskTypeModel taskType = TaskTypeModel.EXCLUSIVEGATEWAY;
              if (jaxb.getName().getLocalPart().equals("parallelGateway")) {
                  taskType = TaskTypeModel.PARALLELGATEWAY;
              }
              taskType = flexibleSearch.find(taskType);
              taskDefModel.setTaskType(taskType);
              taskDefModel.setWorkflow(workflowDef);
              persistenceManager.save(taskDefModel);
        }
    }

    /**
     *
     * @param jaxb
     * @param workflowDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private void processServiceTaskElements(JAXBElement jaxb, WorkflowDefModel workflowDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        if (jaxb.getValue() instanceof ServiceTask serviceTask) {
            TaskDefModel taskDef = new TaskDefModel(serviceTask.getId(), serviceTask.getName());
            taskDef.setHandler(serviceTask.getHandler());
            taskDef.setAsync(serviceTask.isAsync());
            if (Objects.nonNull(serviceTask.getRetryCount())) {
                taskDef.setRetryCount(serviceTask.getRetryCount().intValue());
            }
            final TaskTypeModel taskType = flexibleSearch.find(TaskTypeModel.SERVICETASK);
            taskDef.setTaskType(taskType);
            taskDef.setWorkflow(workflowDef);
            persistenceManager.save(taskDef);
        }
    }

    /**
     * *
     *
     * @param jaxb
     * @param workflowDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private void processUserTaskElements(JAXBElement jaxb, WorkflowDefModel workflowDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        if (jaxb.getValue() instanceof UserTask) {
            UserTask userTask = (UserTask) jaxb.getValue();
            TaskDefModel taskDef = new TaskDefModel(userTask.getId(), userTask.getName());
            taskDef.setAssignee(userTask.getAssignee());
            taskDef.setCandidateGroup(userTask.getCandidateGroup());

            if (StringUtils.isNotBlank(userTask.getDueDate())) {
                taskDef.setDueDate(parseDueDate(userTask.getDueDate()));
            }
            TaskTypeModel taskType = TaskTypeModel.USERTASK;
            taskType = flexibleSearch.find(taskType);
            taskDef.setTaskType(taskType);
            taskDef.setWorkflow(workflowDef);
            persistenceManager.save(taskDef);
        }
    }

    /**
     * Process StartEvent and EndEvent
     *
     * @param jaxb
     * @param workflowDef
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private void processNodeElement(JAXBElement jaxb, WorkflowDefModel workflowDef) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        if (jaxb.getValue() instanceof Node) {
            Node node = (Node) jaxb.getValue();
            TaskDefModel task = new TaskDefModel(node.getId(), node.getName());
            TaskTypeModel taskType = TaskTypeModel.STARTEVENT;
            if (jaxb.getName().getLocalPart().equals("endEvent")) {
                taskType = TaskTypeModel.ENDEVENT;
            }
            taskType = flexibleSearch.find(taskType);
            task.setTaskType(taskType);
            task.setWorkflow(workflowDef);
            persistenceManager.save(task);
        }
    }

    private LocalDateTime parseDueDate(String raw) {
        String value = raw.trim();
        if (value.endsWith("Z") || value.matches(".*[+-]\\d{2}:?\\d{2}$")) {
            return OffsetDateTime.parse(value).toLocalDateTime();
        }
        if (value.contains("/")) {
            DateTimeFormatter customFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            return LocalDateTime.parse(value, customFmt);
        }
        return LocalDateTime.parse(value);
    }
    /**
     *
     * @param template
     * @return
     * @throws ApplicationException
     * @throws JAXBException
     */
    protected Process getBusinessProcessFromDataContext(WorkflowDefModel template) throws ApplicationException, JAXBException {
        PluginWrapper pluginWrapper = null;
        if (Objects.nonNull(template.getPlugin())) {
            pluginWrapper = pluginManager.getPlugin(template.getPlugin().getId());
        }
        LOGGER.info(String.format("Get business process from DataContext for plugin %s ---- plugin Wrapper not null : %s", template.getPlugin().getId(), Objects.nonNull(pluginWrapper)));
        final Process businessProcess = jaxbService.getProcessFromResources(pluginWrapper, template.getTemplate());
        return businessProcess;
    }

    /**
     *
     * @param context
     * @return
     * @throws ApplicationException
     */
    private @NonNull WorkflowDefModel getWorkflowDefModel(ActionContextData context) throws ApplicationException {
        final Object data = context.get(ApplicationConstans.Actions.DATA);

        if (Objects.isNull(data)) {
            throw new ApplicationException("404",i18NService.getMessage("error.datanotfoundincontext"));
        }
        final ObjectMapper objectMapper = new ObjectMapper();
        final WorkflowDefModel template = objectMapper.convertValue(data,WorkflowDefModel.class);
        //Charger du wrapper de plugin si définit
        if (Objects.isNull(template.getTemplate())) {
            throw new ApplicationException("404",i18NService.getMessage("error.pluginnotfound"));
        }
        return template;
    }

    protected boolean validate (com.teratech.jaxb.Process businessProcess) throws ApplicationException {
        final List<JAXBElement> startEvents = businessProcess.getStartEventOrUserTaskOrServiceTask().stream().filter(task -> task.getName().getLocalPart().equals("startEvent") ).collect(Collectors.toUnmodifiableList());
        if (startEvents.isEmpty()) {
            throw new ApplicationException(NOT_ACCEPTABLE, i18NService.getMessage("error.workflowdef.nostartevent_found"));
        }
        if (startEvents.size() > 1) {
            throw new ApplicationException(NOT_ACCEPTABLE, i18NService.getMessage("error.workflowdef.morestartevent_found"));
        }
        if (!businessProcess.getStartEventOrUserTaskOrServiceTask().stream().anyMatch(task -> task.getName().getLocalPart().equals("endEvent") )) {
            throw new ApplicationException(NOT_ACCEPTABLE, i18NService.getMessage("error.workflowdef.noendevent_found"));
        }
        final Node startEvent = (Node) startEvents.get(0).getValue();
        List<SequenceFlow> transitions = businessProcess.getStartEventOrUserTaskOrServiceTask().stream()
                .filter(jaxb -> jaxb.getName().getLocalPart().equals("sequenceFlow"))
                .map(jabx -> (SequenceFlow)jabx.getValue())
                .collect(Collectors.toList());

        if (!transitions.stream().anyMatch(seq -> {
             return Objects.nonNull(seq.getSourceRef())
                    && (seq.getSourceRef() instanceof Node)
                    && ((Node)seq.getSourceRef()).getId().equals(startEvent.getId());
        })){
           throw new ApplicationException("500", i18NService.getMessage("error.workflowdef.nosequenceflow_for_start_event"));
        }

        if (transitions.stream().anyMatch(seq -> {
            return Objects.nonNull(seq.getTargetRef())
                    && (seq.getTargetRef() instanceof Node)
                    && ((Node)seq.getTargetRef()).getId().equals(startEvent.getId());
        })){
            throw new ApplicationException("500", i18NService.getMessage("error.workflowdef.sequenceflow_with_start_event_as_targetRef"));
        }
        //Extract all endEvent
        List<Node> endEvents = businessProcess.getStartEventOrUserTaskOrServiceTask()
                .stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("endEvent"))
                .map(jaxb -> (Node)jaxb.getValue())
                .collect(Collectors.toList());
         //Check that there is a sequenceFlow with each endEvent as targetRef
        for (Node endEvent : endEvents) {
            if (!transitions.stream()
                    .anyMatch(seq -> Objects.nonNull(seq.getTargetRef())
                            && (seq.getTargetRef() instanceof Node)
                            && ((Node)seq.getTargetRef()).getId().equals(endEvent.getId()))){
                throw new ApplicationException("500", i18NService.getMessage("error.workflowdef.nosequenceflow_with_end_event_as_targetRef"));
            }

            if (transitions.stream()
                    .anyMatch(seq -> Objects.nonNull(seq.getSourceRef())
                    && (seq.getSourceRef() instanceof Node)
                    && ((Node)seq.getSourceRef()).getId().equals(endEvent.getId()))) {
                throw new ApplicationException("500", i18NService.getMessage("error.workflowdef.sequenceflow_with_end_event_as_sourceRef"));
            }
        }

        return true;
    }

}
