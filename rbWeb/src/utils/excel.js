import LAY_EXCEL from 'lay-excel'

const exportArrayToExcel = (data) => {
    STYLE.map((item) => {
        LAY_EXCEL.setExportCellStyle(data, item.title, item.data)
    })
    const colConf = LAY_EXCEL.makeColConfig({
        A: 80, B: 200, C: 80, D: 80, E: 80, F: 180
      })
      const rowConf = LAY_EXCEL.makeRowConfig({ 0: 50, 1: 30, 2: 30, 3: 30, 4: 30, 5: 30, 6: 30, 7: 30, 8: 30, 9: 30, 10: 30, 11: 30, 12: 30, 13: 30, 14: 30, 15: 30, 16: 30, 17: 30, 18: 30, 19: 30, 20: 30, 21: 30, 22: 30, 23: 30, 24: 30, 25: 30, 26: 30, 27: 30, 28: 30, 29: 30, 30: 30 }, 30) // 第0行
    LAY_EXCEL.exportExcel(
        { 第一页: data },
        '导出接口数据.xlsx',
        'xlsx',
        {
            extend:
            {
            第一页: {
                // 以下配置仅 sheet1 有效
                '!cols': colConf,
                '!rows': rowConf
            }
            }
        }
      )
}

const STYLE = [
    {
        title: 'A1:F31',
        data: {
            s: {
                font: {
                    color: { rgb: '000000' },
                    sz: '16',
                    bold: false
                },
                alignment: { horizontal: 'center', vertical: 'center', wrapText: true }
            }
        }
    }
]
export default {
  exportArrayToExcel
}
