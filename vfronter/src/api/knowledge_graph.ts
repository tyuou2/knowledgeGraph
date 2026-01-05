// src/api/knowledgeGraph.ts

import request from '@/utils/request'

export interface Node {
  id: string
  label: string
  properties?: Record<string, any> // 新增
}

export interface Edge {
  source: string
  target: string
  label: string
  properties?: Record<string, any> // 新增
}

export interface KnowledgeGraphData {
  nodes: Node[]
  edges: Edge[]
}

export interface KnowledgeGraphResponse {
  code: number
  message: string
  data: KnowledgeGraphData
}

export const getKnowledgeGraph = (limit: number = 1000) => {
  return request.get<KnowledgeGraphResponse>('/knowledge-graph/data', {
    params: { limit }
  })
}
/**
 * 根据标签列表获取子图
 * @param labels 实体类型（标签）列表
 */
export const getSubgraphByLabels = (labels: string[]) => {
  return request.post<KnowledgeGraphResponse>('/knowledge-graph/subgraph', labels)
}