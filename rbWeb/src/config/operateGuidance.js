/**
 * 操作指引配置文件
 * 
 * 使用说明：
 * 1. 在此文件中配置各页面的操作指引内容
 * 2. 支持配置指引图片 URL、步骤说明、帮助文本等
 * 3. 可在后端数据库 comconf_wf 表中存储配置，通过 API 动态加载
 */

export const operateGuidanceConfig = {
  // ==================== BMS 计费管理模块 ====================
  
  // 成本分摊
  'bms.allocationList': {
    title: '💡 成本分摊操作指引',
    tag: { text: '新手必看', color: 'red' },
    wfUrl: '/static/images/bms/allocation-guide.png', // 指引图片路径
    stepTips: [
      { 
        text: '选择分摊规则', 
        description: '点击「执行费用分摊」按钮，在弹窗中选择合适的分摊规则（如按工时分摊、按机器工时分摊等）',
        img: '/static/images/bms/step1.png'
      },
      { 
        text: '填写分摊信息', 
        description: '输入分摊日期和待分摊总额，系统会根据选择的分配基数自动计算各成本对象的分配比例',
        img: '/static/images/bms/step2.png'
      },
      { 
        text: '确认并执行', 
        description: '确认信息无误后点击确定，系统将自动生成成本分摊记录并保存',
        img: '/static/images/bms/step3.png'
      },
      { 
        text: '查看分摊明细', 
        description: '在列表中查看已生成的分摊记录，支持按规则 ID、分摊日期等条件筛选',
        img: '/static/images/bms/step4.png'
      }
    ],
    helpText: '温馨提示：成本分摊是将总费用按照一定规则分配到不同的成本对象（如部门、仓库、供应商等）。',
    helpDescription: '分配基数包括工时、机器工时、数量、金额等维度，请根据实际业务选择合适的分摊规则。'
  },

  // 预算管理
  'bms.budgetList': {
    title: '💡 预算控制操作指引',
    tag: { text: '重要功能', color: 'orange' },
    wfUrl: '/static/images/bms/budget-guide.png',
    stepTips: [
      { 
        text: '编制预算', 
        description: '点击「编制预算」按钮，填写部门编码、预算类型、预算期间和金额等信息',
        img: '/static/images/bms/budget-step1.png'
      },
      { 
        text: '查看执行情况', 
        description: '在列表中查看各月预算的执行率，黄色预警（≥80%）表示接近预算上限，红色预警（≥100%）表示已超预算',
        img: '/static/images/bms/budget-step2.png'
      },
      { 
        text: '预算调整', 
        description: '对需要调整的预算点击「调整」按钮，填写调整后金额和原因，超过 50% 的调整幅度需要二次确认',
        img: '/static/images/bms/budget-step3.png'
      },
      { 
        text: '预算控制', 
        description: '强控方式的部门超预算时将无法提交费用申请，弱控方式仅发送预警提示',
        img: '/static/images/bms/budget-step4.png'
      }
    ],
    helpText: '温馨提示：预算管理用于控制和监控各部门的费用支出情况。',
    helpDescription: '执行率 = 实际金额 / 预算金额 × 100%，建议控制在 80% 以内，避免超支。'
  },

  // 对账管理
  'bms.reconciliationList': {
    title: '💡 对账管理操作指引',
    tag: { text: '自动对账', color: 'green' },
    wfUrl: '/static/images/bms/reconciliation-guide.png',
    stepTips: [
      { 
        text: '执行自动对账', 
        description: '点击「执行自动对账」按钮，选择对账日期和类型（入库/出库/成本），系统自动对比 WMS 和 BMS 数据',
        img: '/static/images/bms/recon-step1.png'
      },
      { 
        text: '查看对账结果', 
        description: '在列表中查看对账记录，状态包括：已匹配（绿色）、已处理（蓝色）、有差异（红色）',
        img: '/static/images/bms/recon-step2.png'
      },
      { 
        text: '处理差异', 
        description: '对有差异的记录点击「处理」按钮，选择处理方式（同意 WMS 数据/同意 BMS 数据/手动调整）并填写说明',
        img: '/static/images/bms/recon-step3.png'
      },
      { 
        text: '查看详情', 
        description: '点击「详情」按钮查看完整的对账信息，包括 WMS 和 BMS 的数量、金额及差异金额',
        img: '/static/images/bms/recon-step4.png'
      }
    ],
    helpText: '温馨提示：对账管理用于自动发现和处理 WMS 与 BMS 两个系统间的数据差异。',
    helpDescription: '差异金额超过 0.01 元将标记为"有差异"状态，需要人工介入处理。'
  },

  // 毛利分析
  'bms.profitAnalysis': {
    title: '💡 毛利分析操作指引',
    tag: { text: '数据分析', color: 'blue' },
    wfUrl: '/static/images/bms/profit-guide.png',
    stepTips: [
      { 
        text: '选择查询期间', 
        description: '设置开始日期和结束日期，可以选择年度、季度或月度进行分析',
        img: '/static/images/bms/profit-step1.png'
      },
      { 
        text: '查看统计概览', 
        description: '顶部显示销售收入、销售成本、毛利总额和毛利率四个关键指标',
        img: '/static/images/bms/profit-step2.png'
      },
      { 
        text: '分析明细数据', 
        description: '在表格中查看各客户或产品的毛利贡献情况，支持按销售收入、成本、毛利等字段排序',
        img: '/static/images/bms/profit-step3.png'
      },
      { 
        text: '识别盈利重点', 
        description: '通过毛利率标签快速识别高毛利产品（绿色≥30%）和低毛利产品（橙色<10%）',
        img: '/static/images/bms/profit-step4.png'
      }
    ],
    helpText: '温馨提示：毛利分析用于评估各客户或产品的盈利能力。',
    helpDescription: '毛利率 = (销售收入 - 销售成本) / 销售收入 × 100%，建议重点关注毛利率高的产品和客户。'
  },

  // ==================== 其他模块示例 ====================
  
  // 入库管理
  'wms.inboundList': {
    title: '💡 入库管理操作指引',
    tag: { text: '核心功能', color: 'purple' },
    wfUrl: '',
    stepTips: [
      { 
        text: '创建入库单', 
        description: '点击「新增」按钮，填写入库单信息，包括供应商、物料、数量等',
        img: ''
      },
      { 
        text: '入库验收', 
        description: '质检人员对入库物料进行检验，填写检验结果',
        img: ''
      },
      { 
        text: '确认入库', 
        description: '验收合格后确认入库，系统自动更新库存',
        img: ''
      }
    ],
    helpText: '温馨提示：入库管理用于管理物料的入库流程。',
    helpDescription: '所有入库操作都需要经过验收环节，确保物料质量。'
  },

  // 出库管理
  'wms.outboundList': {
    title: '💡 出库管理操作指引',
    tag: { text: '高频功能', color: 'cyan' },
    wfUrl: '',
    stepTips: [],
    helpText: '温馨提示：出库管理用于管理物料的出库流程。',
    helpDescription: '请确保出库单审核通过后再进行拣货和发货操作。'
  }
}

/**
 * 从后端动态加载操作指引配置
 * @param {string} moduleCode - 模块编码（如：bms.allocationList）
 * @returns {Promise<Object>} 配置对象
 */
export async function loadGuidanceConfig(moduleCode) {
  try {
    // 优先尝试从后端 API 加载配置
    const request = await import('@/api/manage')
    const response = await request.default({
      url: '/wmsConfig/comconfWf/queryByModule',
      method: 'get',
      params: { moduleCode }
    })
    
    if (response.data && response.data.code === 200 && response.data.data.configured) {
      const backendConfig = response.data.data
      // 合并本地配置和后端配置（后端优先）
      return {
        title: `💡 ${backendConfig.moduleName || '操作指引'}`,
        tag: { text: '新手必看', color: 'blue' },
        wfUrl: backendConfig.wfUrl || '',
        stepTips: [], // 可以从 remark 字段解析或扩展 JSON 字段
        helpText: backendConfig.remark || '',
        helpDescription: '',
        ...operateGuidanceConfig[moduleCode] // 本地配置作为补充
      }
    }
    
    // 如果后端没有配置，返回本地配置
    return operateGuidanceConfig[moduleCode] || {}
  } catch (error) {
    console.error('加载操作指引配置失败:', error)
    // 出错时返回本地配置
    return operateGuidanceConfig[moduleCode] || {}
  }
}

export default operateGuidanceConfig
