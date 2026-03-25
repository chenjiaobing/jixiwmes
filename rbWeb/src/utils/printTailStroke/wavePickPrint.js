import store from '@/store'
import { getAction } from '@/api/manage'
import { lodopDesignPreview } from '@/utils/printTailStroke/lodopTemplate'
import { sendSock, createWebSocket, closeSock } from '@/utils/webSocket'
import { pddPrintData } from '@/utils/printTailStroke/printTool'
import { message as Message } from 'ant-design-vue'
import { filterPrintDate } from '@/utils'
/**
 * 打印尾程面单
 * @param orderCodeList 波次单号,多个逗号隔开
 * 快递单号/交易单号 -查单号数据/busi/busiOm/printInfo,入参bcNo，取波次号 - omNo
 * 获取pdd相关数据 - /busi/busiOm/printInfoPdd,入参orderCodeList，取订单号
 * 获取打印模板 /busi/busiOm/tocPrintTemplate，入参id，模板id
 */
export async function tailStrokePrint(orderCode) {
  return new Promise(async (resolve, reject) => {
    if (!orderCode) return reject(false)
    const printTemIdList = store.state.user.printTemIdList
    await getAction('/busi/busiOm/printInfo', { bcNo: orderCode }).then(async res => {
      const { code, result, message } = res
      console.log(result)
      if (code == 200) {
        const promiseArr = []
        if (!result.length) {
          Message.error('暂无该单号数据！')
          reject(false)
        }
        const pddOrderCode = result.map(item => item.orderCode).join(',')
        // 获取pdd相关数据
        const goodsData = await getAction('/busi/busiOm/printInfoPdd', { orderCodeList: pddOrderCode }).then(res => {
          const { code, result, message } = res
          if (code == 200) {
            return result
          } else {
            Message.error(message)
            reject(false)
          }
        })
        result.forEach(async(item, index) => {
          // 拼多多相关数据
          item.goodsList = []
          goodsData.forEach((pitem, index) => {
            if (pitem.orderCode == item.orderCode) {
              item.goodsList.push(pitem)
            }
          })
          if (item.platformName.indexOf('拼多多') != -1) {
            // 拼多多渠道参数
            const params = {
              data: {
                fjxh: item.fjxh || '',
                printRemark: item.remark || '',
                originalOrderNo: item.orderCode || '',
                orderNo: item.declareOrderNo || '',
                clientName: item.shopsName || '',
                encryptedData: ''
              },
              printData: {}
            }
            if (item.originPdfInfo) {
              const { printData } = JSON.parse(item.originPdfInfo)
              const { pdd_waybill_get_response } = JSON.parse(printData)
              const { modules } = pdd_waybill_get_response
              const { print_data } = modules[0]
              params.printData = JSON.parse(print_data)
            }
            // originPdfInfo:item.originPdfInfo ? JSON.parse(item.originPdfInfo) : {}
            if (item.goodsList.length) {
              // orderBodys: "葡奥奶蓟草胶囊",
              // orderBodysAndQty: "葡奥奶蓟草胶囊 数量:2.00000",
              params.orderBodys = item.goodsList.map(good => good.goodsName).join(',')
              params.orderBodysAndQty = item.goodsList.map(good => `${good.goodsName} 数量:${good.goodsNumber || ''}`).join(',')
            }
            /**
             * 1.创建连接
             * 2.发起pdd打印
             * */
            createWebSocket(async (res) => {
              // console.log('接收数据', res)
              if (res.code && res.type == '0') {
                // 获取打印机名称
                await sendSock({ cmd: 'getPrinters', requestID: '0', version: '1.0' })
              } else if (res.cmd === 'getPrinters') {
                const printData = await pddPrintData(params)
                // console.log('pdd打印报文', printData)
                await sendSock(printData)
                // 打印次数
                if ((result.length - 1) == index) {
                  resolve(true)
                }
              }
            })
          } else {
            promiseArr.push(
              new Promise((resolve, reject) => {
                item.acceptManAddress = item.acceptCountry + item.acceptProvince + item.acceptCity + item.acceptCounty + item.acceptManAddress
                item.sendManAddress = item.sendCountry + item.sendProvince + item.sendCity + item.sendCounty + item.sendManAddress
                item.linkName = `${item.sendLink || ''}转${item.acceptLink || ''}`
                item.dispatchSite = item.labelDispatchSite // 派件站点名称
                item.startCenter = item.labelStartCenter // 始发分拣中心 startCenter
                item.destCenter = item.labelDestCenter // 目的分拣中心 destCenter
                item.startCenterCode = `${item.labelStartCrossCode}${item.labelStartTabletrolleyCode ? '-' + item.labelStartTabletrolleyCode : ''}`
                item.destCenterCode = `${item.labelEndCrossCode}${item.labelEndTabletrolleyCode ? '-' + item.labelEndTabletrolleyCode : ''}`
                item.road = item.labelRoad ? `|${item.labelRoad}|` : '' // 路区
                item.jdTransferCode = `${item.transferCode}-1-1-`
                item.labelGoodsItem = item.labelGoodsItem ? JSON.parse(item.labelGoodsItem) : [] // 货品信息
                let temKey = ''
                Object.keys(printTemIdList).forEach(key => {
                  if (item.dispService.indexOf(key) != -1) {
                    temKey = key
                  }
                })
                if (!temKey) {
                  Message.error(`暂无该单号:${item.orderCode}模板数据！`)
                  reject(false)
                }
                //
                getAction('/busi/busiOm/tocPrintTemplate', {
                  id: printTemIdList[temKey]
                }).then(temRes => {
                  console.log(temRes)
                  const { code, result, message } = temRes
                  if (code == 200) {
                    if (!result.length) {
                      Message.error(`暂无${item.dispService}模板数据！`)
                      reject(false)
                    }
                    result[0].content = JSON.parse(result[0].content)
                    // "圆通":"1643860317555425282",
                    // "中通":"1643913100174327809",
                    // "京东":"1644268859047313409",
                    // "韵达":"1645267305829060609",
                    // "八达通":"1645607831296102401"
                    if (temKey == '圆通') {
                      item.fourSegmetCode = `${item.firstSectionCode || ''}${item.secondSectionCode ? '-' + item.secondSectionCode : ''}${item.thirdSectionCode ? '-' + item.thirdSectionCode : ''}${item.fourthSectionCode ? '-' + item.fourthSectionCode : ''}`
                      // item.date = item.date.replace(/-/ig, '/')
                      item.date = filterPrintDate(item.date, '{y}/{m}/{d}')
                    } else if (temKey == '中通') {
                      item.fourSegmetCode = `${item.firstSectionCode || ''}${item.secondSectionCode ? '-' + item.secondSectionCode : ''}${item.thirdSectionCode ? '-' + item.thirdSectionCode : ''} ${item.fourthSectionCode || ''}`
                    } else if (temKey == '京东') {
                      item.allCode = `[${item.customerCode}][${item.labelChannelCode || ''}]`
                      item.goodsName = item.labelGoodsItem ? item.labelGoodsItem.map(item => `${item.goodsEName}(${item.goodsCName})*${item.pieceNumber}`).join(';') : ''
                    } else if (temKey == '韵达') {
                      item.fourSegmetCode = `${item.firstSectionCode || ''} ${item.secondSectionCode || ''}${item.thirdSectionCode ? '-' + item.thirdSectionCode : ''} ${item.fourthSectionCode || ''}`
                      item.goodsName = item.labelGoodsItem.length ? item.labelGoodsItem.map(item => `${item.goodsCName}`).join(';') : ''
                      item.date = filterPrintDate(item.date, '{y}年{m}月{d}日{h}时')
                    } else if (temKey == '八达通') {
                      // receiptTime - 签收时间
                      item.receiptTime = filterPrintDate(item.receiptTime, '{y}年{m}月{d}日')
                      item.goodsName = item.labelGoodsItem.length ? item.labelGoodsItem.map(item => `${item.goodsCName}`).join(' ') + `*${item.labelGoodsItem.length};` : ''
                    }
                    item.printTemplate = result[0]
                    resolve(item)
                  } else {
                    reject(false)
                  }
                })
              })
            )
          }
        })
        if (promiseArr.length) {
          // datas[0].printTemplate.content
          Promise.all(promiseArr).then(res => {
            console.log(res)
            lodopDesignPreview(res, '', 'ibs 2C Print')
            resolve(true)
          }).catch(err => console.log(err))
        }
        // console.log('promiseArr', promiseArr)
      } else {
        Message.error(message)
        reject(false)
      }
    })
  })
}
