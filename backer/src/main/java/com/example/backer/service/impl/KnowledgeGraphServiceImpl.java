package com.example.backer.service.impl;

import com.example.backer.entity.KnowledgeGraphData;
import com.example.backer.service.KnowledgeGraphService;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.SessionConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author tyuou
 * @version 1.0
 * {@code @description:}
 * @since 2025-09-16
 */
@Service
@RequiredArgsConstructor
public class KnowledgeGraphServiceImpl implements KnowledgeGraphService {

    private final Driver driver;

    @Value("${neo4j.database}")
    private String database;

    @Override
    public KnowledgeGraphData getGraphData(int limit) {
        try (Session session = driver.session(SessionConfig.forDatabase(database))) {
            // 查询所有非Category的节点及属性
            String nodesQuery = "MATCH (n) WHERE NOT n:Category " + "RETURN id(n) as id, labels(n)[0] as label, properties(n) as props LIMIT $limit";
            Result nodesResult = session.run(nodesQuery, org.neo4j.driver.Values.parameters("limit", limit));
            List<KnowledgeGraphData.Node> nodes = new ArrayList<>();
            nodesResult.forEachRemaining(record -> {
                KnowledgeGraphData.Node node = new KnowledgeGraphData.Node();
                node.setId(String.valueOf(record.get("id").asLong()));
                if (!record.get("label").isNull()) {           // 确保label不为null
                    node.setLabel(record.get("label").asString());
                }
                node.setProperties(record.get("props").asMap());
                nodes.add(node);
            });
            // 查询所有关系及属性
            String edgesQuery = "MATCH (s)-[r]->(t) WHERE NOT s:Category AND NOT t:Category " + "RETURN id(s) as source, id(t) as target, type(r) as label, properties(r) as props LIMIT $limit";
            Result edgesResult = session.run(edgesQuery, org.neo4j.driver.Values.parameters("limit", limit));
            List<KnowledgeGraphData.Edge> edges = new ArrayList<>();
            edgesResult.forEachRemaining(record -> {
                KnowledgeGraphData.Edge edge = new KnowledgeGraphData.Edge();
                edge.setSource(String.valueOf(record.get("source").asLong()));
                edge.setTarget(String.valueOf(record.get("target").asLong()));
                edge.setLabel(record.get("label").asString());
                edge.setProperties(record.get("props").asMap());
                edges.add(edge);
            });
            KnowledgeGraphData graphData = new KnowledgeGraphData();graphData.setNodes(nodes);graphData.setEdges(edges);
            return graphData;
        }
    }



    @Override
    public List<String> getNodeTrainingQuestions(String nodeName) {
        try (Session session = driver.session()) {
            String query = "MATCH (n:Entity {name: $nodeName}) RETURN n.questions as questions";
            Result result = session.run(query, org.neo4j.driver.Values.parameters("nodeName", nodeName));

            List<String> questions = new ArrayList<>();
            if (result.hasNext()) {
                // 根据你的数据结构调整
                // 这里假设questions是一个字符串数组
                result.next().get("questions").asList().forEach(q -> questions.add(q.toString()));
            }

            return questions;
        }
    }


    @Override
    public KnowledgeGraphData getSubgraphByLabels(List<String> labels) {
        Map<String, Object> params = Map.of("labels", labels);

        try (Session session = driver.session(SessionConfig.forDatabase(database))) {
            // 1. 根据标签列表查询节点
            // 假设每个节点我们只关心它的第一个标签
            String nodesQuery = "MATCH (n) WHERE labels(n)[0] IN $labels " +
                    "RETURN id(n) as id, labels(n)[0] as label, properties(n) as props";
            Result nodesResult = session.run(nodesQuery, params);
            List<KnowledgeGraphData.Node> nodes = new ArrayList<>();
            nodesResult.forEachRemaining(record -> {
                KnowledgeGraphData.Node node = new KnowledgeGraphData.Node();
                node.setId(String.valueOf(record.get("id").asLong()));
                if (!record.get("label").isNull()) {
                    node.setLabel(record.get("label").asString());
                }
                node.setProperties(record.get("props").asMap());
                nodes.add(node);
            });

            // 2. 查询这些节点之间的关系
            String edgesQuery = "MATCH (s)-[r]->(t) WHERE labels(s)[0] IN $labels AND labels(t)[0] IN $labels " +
                    "RETURN id(s) as source, id(t) as target, type(r) as label, properties(r) as props";
            Result edgesResult = session.run(edgesQuery, params);
            List<KnowledgeGraphData.Edge> edges = new ArrayList<>();
            edgesResult.forEachRemaining(record -> {
                KnowledgeGraphData.Edge edge = new KnowledgeGraphData.Edge();
                edge.setSource(String.valueOf(record.get("source").asLong()));
                edge.setTarget(String.valueOf(record.get("target").asLong()));
                edge.setLabel(record.get("label").asString());
                edge.setProperties(record.get("props").asMap());
                edges.add(edge);
            });

            // 3. 组装返回数据
            KnowledgeGraphData graphData = new KnowledgeGraphData();
            graphData.setNodes(nodes);
            graphData.setEdges(edges);
            return graphData;
        }
    }
}
