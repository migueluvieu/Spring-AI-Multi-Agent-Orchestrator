package com.springai.apps.openai.multiagent.constants;

public final class MultiAgentConstants {
    private MultiAgentConstants() {}
    
    // Agent Names
    public static final String STATE_PO = "PO";
    public static final String STATE_ANALISTA = "ANALISTA";
    public static final String STATE_DEV = "DEV";
    public static final String STATE_TESTER = "TESTER";
    
    // Tools
    public static final String TOOL_CLONE_REPO = "cloneRepository";
    public static final String TOOL_LIST_PROJECT = "listProjectStructure";
    public static final String TOOL_READ_FILE = "readFileContent";
    public static final String TOOL_CLEAR_DIR = "clearDirectory";
    public static final String TOOL_CREATE_BRANCH = "createBranch";
    public static final String TOOL_WRITE_CODE = "writeCodeToFile";
    public static final String TOOL_COMMIT_CHANGES = "commitChanges";
    
    // Arrays for ChatClient building
    public static final String[] ANALYST_TOOLS = {TOOL_CLONE_REPO, TOOL_LIST_PROJECT, TOOL_READ_FILE, TOOL_CLEAR_DIR};
    public static final String[] DEV_TOOLS = {TOOL_CREATE_BRANCH, TOOL_READ_FILE, TOOL_WRITE_CODE, TOOL_COMMIT_CHANGES};
    
    // File names
    public static final String FILE_REQUISITOS = "Requisitos.md";
    public static final String FILE_DISENO_TECNICO = "DisenoTecnico.md";
    public static final String FILE_IMPLEMENTACION = "Implementacion.md";
    public static final String FILE_PLAN_PRUEBAS = "PlanPruebas.md";
    
    // SSE Event Types
    public static final String EVENT_STATE_CHANGE = "STATE_CHANGE";
    public static final String EVENT_CHUNK = "CHUNK";
    public static final String EVENT_FILE_GENERATED = "FILE_GENERATED";
    public static final String EVENT_METRICS = "METRICS";
    public static final String EVENT_THINKING = "THINKING";
    public static final String EVENT_HITL_REQUIRED = "HITL_REQUIRED";
    public static final String EVENT_ERROR = "ERROR";
    
    // Prompt filenames
    public static final String PROMPT_FILE_PO = "po-prompt.md";
    public static final String PROMPT_FILE_ANALYST = "analyst-prompt.md";
    public static final String PROMPT_FILE_DEV = "dev-prompt.md";
    public static final String PROMPT_FILE_TESTER = "tester-prompt.md";
}
