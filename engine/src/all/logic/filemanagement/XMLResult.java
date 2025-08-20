package all.logic.filemanagement;

public class XMLResult {
    private boolean validXml;
    private String programName;
    private String schemaPath;
    private String schemaFileName;
    private boolean schemaEndsWithXml;

    public XMLResult(boolean validXml, String programName, String schemaPath,
                     String schemaFileName, boolean schemaEndsWithXml) {
        this.validXml = validXml;
        this.programName = programName;
        this.schemaPath = schemaPath;
        this.schemaFileName = schemaFileName;
        this.schemaEndsWithXml = schemaEndsWithXml;
    }

    public boolean isValidXml() { return validXml; }
    public String getProgramName() { return programName; }
    public String getSchemaPath() { return schemaPath; }
    public String getSchemaFileName() { return schemaFileName; }
    public boolean isSchemaEndsWithXml() { return schemaEndsWithXml; }
}

