package all.logic.filemanagement;

public class XMLResult {
    private final boolean validXml;
    private final String programName;
   // private final String schemaPath;
    //private final String schemaFileName;
    private final boolean schemaEndsWithXsd;

    public XMLResult(boolean validXml, String programName, boolean schemaEndsWithXsd) {
        this.validXml = validXml;
        this.programName = programName;
        this.schemaEndsWithXsd = schemaEndsWithXsd;
    }

    public boolean isValidXml() { return validXml; }
    public String getProgramName() { return programName; }
    public boolean isSchemaEndsWithXsd() { return schemaEndsWithXsd; }
}

