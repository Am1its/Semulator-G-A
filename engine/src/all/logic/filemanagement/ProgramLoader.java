package all.logic.filemanagement;

import all.logic.program.ProgramImpl;
import java.io.File;

public class ProgramLoader {


    public static ProgramImpl load(File xmlFile) {
        XMLResult result = XMLAnalyzer.analyze(xmlFile);
        if (!result.isValidXml()) {
            System.out.println("❌ הקובץ אינו XML תקין");
            return null;
        }

        ProgramImpl program = new ProgramImpl(result.getProgramName());


        InstructionParser.parse(xmlFile, program);

        return program;
    }}
