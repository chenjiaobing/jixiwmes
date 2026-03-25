import saveAs from 'file-saver'
import Excel from 'exceljs'

export function ExportTemplate(header, columns, dataList, expertName) {
    const EXCEL_TYPE =
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8'
    const workbook = new Excel.Workbook()
    workbook.created = new Date()
    workbook.modified = new Date()
    const worksheet = workbook.addWorksheet('sheet1', { views: [{ showGridLines: true }] })
    worksheet.properties.defaultRowHeight = 25
    const columns2 = []
    columns.map((item, index) => {
        item.style = { alignment: { vertical: 'middle', horizontal: 'center' } }
        item.width = 25
        const item1 = {
            style: { alignment: { vertical: 'middle', horizontal: 'center' } },
            width: 25,
            key: item.key
        }
        columns2.push(item1)
    })
    worksheet.columns = columns2
    const row1 = worksheet.getRow(1)
    const row2 = worksheet.getRow(2)
    const row3 = worksheet.getRow(3)
    let index1
    columns.map((item, index) => {
        row3.getCell(++index).value = item.header
        index1 = index
    })
    const cell1 = row1.getCell(index1)
    const cell2 = row2.getCell(index1)
    row1.getCell(1).value = ' '
    row2.getCell(1).value = ' '
    worksheet.mergeCells(`A1:${cell1._address}`)
    worksheet.mergeCells(`A2:${cell2._address}`)
    worksheet.addRows(dataList)

    console.log(dataList, columns, columns2, '------')
    workbook.xlsx.writeBuffer().then((buffer) => {
    const blob = new Blob([buffer], { type: EXCEL_TYPE })
    saveAs(blob, `${expertName}.xls`)
    })
}
