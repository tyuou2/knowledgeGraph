package com.example.backer.service;

import com.example.backer.entity.KnowledgeGraphData;

import java.util.List;

/**
 * @author tyuou
 * @version 1.0
 * {@code @description:}
 * @since 2025-09-16
 */
public interface KnowledgeGraphService {
    public KnowledgeGraphData getGraphData(int limit) ;

    public List<String> getNodeTrainingQuestions(String nodeName);

    /**
     * 根据标签列表获取子图数据
     * @param labels 节点标签列表
     * @return 包含指定节点和它们之间关系的知识图谱数据
     */
    KnowledgeGraphData getSubgraphByLabels(List<String> labels);
}
