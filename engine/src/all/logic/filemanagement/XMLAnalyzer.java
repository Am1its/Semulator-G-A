package all.logic.filemanagement;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import java.io.File;

public class XMLAnalyzer {
     private String filename;
    public XMLAnalyzer(String filename) {
        this.filename = filename;
    }
    public XMLResult analyze() {
        try {
            // 1. ניסיון לפתוח את הקובץ עם Parser → אם לא XML תקין תיזרק חריגה
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            File file = new File(filename);
            System.out.println("Trying to open: " + file.getAbsolutePath());
            Document doc = builder.parse(file);



            // 2. קבלת האלמנט הראשי <S-Program>
            Element root = doc.getDocumentElement();

            // שם התוכנית
            String programName = root.getAttribute("name");

            // הנתיב לקובץ (xsi:noNamespaceSchemaLocation)
            String schemaPath = root.getAttribute("xsi:noNamespaceSchemaLocation");

            // שם הקובץ מתוך הנתיב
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

            // מחזירים את התוצאה
            return new XMLResult(true, programName, schemaPath, schemaFileName, schemaEndsWithXml);

        } catch (Exception e) {
            // אם לא הצליח → לא XML תקין
            return new XMLResult(false, null, null, null, false);
        }
    }
}
