
<template>
  <div class="knowledge-graph-wrapper">
    <img src="../../public/Robot3.png" alt="小机器人" class="robot-float">
    <div class="graph-header">
      <h2 class="graph-title">知识图谱</h2>

      <div class="graph-stats" v-if="originalGraphData">
        <span>节点数: {{ originalGraphData.nodes.length }}</span>
        <span>关系数: {{ originalGraphData.edges.length }}</span>
      </div>

      <!-- 搜索区域 -->
      <div class="graph-search-area">
        <!-- 实体类型多选 -->
        <div class="entity-type-selector">
          <button @click="toggleEntityTypeDropdown" class="selector-btn">
            <span>选择实体类型</span>
            <span class="arrow-down">▼</span>
          </button>
          <div v-if="showEntityTypeDropdown" class="dropdown-menu">
            <label v-for="type in entityTypes" :key="type" class="dropdown-item">
              <input type="checkbox" :value="type" v-model="selectedEntityTypes" />
              {{ type }}
            </label>
          </div>
        </div>

        <!-- 名称/描述搜索 -->
        <div class="graph-search">
          <input
              v-model="searchQuery"
              @input="runSearch"
              placeholder="搜索名称 / 描述"
              class="search-input"
          />
          <ul
              v-if="showSearchResults && searchResults.length"
              class="search-result-list"
          >
            <li
                v-for="n in searchResults"
                :key="n.id"
                @click="focusNodeFromSearch(n)"
                class="search-result-item"
            >
              {{ n.properties?.实体名称 || n.properties?.name || n.label }}
            </li>
          </ul>
          <div
              v-if="showSearchResults && !searchResults.length && searchQuery"
              class="search-empty"
          >
            无匹配
          </div>
        </div>

        <!-- 查询按钮 -->
        <button @click="handleEntityTypeSearch" class="search-btn">查询</button>
      </div>
    </div>

    <div class="graph-main">
      <div id="graph-container" class="graph-visualization"></div>

      <div class="graph-sidebar" v-show="selectedNode">
        <!-- ... (侧边栏内容保持不变) ... -->
        <div class="sidebar-card" v-if="selectedNode">
          <div class="node-header">
            <div class="node-type-badge" :style="{ backgroundColor: nodeColor }">
              {{ selectedNode.label || '实体' }}
            </div>
            <h3 class="node-name">
              {{ selectedNode.properties?.实体名称 || selectedNode.properties?.name || selectedNode.label }}
            </h3>
          </div>

          <div class="node-properties" v-if="selectedNode">
            <h4 class="properties-title">属性信息</h4>
            <dl class="properties-list">
              <template v-for="item in filteredProperties" :key="item.key">
                <dt>{{ formatPropertyKey(item.key) }}:</dt>
                <dd>{{ item.value }}</dd>
              </template>
              <template v-if="filteredProperties.length === 0">
                <dd class="no-properties">无详细属性信息</dd>
              </template>
            </dl>
          </div>
        </div>
      </div>
    </div>

    <div class="graph-controls">
      <button
          class="control-btn"
          v-if="isFocusedView"
          @click="restoreFullGraph"
          title="返回完整图谱"
      >
        ⬅ 返回完整图谱
      </button>
      <button class="control-btn" @click="refreshGraph" title="刷新图谱">
        ↺ 刷新
      </button>
      <!-- ... (其他控制按钮保持不变) ... -->
      <button class="control-btn" @click="resetView" title="重置视图">
        ⟲ 重置
      </button>
      <button class="control-btn" @click="zoomIn" title="放大">
        ＋ 放大
      </button>
      <button class="control-btn" @click="zoomOut" title="缩小">
        － 缩小
      </button>
      <button class="control-btn" @click="togglePhysics" title="切换物理效果">
        {{ isPhysicsEnabled ? '⏸ 暂停布局' : '▶ 启用布局' }}
      </button>
    </div>

    <div class="graph-loading" v-if="isLoading">
      <div class="loading-spinner"></div>
      <p>正在加载知识图谱数据...</p>
    </div>

    <div class="graph-error" v-if="hasError">
      <p class="error-message">{{ errorMessage }}</p>
      <button class="retry-btn" @click="refreshGraph">重新加载</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, onUnmounted, computed } from 'vue';
import { Network } from 'vis-network';
import { DataSet } from 'vis-data';
import type { Options } from 'vis-network';
// 导入新的 API 函数
import { getKnowledgeGraph, getSubgraphByLabels, type Node as ApiNode, type Edge as ApiEdge } from '@/api/knowledge_graph';

/* ---- 内部节点/边类型 (保持不变) ---- */
interface DisplayNode {
  id: string | number;
  label?: string;
  properties?: Record<string, any>;
  [k: string]: any;
}
interface DisplayEdge {
  id: string | number;
  source: string | number;
  target: string | number;
  relation?: string;
  label?: string;
  [k: string]: any;
}
interface DisplayGraphData {
  nodes: DisplayNode[];
  edges: DisplayEdge[];
}

/* ---- vis 节点/边 (保持不变) ---- */
interface GraphNode {
  id: string | number;
  label?: string;
  title?: string;
  color?: any;
  shape?: string;
  font?: any;
  widthConstraint?: any;
  heightConstraint?: any;
  margin?: any;
  originalBorderColor?: string;
  opacity?: number;
  [k: string]: any;
}
interface GraphEdge {
  id: string | number;
  from: string | number;
  to: string | number;
  label?: string;
  color?: any;
  width?: number;
  length?: number;
  smooth?: any;
  font?: any;
  arrows?: any;
  originalColor?: string;
  [k: string]: any;
}

/* ---- 状态 (保持不变) ---- */
const originalGraphData = ref<DisplayGraphData | null>(null);
const graphData = ref<DisplayGraphData | null>(null);
const selectedNode = ref<DisplayNode | null>(null);
const focusedNodeId = ref<string | number | null>(null);
const isFocusedView = ref(false);

const network = ref<Network | null>(null);
const isLoading = ref(true);
const hasError = ref(false);
const errorMessage = ref('');
const isPhysicsEnabled = ref(true);

/* ---- 搜索 (保持不变) ---- */
const searchQuery = ref('');
const searchResults = ref<DisplayNode[]>([]);
const showSearchResults = ref(false);

/* ---- 新增：实体类型选择 ---- */
const entityTypes = ref([
  '开采现场问题类型', '事故等级', '岩石类型',
  '地层类型', '问题处置技术', '事故处置方案', '现场监测设备',
  '处置材料', '开采工艺环节', '技术标准','开采现场事故类型', '安全规程'
]);
const selectedEntityTypes = ref<string[]>([]);
const showEntityTypeDropdown = ref(false);

const toggleEntityTypeDropdown = () => {
  showEntityTypeDropdown.value = !showEntityTypeDropdown.value;
};

const handleEntityTypeSearch = async () => {
  if (selectedEntityTypes.value.length === 0) {
    alert('请至少选择一个实体类型！');
    return;
  }
  isLoading.value = true;
  hasError.value = false;
  showEntityTypeDropdown.value = false; // 关闭下拉菜单
  try {
    const res = await getSubgraphByLabels(selectedEntityTypes.value);
    if (res.code !== 200) throw new Error(res.message || '查询失败');

    const processed: DisplayGraphData = {
      nodes: res.data.nodes as ApiNode[],
      edges: (res.data.edges as ApiEdge[]).map((e: any, i: number) => ({
        id: e.id || `e${i + 1}`,
        source: e.source ?? e.from,
        target: e.target ?? e.to,
        relation: e.relation,
        label: e.label || e.relation || '',
        properties: e.properties || {}
      }))
    };

    // 将查询结果作为当前显示的图数据
    graphData.value = processed;
    // 如果当前不在子图聚焦模式，则将原始数据也更新，以便后续可以返回
    if (!isFocusedView.value) {
      originalGraphData.value = processed;
    }
    renderGraph(processed);
    isFocusedView.value = true; // 标记为子图/筛选视图
    selectedNode.value = null; // 清除之前的选择

  } catch (e: any) {
    hasError.value = true;
    errorMessage.value = e.message || '查询数据时出错';
  } finally {
    isLoading.value = false;
  }
};


/* ---- 颜色缓存 (保持不变) ---- */
const nodeColorsCache = ref<string[]>([]);
const edgeColorsCache = ref<string[]>([]);

const theme = {
  primary: '#2563eb',
  border: '#dbeafe'
};

const nodeTypeColors: Record<string, string> = {
  '概念': '#2563eb',
  '实体': '#0ea5e9',
  '属性': '#1e40af',
  '事件': '#38bdf8',
  '规则': '#60a5fa',
  '默认': '#3b82f6'
};

const nodeColor = computed(() => {
  if (!selectedNode.value) return nodeTypeColors['默认'];
  return nodeTypeColors[selectedNode.value.label as keyof typeof nodeTypeColors] || nodeTypeColors['默认'];
});

/* ---- 属性格式化 (保持不变) ---- */
const formatPropertyKey = (key: string) => {
  const mappings: Record<string, string> = {
    description: '描述',
    create_time: '创建时间',
    update_time: '更新时间',
    source: '来源',
    importance: '重要性'
  };
  return mappings[key] || key;
};

const formatTimestamp = (input: any): string => {
  if (input === null || input === undefined) return '';
  let v = input;
  if (typeof v === 'string' && /^\d+$/.test(v)) v = Number(v);
  if (typeof v === 'number') {
    if (v > 0 && v < 1e12) v = v * 1000;
    if (v >= 1e12 && v <= 9e15) {
      const d = new Date(v);
      if (!isNaN(d.getTime())) {
        const pad = (n: number) => (n < 10 ? '0' + n : '' + n);
        return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
      }
    }
  }
  return String(input);
};

const formatPropertyValue = (key: string, value: any) => {
  if (value === null || value === undefined) return '';
  const lower = key.toLowerCase();
  const looksLikeTimeKey = lower.includes('time') || key.includes('时间') || lower.endsWith('_at');
  const maybeTimestamp =
      (typeof value === 'number' && String(value).length >= 10 && String(value).length <= 13) ||
      (typeof value === 'string' && /^\d{10,13}$/.test(value));
  if (looksLikeTimeKey || maybeTimestamp) return formatTimestamp(value);
  if (typeof value === 'object') {
    try { return JSON.stringify(value); } catch { return String(value); }
  }
  return value;
};

const filteredProperties = computed(() => {
  if (!selectedNode.value?.properties) return [];
  return Object.entries(selectedNode.value.properties)
      .filter(([k]) => k !== '实体名称' && k !== 'name')
      .map(([k, v]) => ({ key: k, value: formatPropertyValue(k, v) }));
});

/* ---- 初始化 ---- */
const initGraph = async () => {
  isLoading.value = true;
  hasError.value = false;
  try {
    const res = await getKnowledgeGraph();
    if (res.code !== 200) throw new Error(res.message || '获取数据失败');
    const processed: DisplayGraphData = {
      nodes: res.data.nodes as ApiNode[],
      edges: (res.data.edges as ApiEdge[]).map((e: any, i: number) => ({
        id: e.id || `e${i + 1}`,
        source: e.source ?? e.from,
        target: e.target ?? e.to,
        relation: e.relation,
        label: e.label || e.relation || '',
        properties: e.properties || {}
      }))
    };
    originalGraphData.value = processed;
    graphData.value = processed;
    renderGraph(processed);
  } catch (e: any) {
    hasError.value = true;
    errorMessage.value = e.message || '加载失败';
  } finally {
    isLoading.value = false;
  }
};

/* ---- 渲染 (保持不变) ---- */
const renderGraph = (data: DisplayGraphData) => {
  const container = document.getElementById('graph-container');
  if (!container) return;

  // 扩展颜色
  const nodeColors = [
    '#52c41a', '#1890ff', '#722ed1', '#fa8c16',
    '#eb2f96', '#13c2c2', '#f5222d', '#faad14',
    '#096dd9', '#389e0d', '#d46b08', '#c41d7f',
    '#531dab', '#08979c', '#ad2102', '#7cb305'
  ];
  const edgeColors = [
    '#52c41a', '#1890ff', '#722ed1', '#fa8c16',
    '#eb2f96', '#13c2c2', '#f5222d', '#faad14',
    '#096dd9', '#389e0d', '#d46b08', '#c41d7f',
    '#531dab', '#08979c', '#ad2102', '#7cb305'
  ];
  nodeColorsCache.value = nodeColors.slice();
  edgeColorsCache.value = edgeColors.slice();

  const nodes = new DataSet<GraphNode>(
      data.nodes.map((n, idx) => {
        const borderColor = nodeTypeColors[n.label as keyof typeof nodeTypeColors] || nodeColors[idx % nodeColors.length];
        return {
          id: n.id,
          label: n.properties?.实体名称 || n.properties?.name || n.label,
          title: n.properties?.description || n.label,
          shape: 'circle',
          color: {
            background: '#ffffff',
            border: borderColor,
            highlight: { background: '#eaf2ff', border: borderColor },
            hover: { background: '#f5f9ff', border: borderColor }
          },
          font: {
            color: '#0f172a',
            size: 14,
            face: 'Segoe UI, Arial',
            strokeWidth: 3,
            strokeColor: '#ffffff'
          },
          originalBorderColor: borderColor
        };
      })
  );

  const edges = new DataSet<GraphEdge>(
      data.edges.map((e, i) => {
        const color = edgeColors[i % edgeColors.length];
        return {
          id: e.id,
          from: e.source,
          to: e.target,
          label: e.label || '',
          color: {
            color,
            highlight: theme.primary,
            hover: color,
            opacity: 0.85
          },
          originalColor: color,
          width: 3,
          length: 200,
          smooth: { type: 'continuous', forceDirection: 'none', roundness: 0.2 },
          font: {
            color: '#0f172a',
            size: 12,
            background: 'rgba(255,255,255,0.9)',
            strokeWidth: 2,
            strokeColor: '#ffffff',
            align: 'horizontal',
            vadjust: 0
          },
          arrows: { to: { enabled: true, scaleFactor: 0.8 } }
        };
      })
  );

  const options: Options = {
    nodes: {
      shape: 'circle',
      size: 34,
      borderWidth: 3,
      borderWidthSelected: 5,
      shadow: { enabled: true, color: 'rgba(30,64,175,0.18)', size: 12, x: 3, y: 3 },
      scaling: { min: 22, max: 44, label: { enabled: true, min: 12, max: 18 } },
      font: {
        color: '#0f172a',
        size: 14,
        face: 'Segoe UI, Arial',
        strokeWidth: 3,
        strokeColor: '#ffffff'
      }
    },
    edges: {
      width: 3,
      selectionWidth: 4,
      length: 100,
      shadow: { enabled: true, color: 'rgba(30,64,175,0.15)', size: 6, x: 2, y: 2 },
      smooth: { enabled: true, type: 'continuous', forceDirection: 'none', roundness: 0.25 },
      color: {
        color: 'rgba(37,99,235,0.75)',
        highlight: theme.primary,
        hover: '#60a5fa',
        opacity: 0.85
      },
      font: {
        color: '#0f172a',
        size: 12,
        background: 'rgba(255,255,255,0.9)',
        strokeWidth: 2,
        strokeColor: '#ffffff',
        align: 'middle',
        vadjust: 0
      },
      labelHighlightBold: false,
      arrows: { to: { enabled: true, scaleFactor: 0.8 } }
    },
    physics: {
      enabled: isPhysicsEnabled.value,
      stabilization: { enabled: true, iterations: 250, updateInterval: 30, fit: true },
      barnesHut: {
        gravitationalConstant: -50000,
        centralGravity: 0.15,
        springLength: 4000,
        springConstant: 0.03,
        damping: 0.28,
        avoidOverlap: 1
      }
    },
    interaction: {
      hover: true,
      hoverConnectedEdges: true,
      selectConnectedEdges: false,
      tooltipDelay: 150,
      hideEdgesOnDrag: false,
      hideNodesOnDrag: false,
      navigationButtons: true,
      keyboard: { enabled: true }
    },
    layout: { improvedLayout: true, clusterThreshold: 150 }
  };

  network.value?.destroy();
  network.value = new Network(container, { nodes: nodes as any, edges: edges as any }, options);

  container.setAttribute(
      'style',
      [
        'background: linear-gradient(135deg, #f8fbff 0%, #f0f6ff 50%, #eaf2ff 100%)',
        'border-radius: 14px',
        // 移除额外边框
        'box-shadow: 0 8px 32px rgba(30,64,175,0.15)',
        'transition: all 0.35s cubic-bezier(0.4,0,0.2,1)'
      ].join(';')
  );

  bindNetworkEvents();
};

/* ---- 高亮 (保持不变) ---- */
const highlightRelatedNodes = (nodeId: string | number) => {
  if (!network.value || !graphData.value) return;
  const body = (network.value as any).body;
  const nodesDataSet = body.data.nodes as DataSet<GraphNode>;
  const edgesDataSet = body.data.edges as DataSet<GraphEdge>;

  const connectedNodes = network.value.getConnectedNodes(nodeId) as (string | number)[];
  const connectedEdges = network.value.getConnectedEdges(nodeId) as (string | number)[];

  const allNodesObj = nodesDataSet.get({ returnType: 'Object' }) as Record<string, GraphNode>;
  const allEdgesObj = edgesDataSet.get({ returnType: 'Object' }) as Record<string, GraphEdge>;

  const nodeUpdates: GraphNode[] = Object.values(allNodesObj).map((n) => {
    const original = graphData.value!.nodes.find((x) => x.id === n.id);
    const nodeType = original?.label || '默认';
    const border =
        nodeTypeColors[nodeType as keyof typeof nodeTypeColors] ||
        n.originalBorderColor ||
        '#2563eb';
    const isTarget = n.id === nodeId;
    const isConn = connectedNodes.includes(n.id!);
    return {
      id: n.id,
      label: n.label,
      color: {
        background: isTarget ? '#dbeafe' : isConn ? '#eff6ff' : '#f8fafc',
        border: isTarget ? border : isConn ? border : '#e5e7eb',
        highlight: { background: '#dbeafe', border },
        hover: { background: '#f5f9ff', border }
      },
      font: { ...(n.font || {}), color: isTarget ? '#0b2f78' : '#0f172a' },
      opacity: isTarget || isConn ? 1 : 0.45
    };
  });

  const edgeUpdates: GraphEdge[] = Object.values(allEdgesObj).map((e) => {
    const isConn = connectedEdges.includes(e.id!);
    const originalColor = (e as any).originalColor || (e.color && e.color.color) || '#2563eb';
    return {
      id: e.id,
      from: e.from,
      to: e.to,
      color: {
        color: isConn ? originalColor : '#d1d5db',
        highlight: theme.primary,
        hover: isConn ? originalColor : '#d1d5db',
        opacity: isConn ? 1 : 0.35
      },
      width: isConn ? 4 : 2
    };
  });

  nodesDataSet.update(nodeUpdates);
  edgesDataSet.update(edgeUpdates);
};

const resetNodeHighlight = () => {
  if (!network.value || !graphData.value) return;
  const body = (network.value as any).body;
  const nodesDataSet = body.data.nodes as DataSet<GraphNode>;
  const edgesDataSet = body.data.edges as DataSet<GraphEdge>;

  const nodesUpdate: GraphNode[] = graphData.value.nodes.map((node, index) => {
    const colorIdx = index % nodeColorsCache.value.length;
    const border =
        nodeTypeColors[node.label as keyof typeof nodeTypeColors] ||
        nodeColorsCache.value[colorIdx];
    return {
      id: node.id,
      label: node.properties?.实体名称 || node.properties?.name || node.label,
      color: {
        background: '#ffffff',
        border,
        highlight: { background: '#eaf2ff', border },
        hover: { background: '#f5f9ff', border }
      },
      font: { color: '#0f172a', size: 14, align: 'center' },
      opacity: 1
    };
  });

  const edgesUpdate: GraphEdge[] = graphData.value.edges.map((edge, index) => {
    const colorIdx = index % edgeColorsCache.value.length;
    const color = edgeColorsCache.value[colorIdx];
    return {
      id: edge.id,
      from: edge.source,
      to: edge.target,
      color: { color, highlight: '#2563eb', hover: color, opacity: 0.85 },
      width: 3
    };
  });

  nodesDataSet.update(nodesUpdate);
  edgesDataSet.update(edgesUpdate);
};

/* ---- 事件绑定 (保持不变) ---- */
const bindNetworkEvents = () => {
  if (!network.value) return;

  network.value.on('click', (params: any) => {
    if (params.nodes.length > 0) {
      const nid = params.nodes[0];
      selectedNode.value = graphData.value?.nodes.find(n => n.id === nid) || null;
      highlightRelatedNodes(nid);
      network.value!.focus(nid, {
        scale: 1.2,
        animation: { duration: 600, easingFunction: 'easeInOutQuad' }
      });
    } else {
      selectedNode.value = null;
      resetNodeHighlight();
    }
  });

  network.value.on('doubleClick', (params: any) => {
    if (params.nodes.length > 0) {
      const nid = params.nodes[0];
      focusNodeAndBuildSubgraph(nid);
    } else {
      if (isFocusedView.value) restoreFullGraph();
      else resetView();
    }
  });

  network.value.once('stabilizationIterationsDone', () => {
    // 可按需处理
  });

  window.addEventListener('resize', handleResize);
};

const handleResize = () => network.value?.redraw();

/* ---- 子图 (保持不变) ---- */
const buildSubgraph = (centerId: string | number): DisplayGraphData | null => {
  if (!originalGraphData.value) return null;
  const all = originalGraphData.value;
  const center = all.nodes.find(n => n.id === centerId);
  if (!center) return null;

  const relatedEdges = all.edges.filter(e => e.source === centerId || e.target === centerId);
  const neighborIds = new Set<string | number>();
  relatedEdges.forEach(e => {
    neighborIds.add(e.source);
    neighborIds.add(e.target);
  });
  const subNodes = all.nodes.filter(n => neighborIds.has(n.id));
  return { nodes: subNodes, edges: relatedEdges };
};

const focusNodeAndBuildSubgraph = (nodeId: string | number) => {
  const sub = buildSubgraph(nodeId);
  if (!sub) return;
  graphData.value = sub;
  isFocusedView.value = true;
  focusedNodeId.value = nodeId;
  selectedNode.value = sub.nodes.find(n => n.id === nodeId) || null;
  renderGraph(sub);
  setTimeout(() => {
    network.value?.focus(nodeId, {
      scale: 1.4,
      animation: { duration: 700, easingFunction: 'easeInOutQuad' }
    });
  }, 100);
};

const restoreFullGraph = () => {
  if (!originalGraphData.value) {
    // 如果原始数据都没有，就重新加载
    refreshGraph();
    return;
  }
  graphData.value = originalGraphData.value;
  isFocusedView.value = false;
  focusedNodeId.value = null;
  selectedEntityTypes.value = []; // 清空选择
  renderGraph(graphData.value);
  selectedNode.value = null;
};

/* ---- 视图控制 (保持不变) ---- */
const refreshGraph = () => {
  network.value?.destroy();
  isFocusedView.value = false; // 重置视图状态
  selectedEntityTypes.value = []; // 清空选择
  initGraph();
};

const resetView = () => {
  network.value?.fit({
    animation: { duration: 900, easingFunction: 'easeInOutQuad' }
  });
  resetNodeHighlight();
  selectedNode.value = null;
};

const zoomIn = () => {
  if (!network.value) return;
  network.value.moveTo({ scale: network.value.getScale() * 1.2 });
};
const zoomOut = () => {
  if (!network.value) return;
  network.value.moveTo({ scale: network.value.getScale() / 1.2 });
};
const togglePhysics = () => {
  isPhysicsEnabled.value = !isPhysicsEnabled.value;
  network.value?.setOptions({ physics: { enabled: isPhysicsEnabled.value } });
};

const handleViewDetails = () => {
  if (!selectedNode.value) return;
  alert(`查看 "${selectedNode.value.properties?.name || selectedNode.value.label}" 的详细信息`);
};

/* ---- 搜索 (保持不变) ---- */
const runSearch = () => {
  const q = searchQuery.value.trim().toLowerCase();
  if (!q || !originalGraphData.value) {
    searchResults.value = [];
    showSearchResults.value = !!q;
    return;
  }
  searchResults.value = originalGraphData.value.nodes
      .filter(n => {
        const name = (n.properties?.实体名称 || n.properties?.name || n.label || '').toString().toLowerCase();
        const desc = (n.properties?.description || '').toString().toLowerCase();
        return name.includes(q) || desc.includes(q);
      })
      .slice(0, 30);
  showSearchResults.value = true;
};

const focusNodeFromSearch = (node: DisplayNode) => {
  showSearchResults.value = false;
  searchQuery.value = node.properties?.实体名称 || node.properties?.name || node.label || '';
  if (isFocusedView.value && !graphData.value?.nodes.find(n => n.id === node.id)) {
    restoreFullGraph();
  }
  setTimeout(() => {
    focusNodeAndBuildSubgraph(node.id);
  }, 50);
};

const handleOutsideClick = (e: MouseEvent) => {
  const target = e.target as HTMLElement;
  if (!target.closest('.graph-search')) showSearchResults.value = false;
  if (!target.closest('.entity-type-selector')) showEntityTypeDropdown.value = false;
};

/* ---- 生命周期 (保持不变) ---- */
onMounted(() => {
  document.addEventListener('click', handleOutsideClick);
  initGraph();
});

onUnmounted(() => {
  document.removeEventListener('click', handleOutsideClick);
  window.removeEventListener('resize', handleResize);
  network.value?.destroy();
});
</script>

<style scoped>
/* ... (原有样式保持不变) ... */
.knowledge-graph-wrapper {
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  padding: 10px;
  background: linear-gradient(180deg, #f8fbff 0%, #ffffff 100%);
  border-radius: 12px;
  border: none; /* 去除外层边框 */
  box-shadow: 0 4px 18px rgba(30, 64, 175, 0.06);
  position: relative;
  height: calc(100vh - 90px);
  display: flex;
  flex-direction: column;
}
.graph-header {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: none; /* 去除下边框 */
  flex-shrink: 0;
}
.graph-title {
  margin: 0;
  color: #1e40af;
  font-size: 1.6rem;
  font-weight: 700;
  letter-spacing: 0.2px;
}
.graph-stats {
  display: flex;
  gap: 16px;
  color: #334155;
  font-size: 0.9rem;
}
.graph-search {
  position: relative;
  width: 260px;
  flex-shrink: 0;
}
.search-input {
  width: 100%;
  padding: 6px 10px;
  border: 1px solid #c7ddff;
  border-radius: 8px;
  font-size: 0.85rem;
  outline: none;
  background: #ffffff;
  transition: border-color 0.18s;
}
.search-input:focus {
  border-color: #2563eb;
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.15);
}
.search-result-list {
  position: absolute;
  top: 110%;
  left: 0;
  right: 0;
  background: #ffffff;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  list-style: none;
  margin: 6px 0 0 0;
  padding: 6px 0;
  max-height: 260px;
  overflow-y: auto;
  box-shadow: 0 6px 22px rgba(30, 64, 175, 0.12);
  z-index: 50;
}
.search-result-item {
  padding: 6px 10px;
  font-size: 0.8rem;
  cursor: pointer;
  color: #0f172a;
  transition: background 0.15s;
  line-height: 1.3;
}
.search-result-item:hover {
  background: #f1f6ff;
}
.search-empty {
  position: absolute;
  top: 110%;
  left: 0;
  right: 0;
  background: #ffffff;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  font-size: 0.75rem;
  padding: 10px;
  text-align: center;
  color: #64748b;
  z-index: 50;
}
.graph-main {
  display: flex;
  gap: 16px;
  flex-grow: 1;
  min-height: 0;
}
.graph-visualization {
  flex: 1;
  background-color: #ffffff;
  border-radius: 14px;
  border: none; /* 去除图区域边框 */
  overflow: hidden;
  position: relative;
}
#graph-container {
  width: 100%;
  height: 100%;
}
.graph-sidebar {
  width: 320px;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  gap: 12px;
}
.sidebar-card {
  background: linear-gradient(180deg, #ffffff 0%, #f7fbff 100%);
  border-radius: 12px;
  box-shadow: 0 6px 18px rgba(30, 64, 175, 0.06);
  border: none; /* 去除侧栏卡片边框 */
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.node-header { margin-bottom: 16px; flex-shrink: 0; }
.node-type-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 0.72rem;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.25);
}
.node-name { margin: 0; color: #0f172a; font-size: 1.25rem; font-weight: 700; }
.node-properties { flex-grow: 1; overflow-y: auto; min-height: 0; }
.properties-title {
  margin: 0 0 12px 0;
  font-size: 1rem;
  color: #1e3a8a;
  font-weight: 600;
  padding-bottom: 6px;
  border-bottom: 1px solid #eaf2ff;
}
.properties-list { margin: 0; padding: 0; list-style: none; }
.properties-list dt {
  font-weight: 600;
  color: #0f172a;
  margin-top: 10px;
  font-size: 0.9rem;
}
.properties-list dd {
  margin: 4px 0 0 0;
  color: #475569;
  font-size: 0.875rem;
  padding-left: 4px;
  word-break: break-all;
}
.no-properties {
  color: #94a3b8;
  font-style: italic;
  padding: 12px 0;
  text-align: center;
}
.node-actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  flex-shrink: 0;
}
.action-btn {
  padding: 9px 12px;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid transparent;
  flex: 1;
}
.action-btn.secondary {
  background-color: #f1f5ff;
  color: #1e3a8a;
  border-color: #dbeafe;
}
.action-btn.secondary:hover { background-color: #e8f0ff; }

.graph-controls {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  justify-content: center;
  flex-shrink: 0;
}
.control-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 7px 14px;
  background: #ffffff;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  color: #1e3a8a;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(30,64,175,0.08);
}
.control-btn:hover {
  background-color: #f1f6ff;
  border-color: #c7ddff;
}
.graph-loading,
.graph-error {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: rgba(255, 255, 255, 0.85);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  z-index: 100;
}
.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e2e8f0;
  border-top: 4px solid #2563eb;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 12px;
}
.graph-error {
  background-color: #fff5f5;
  padding: 24px;
  text-align: center;
  border: 1px solid #fecaca;
}
.error-message {
  color: #dc2626;
  margin: 0 0 16px 0;
  font-size: 0.95rem;
}
.retry-btn {
  padding: 8px 16px;
  background-color: #ef4444;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}
.retry-btn:hover { background-color: #dc2626; }

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 1100px) {
  .graph-main { flex-direction: column; }
  .graph-visualization { height: 420px; }
  .graph-sidebar { width: 100%; max-height: 320px; }
  .graph-search { width: 200px; }
}

/* 新增样式 */
.graph-search-area {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.entity-type-selector {
  position: relative;
}

.selector-btn {
  background: #ffffff;
  border: 1px solid #c7ddff;
  border-radius: 8px;
  padding: 6px 10px;
  font-size: 0.85rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1e3a8a;
}

.selector-btn .arrow-down {
  font-size: 0.6rem;
  transform: scaleY(0.8);
}

.dropdown-menu {
  position: absolute;
  top: 110%;
  left: 0;
  background: #ffffff;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  padding: 6px 0;
  max-height: 300px;
  overflow-y: auto;
  box-shadow: 0 6px 22px rgba(30, 64, 175, 0.12);
  z-index: 50;
  width: 200px;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  font-size: 0.85rem;
  cursor: pointer;
  color: #0f172a;
  transition: background 0.15s;
}

.dropdown-item:hover {
  background: #f1f6ff;
}

.dropdown-item input[type="checkbox"] {
  width: 14px;
  height: 14px;
}

.search-btn {
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: #2563eb;
  color: #ffffff;
  border: 1px solid #2563eb;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.15);
}

.search-btn:hover {
  background-color: #1d4ed8;
}
.robot-float {
  position: fixed;
  right: 30px;
  bottom: 30px;
  width: 120px;
  z-index: 999;
}
</style>
