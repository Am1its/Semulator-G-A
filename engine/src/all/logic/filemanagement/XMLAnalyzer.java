package all.logic.filemanagement;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import java.io.File;

public class XMLAnalyzer {
    private final String fileName;
    public XMLAnalyzer(String fileName) {
        this.fileName = fileName;
    }
    public XMLResult analyze() {
        try {

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            File file = new File(filename);
            System.out.println("Trying to open: " + file.getAbsolutePath());
            Document doc = builder.parse(file);




            Element root = doc.getDocumentElement();


            String programName = root.getAttribute("name");


            String schemaPath = root.getAttribute("xsi:noNamespaceSchemaLocation");


            String schemaFileName = null;
            boolean schemaEndsWithXml = false;

            if (schemaPath != null && !schemaPath.isEmpty()) {
                if (schemaPath.contains("/")) {
                    schemaFileName = schemaPath.substring(schemaPath.lastIndexOf("/") + 1);
                } else {
                    schemaFileName = schemaPath;
                }

                schemaEndsWithXml = schemaFileName.toLowerCase().endsWith(".xsd");
            }

            return new XMLResult(true, programName, schemaPath, schemaFileName, schemaEndsWithXml);

        } catch (Exception e) {

            return new XMLResult(false, null, null, null, false);
        }
    }
}
