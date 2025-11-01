package main.java.managers;

import all.logic.program.Program_DTO;
import dto.StatisticsDTO;

import java.util.ArrayList;
import java.util.List;

public class StatisticsManager {

    private static final StatisticsManager instance = new StatisticsManager();
    private final List<StatisticsDTO> statisticsDTOS = new ArrayList<>();

    public void addStatistics(StatisticsDTO statisticsDTO) {
        statisticsDTOS.add(statisticsDTO);
    }

    public List<StatisticsDTO> getStatistics() {
        return statisticsDTOS;
    }

    public static StatisticsManager getInstance() {
        return instance;
    }
}
