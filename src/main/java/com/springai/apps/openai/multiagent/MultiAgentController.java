package com.springai.apps.openai.multiagent;

import com.springai.apps.openai.multiagent.services.MultiAgentWorkflowService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/workflow")
@CrossOrigin("*")
public class MultiAgentController {

    private final MultiAgentWorkflowService workflowService;

    public MultiAgentController(MultiAgentWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamWorkflow(@RequestParam String prompt, @RequestParam String model, @RequestParam(required = false) String feedback) {
        return workflowService.startPoWorkflow(prompt, model, feedback);
    }

    @PostMapping("/hitl")
    public String handleHitlFeedback(@RequestParam String action, @RequestParam(required = false) String feedback) {
        workflowService.processHitlFeedback(action);
        return "Feedback procesado: " + action;
    }

    @GetMapping(path = "/analyst", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAnalystWorkflow(@RequestParam String repo, @RequestParam String model, @RequestParam(required = false) String feedback) {
        return workflowService.startAnalystWorkflow(repo, model, feedback);
    }

    @GetMapping(path = "/dev", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamDevWorkflow(@RequestParam String model) {
        return workflowService.startDevWorkflow(model);
    }

    @GetMapping(path = "/tester", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamTesterWorkflow(@RequestParam String model) {
        return workflowService.startTesterWorkflow(model);
    }

    @PostMapping("/push")
    public String pushToOrigin(@RequestParam String originUrl) {
        return workflowService.pushToOrigin(originUrl);
    }
}
