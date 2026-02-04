package all.logic.filemanagement;

import all.logic.program.ProgramImpl;

public class ProgramLoader {


    public ProgramLoader(){}
    public static ProgramImpl load(String filename, String programName) {
        ProgramImpl program = new ProgramImpl(programName);
        InstructionParser.parse(filename, program);
        return program;
    }}
