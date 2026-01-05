package com.example.backer.controller;

import com.example.backer.commom.Result;
import com.example.backer.entity.KnowledgeGraphData;
import com.example.backer.service.KnowledgeGraphService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author tyuou
 * @version 1.0
 * {@code @description:}
 * @since 2025-09-16
 */

@RestController
@RequestMapping("/knowledge-graph")
@RequiredArgsConstructor
public class KnowledgeGraphController {
    private final KnowledgeGraphService knowledgeGraphService;

    @GetMapping("/data")
    public Result<KnowledgeGraphData> getKnowledgeGraph(
            @RequestParam(defaultValue = "50000") int limit) {
        try {
            KnowledgeGraphData data = knowledgeGraphService.getGraphData(limit);
            System.out.println(data);
            return Result.success("获取知识图谱数据成功", data);

        } catch (Exception e) {
            System.out.println("获取知识图谱数据失败: " + e.getMessage());
            return Result.fail(500, "获取知识图谱数据失败: " + e.getMessage());
        }
    }

    /**
     * 根据节点标签列表获取子图
     * @param labels 节点标签列表
     * @return 包含指定节点和它们之间关系的知识图谱数据
     */
    @PostMapping("/subgraph")
    public Result<KnowledgeGraphData> getSubgraphByLabels(@RequestBody List<String> labels) {
        if (labels == null || labels.isEmpty()) {
            return Result.fail(400, "标签列表不能为空");
        }
        try {
            KnowledgeGraphData data = knowledgeGraphService.getSubgraphByLabels(labels);
            System.out.println(data);
            return Result.success("获取子图数据成功", data);
        } catch (Exception e) {
            // 建议使用日志框架记录错误
            System.err.println("获取子图数据失败: " + e.getMessage());
            return Result.fail(500, "获取子图数据失败: " + e.getMessage());
        }
    }
}
