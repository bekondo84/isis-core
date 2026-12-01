package com.teratech.isis.actions;

import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.exceptions.ApplicationException;
import com.teratech.jaxb.*;
import com.teratech.jaxb.Process;
import com.teratech.metadata.ActionContextData;
import com.teratech.model.PluginModel;
import com.teratech.model.definition.WorkflowDefModel;
import com.teratech.services.I18NService;
import com.teratech.services.JAXBService;
import com.teratech.services.impl.JAXBServiceImpl;
import com.teratech.utils.ApplicationConstans;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;
import org.junit.Before;
import org.junit.Test;
import org.pf4j.PluginManager;
import org.pf4j.PluginWrapper;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class WorkflowDefActionTest extends WorkflowDefAction{

    public WorkflowDefActionTest() {
        super(mock(PluginManager.class), null, null, null, mock(I18NService.class));

    }

    /**
     *
     * @param pluginManager
     * @param flexibleSearch
     * @param persistenceManager
     * @param transactionTemplate
     * @param i18NService
     */
    protected WorkflowDefActionTest(PluginManager pluginManager, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate, I18NService i18NService) {
        super(pluginManager, flexibleSearch, persistenceManager, transactionTemplate, i18NService);
    }

    @Before
    public void setUp() throws Exception {
       // pluginManager = mock(PluginManager.class);
    }

    @Test(expected =  ApplicationException.class)
    public void shouldThrowApplicationExceptionWhenThereIsnotStartEvent() throws ApplicationException, JAXBException {
        processWorkflowVlidation("not_startevent", "not_startevent.xml");
    }

    @Test(expected =  ApplicationException.class)
    public void shouldTrowApplicationExceptionIfThereismorethanOneStartEvent() throws ApplicationException, JAXBException {
        processWorkflowVlidation("many_startevent", "many_startevent.xml");
    }

    @Test(expected =  ApplicationException.class)
    public void shouldThrowApplicationExceptionIfThereNoEndEvent() throws ApplicationException, JAXBException {
        processWorkflowVlidation("not_end_event", "not_end_event.xml");
    }

    @Test(expected =  ApplicationException.class)
    public void shouldThrowApplicationExceptionIfNoSequenceFlowFoundWithStartEventAsSourceRef() throws ApplicationException, JAXBException {
           processWorkflowVlidation("not_sequenceflow_with_startevent_as_sourceRef", "not_sequenceflow_with_startevent_as_sourceRef.xml");
    }

    @Test(expected =  ApplicationException.class)
    public void shouldThrowApplicationExceptionWhenThereIsnoSequenceFlowWithStartEventAsTargetRef() throws ApplicationException, JAXBException {
           processWorkflowVlidation("not_sequenceflow_with_startevent_as_sourceRef", "not_sequenceflow_with_startevent_as_sourceRef.xml");
    }

    @Test(expected =  ApplicationException.class)
    public void shouldThrowApplicationExceptionWhenThereIsnoSequenceFlowWithEndEventAsTargetRef() throws ApplicationException, JAXBException {
        processWorkflowVlidation("not_sequenceflow_with_endevent_as_targetRef", "not_sequenceflow_with_endevent_as_targetRef.xml");
    }

    @Test(expected =  ApplicationException.class)
    public void shouldThrowApplicationExceptionWhenThereIsSequenceFlowWithEndEventAsSourceRef() throws ApplicationException, JAXBException {
          processWorkflowVlidation("sequenceflow_with_endevent_as_sourceRef", "sequenceflow_with_endevent_as_sourceRef.xml");
    }

    /**
     *
     * @param node_id
     * @param templateFileName
     * @throws ApplicationException
     * @throws JAXBException
     */
    private void processWorkflowVlidation(String node_id, String templateFileName) throws ApplicationException, JAXBException {
        final WorkflowDefModel workflowDefModel = mock(WorkflowDefModel.class);
        when(workflowDefModel.getName()).thenReturn(node_id);
        when(workflowDefModel.getId()).thenReturn(node_id);
        when(workflowDefModel.getTemplate()).thenReturn(templateFileName);
        final PluginModel plugin = new PluginModel("backoffice", "1.0.0");
        when(workflowDefModel.getPlugin()).thenReturn(plugin);
        when(pluginManager.getPlugin("backoffice")).thenReturn(null);
        final ActionContextData context = mock(ActionContextData.class);
        when(context.get(ApplicationConstans.Actions.DATA)).thenReturn(workflowDefModel);
        final PluginWrapper pluginWrapper = mock(PluginWrapper.class);
        when(pluginManager.getPlugin("backoffice")).thenReturn(pluginWrapper);
        when(pluginWrapper.getPluginClassLoader()).thenReturn(getClass().getClassLoader());
        when(i18NService.getMessage(any())).thenReturn("just a test");
        Process process = getBusinessProcessFromDataContext(workflowDefModel);
        validate(process);
    }
    
    @Test
    public void shouldLoadBusinessProcess() throws ApplicationException, JAXBException {
         final WorkflowDefModel  workflowDefModel = mock(WorkflowDefModel.class);
         when(workflowDefModel.getName()).thenReturn("proc_demande_achat");
         when(workflowDefModel.getId()).thenReturn("proc_demande_achat");
         when(workflowDefModel.getTemplate()).thenReturn("proc_demande_achat.xml");
         final PluginModel plugin = new PluginModel("backoffice", "1.0.0");
         when(workflowDefModel.getPlugin()).thenReturn(plugin);
         when(pluginManager.getPlugin("backoffice")).thenReturn(null);
         final ActionContextData context  = mock(ActionContextData.class);
         when(context.get(ApplicationConstans.Actions.DATA)).thenReturn(workflowDefModel);
         final PluginWrapper pluginWrapper = mock(PluginWrapper.class);
         when(pluginManager.getPlugin("backoffice")).thenReturn(pluginWrapper);
         when(pluginWrapper.getPluginClassLoader()).thenReturn(getClass().getClassLoader());
        Process process = getBusinessProcessFromDataContext(workflowDefModel);
        assertNotNull(process);
        assertEquals("proc_demande_achat", process.getId());
        assertEquals("Processus de validation de demande d'achat", process.getName());
        assertEquals("1.0", process.getVersion());
        assertTrue(process.isExecutable());
        //Check that startEvent is load
        JAXBElement startEvent = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxbE -> jaxbE.getName().getLocalPart().equals("startEvent")).findAny().orElse(null);
        assertNotNull(startEvent);
        assertEquals("start_1", ((Node)startEvent.getValue()).getId());
        assertEquals("Début de la demande", ((Node)startEvent.getValue()).getName());
        JAXBElement userTask = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxbE -> jaxbE.getName().getLocalPart().equals("userTask")).findAny().orElse(null);
        assertNotNull(userTask);
        assertEquals("task_validation_manager",  ((UserTask)userTask.getValue()).getId());
        assertEquals("Valider la demande par le manager", ((UserTask)userTask.getValue()).getName());
        assertEquals("j.mbarga", ((UserTask)userTask.getValue()).getAssignee());
        assertEquals("managers_achats",  ((UserTask)userTask.getValue()).getCandidateGroup());
        assertEquals("2026-12-05T17:00:00Z", ((UserTask)userTask.getValue()).getDueDate());
        JAXBElement boundaryEvent = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jabE -> jabE.getName().getLocalPart().equals("boundaryEvent")).findAny().orElse(null);
        assertNotNull(boundaryEvent);
        assertEquals("boundary_relance_1", ((BoundaryEvent)boundaryEvent.getValue()).getId());
        assertEquals("Délai de validation dépassé", ((BoundaryEvent)boundaryEvent.getValue()).getName());
        assertEquals("task_validation_manager", ((UserTask)((BoundaryEvent)boundaryEvent.getValue()).getAttachedToRef()).getId());
        assertFalse(((BoundaryEvent)boundaryEvent.getValue()).isCancelActivity());
        assertNull(((BoundaryEvent)boundaryEvent.getValue()).getMessageEventDefinition());
        assertNull(((BoundaryEvent)boundaryEvent.getValue()).getSignalEventDefinition());
        assertNotNull(((BoundaryEvent)boundaryEvent.getValue()).getTimerEventDefinition());
        assertNotNull(((BoundaryEvent)boundaryEvent.getValue()).getTimerEventDefinition().getTimeDuration());
        assertNull(((BoundaryEvent)boundaryEvent.getValue()).getTimerEventDefinition().getTimeCycle());
        assertNull(((BoundaryEvent)boundaryEvent.getValue()).getTimerEventDefinition().getTimeDate());
        JAXBElement exclusiveGateway = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("exclusiveGateway")).findAny().orElse(null);
        assertNotNull(exclusiveGateway);
        assertEquals("gw_decision", ((Gateway)exclusiveGateway.getValue()).getId());
        assertEquals("Décision de validation", ((Gateway)exclusiveGateway.getValue()).getName());
        JAXBElement intermediateCatchEvent  = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("intermediateCatchEvent")).findAny().orElse(null);
        assertNotNull(intermediateCatchEvent);
        assertEquals("catch_confirmation_budget", ((IntermediateCatchEvent)intermediateCatchEvent.getValue()).getId());
        assertEquals("Attente confirmation budgétaire",  ((IntermediateCatchEvent)intermediateCatchEvent.getValue()).getName());
        assertNotNull(((IntermediateCatchEvent)intermediateCatchEvent.getValue()).getMessageEventDefinition());
        assertTrue(process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("serviceTask")).count() == 2);
        JAXBElement serviceTask = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("serviceTask") && ((ServiceTask)jaxb.getValue()).getId().equals("srv_notifier_rejet")).findAny().orElse(null);
        assertNotNull(serviceTask);
        assertEquals("srv_notifier_rejet", ((ServiceTask)serviceTask.getValue()).getId());
        assertEquals("Notifier le rejet au demandeur",  ((ServiceTask)serviceTask.getValue()).getName());
        assertEquals("com.isis.cm.workflow.handlers.NotifyRejectionHandler",  ((ServiceTask)serviceTask.getValue()).getHandler());
        assertFalse(((ServiceTask)serviceTask.getValue()).isAsync());
        assertEquals(2,  ((ServiceTask)serviceTask.getValue()).getRetryCount().intValue());
        JAXBElement timerEvent = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("timerEvent")).findAny().orElse(null);
        assertNotNull(timerEvent);
        assertEquals("timer_archivage", ((TimerEvent)timerEvent.getValue()).getId());
        assertEquals("Pause avant archivage", ((TimerEvent)timerEvent.getValue()).getName());
        assertNotNull(((TimerEvent)timerEvent.getValue()).getTimeCycle());
        assertTrue(process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("endEvent")).count() == 2);
        JAXBElement endEvent = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("endEvent") && ((Node)jaxb.getValue()).getId().equals("end_approuve")).findAny().orElse(null);
        assertNotNull(endEvent);
        assertEquals("Demande approuvée", ((Node)endEvent.getValue()).getName());
        List<JAXBElement> sequenceFlows = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("sequenceFlow")).collect(Collectors.toUnmodifiableList());
        assertNotNull(sequenceFlows.size() == 8);
       JAXBElement sequenceFlow = process.getStartEventOrUserTaskOrServiceTask().stream().filter(jaxb -> jaxb.getName().getLocalPart().equals("sequenceFlow") && ((SequenceFlow)jaxb.getValue()).getId().equals("flow_3_rejete")).findAny().orElse(null);
       assertNotNull(sequenceFlow);
       assertEquals("flow_3_rejete", ((SequenceFlow)sequenceFlow.getValue()).getId());
       assertEquals("gw_decision", ((Gateway)((SequenceFlow)sequenceFlow.getValue()).getSourceRef()).getId());
        assertEquals("srv_notifier_rejet", ((ServiceTask)((SequenceFlow)sequenceFlow.getValue()).getTargetRef()).getId());
        assertNull(((SequenceFlow)sequenceFlow.getValue()).getCondition());
        assertTrue(((SequenceFlow)sequenceFlow.getValue()).isDefault());

    }

    @Test
    public void validate() {
    }
}