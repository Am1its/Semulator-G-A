package all.logic.filemanagement;

public class XMLResult {
    private final boolean validXml;
    private final String programName;
    private final String schemaPath;
    private final String schemaFileName;
    private final boolean schemaEndsWithXml;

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

