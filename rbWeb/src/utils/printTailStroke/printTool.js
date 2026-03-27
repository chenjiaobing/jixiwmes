import store from "@/store";
/**
 *
 * @param printerName - 打印机名称
 * @param printData - 打印数据
 * @returns {{task: {preview: boolean, notifyType: string[], documents: [{contents: [{ver: string, signature: string, encryptedData: string, templateUrl: string}, {data: {orderBodysAndQty: string, originalOrderNo: string, orderNo: string, clientName: string, orderBodys: string, printRemark: null, fjxh: string}, templateURL: string}], documentID: string}], printer: string, previewType: string, taskID: string}, requestID: string, cmd: string, ERPId: number, version: string}}
 */
function pddPrintData(infoData, printerName) {
  let timer = new Date().getTime()
  printerName = printerName || store.state.user.printerName
  // const {} = printData
  // console.log('打印机:', printerName)
  return {
    "ERPId":303379400, // 固定值
    "cmd":"print", // 固定值
    "requestID":String(timer), // 发送请求id guid
    "task": {
      "documents":[
        {
          "contents":[
            // {
            //   "encryptedData": "50830ac2124673c1abf81fc49c845bd5c55e9e4d1b2d03cd5f7b5445b79a95d763c60072c76649bec3effe329c02bc8c212ae02b68e3a6ddbfff9434a01459495ade2fe1a100c35671e566286e62e97895d083a2b4290e60832ec4f09aae1d87c2545b503413c21c8e8447996036b9c2aa3c1adbcb08d5b23216a1eefe8be000fc0bb5220bc2dd8c71c41ea45177b51fd38b55d4ed036ca4336176642f345979e4906a47c874b2c2e94c8ce897338b4915481de6d5bf94fddb136621cfd1b49dde455cb21870bf78aa17a75a8f339861e68df1f5faf664db3f5f4ee7e72d0981d040aa35d4204daaf0e4f3cfc7b79af693671b245c9cd739f24938f106b1e37839e5caacfd2e6567cfff554958ca0a0c58a19b591e0c667526437c894165e002d7295adadf0dd815967c58988ad47fccf473d5546e1ab7db4efd055b0dfe6241eba733915cf46be9d9825d67fe7ad442e21fd03d074f5648e5f4dee48472a63cf443525743007c55bdf57685e27054096f8bbba80b725376ddac457d3176617a3b067b5c50efb421130a314afd84a381894c65401466af3cd51745c72eb6cfd7454b600fcf018c81bb7fea97adf58f9b7c39fce86823a7b49a17a628f249153428c687869c3652aaad7564821890c24e7beda9ae184a38878b7a0753679fe4349483c429f068137980c6729559a8c6fca81ce27759e28113dda7b6c30a5fe108afa485eaf45d5471950f2b24eaf8384c92b04c0bb1a6d497a7f5d5a5b3164b5ea1159842e3126b52815e8f8f7173ea71a9929c9d0ecc9b6f7c80a01cd321bb0c275f79a30bc0e6c6ec39dd41052887c4912d503b30a35ed0f38ee91cdb0d72cc5d338fdfc40bd1498f17ecc8ca52badb3e6d6a682511c85a37b74899c1bbd1255def53fccd03e78bb90618c52ee3b5b280f1c3c38fdeef63eca85d6ea079fd6a1fae45cb1d38ff73e76583dd8731d760e80dbd795e41a4c531d3e65d4ea244edb70bd1ca4529f7c8dff7bc964c8f5d9310651bdea5dd912f0ead3003c9cc7507d9c8fed37b4248b11331515ce695daf7266a1782a7823d376cc577fbf2de7d136affc9fdcec6bb7df9440f74a774bef3dd904e042b274b534286ba347cbe63a100af3100f0c51dc10dfcf807c4a20a5fd0516e297a28aaa50d67a51961b49120781c3a9af36969d4ffba08dcdd575ff9f37389913809ecf59d34352e675f7abc62dea6b2028863012df5080696d48bfdf15e3662d608bed0d24b10b3e8ac9205d01be91d39fb49905573f46a8dbd6926e0cca7b79332f9fbbafc1c56b0c987521e71107762066689c61d517fac80c8104a5661373916b0e806a8350ab7c9ee74a9aeaa45e2569777fa0aa553349cd8db27fda91e9ea6aac501aa4c8dae65fd80ca57e0ec6d5813e77cc39d65145ab960b3a77614a2670a9e5fee58a477e3a8fecfbb46153d172d2bf2897a846329e1dd5866a75a0c19b62c0de1bc4eef9062ed5465c282bb1e72bcf809f21c0898db7784d6e6b5e51132b38d2fec80a7840430069b62196609f9600a3aa9f9658549612fc154fd2a1dd85094f85e76bfa54d927c722e4fdc90ded3c4b2e2645c73c373d91da984e6fb5c9a4fe87ae1d1adf4344b81b94d0f43e3e3b34407b6a6ae06af3bf1cfe544ebe46163e0c793b57d2fa25dceb8c43d9e146c39a3db3d0af87043023dedf8af0130d377d10466302bb646081b9250863dffbd61d56f77a78be61522081f22a5cb3073c64b9a8acd2c3da921ee49cf03a019bb93c8c87f0a905a56a75b78d5969df37f2e36d45decbbf4cba4945561f78d4ac1b6f8dd2fe388b8d668160451e193b6fee4b823012ad9042b84e62a4ee9292dce97cd01f232072a8e9a467db714ade153da81a9c82cc661f9ad8145992248353c4294a4f048efc1b49edef750650984aa026fc400ccd52d59d2244225b437694646a555bbc3f80129e17e005d437c785bae0e1d9453f74c7d43d02f90c2bb1e1381274e1bf6e1b7adbbe96f3d80b4d40bda11f102f99c11bfb2f9ef7902bf7322ae9d54c64df1cb8c6baa088e505492c54e3c00bd154cd0141a7300434b7ef7ad92475bd2029a55eceed9e99980a2f3b320e18b853ba4adc8d34fa76bf47a8d76e112a9832ccf0648249bd0b24ec86373bfcf1a2a927b35ea7d5d9f918150ff3466e4669291d22247f7d46e39d6291b4bcc2d87f9d1cdac541d7d4c8b1c0a69561524616fca8bddbbc6b26a59a889a13aa109169c1ac6569020e57e3aecf7d12bc171eee3fbe780bb379c5e06ef615a3fad0253d6d70081a599437f3c144ffd9b3fa74b9fd85263994f7d6f1c52170a582c2902dc359639e85c9a2c96d46f83be79ba556f0f51d7b5e4877dd8a5c935964716f254f8411e996dcd79b547e6957845f82ceccfc2a6c24088c7a83a36388777fc332a14171744424211aef0404774d8e819801e3ffac77e1767d23f7bf453b3b8ab4e5bce87af54911849d979bdfb297c917e60a1747649dff381c5b691fae5bc513cf60469933561fccc5d627d216cfaa3e9bf4bb7a93ddbe4639454538b3343e058561d63b417706044b8e804fd010b6737af3d6b82137d17f70ef3918bdebe401d9cec532afd6035d56f505f0c823e77a3f91baa19a7dc69cc6c4d2549aa41f21d93f524f5565ce4f1a7d99a9384283e0a129517a2e9ebd80db37073983d3fcd58aaa7ff398e3f7972299862df7304571ce73663aad7e8ad55732b8e26d6ed15c5a09e94bd58fc930107954f61c8b486cab05cdb59913698fc0e547553a5e94690e0af21513d699f2f0f2e7940995b0a95e91ec13df98cdde89f45de2ad7a7627a178353cdc2dc22cc77f131dc50bb1b8480492be89a4a1af3f49394617b74cd1eec27d76872e8e72b69d3b87feb85904c1af06217dcfa3856b4f5b3c902253e3aed1d8ad6?v=8&pv=1",
            //   "signature": "I5+3JBz4FWBfcb0sgexqmxPWsqmR8/oztEInLswdLYBneLzaoN+0dk0/S/ftKKiSuYtaojEMQmsgYsowprC/r5edj1JAWuCs+B6fGUNtRktfqk5A6gWUMnVjaC3vIGxPgzuryxbFSaxaPARXC8RVuNPryIbJiGbe89458dxY3xY=",
            //   "templateUrl": "https://file-link.pinduoduo.com/ztointer_one",
            //   "ver": "8"
            // },
            infoData['printData'],
            {
              // "data":{
              //   "fjxh": "分拣序号:9",
              //   "printRemark": null,
              //   "orderBodys": "葡奥奶蓟草胶囊",
              //   "orderBodysAndQty": "葡奥奶蓟草胶囊 数量:2.00000",
              //   "originalOrderNo": "230620-493334045522139",
              //   "orderNo": "XP2123062015500126357021006399",
              //   "clientName": "Accontrition海外专营店"
              // },
              "data":infoData['data'],
              "templateURL": "https://pos-file.pinduoduo.com/express-common-no-cache/common/xmltemplate/isvtemplate_4ea63a12-093d-4a87-8295-a33ef07e62b1.xml" // 固定值
            }
          ],
          "documentID": String(timer + 1) // 文档唯一id,建议使用面单号 guid
        }
      ],
      "notifyType": [
        "print" // 固定值
      ],
      "preview": false, // 固定值
      "previewType": "image", // 固定值
      // "printer": "Fujitsu LPK140", // 打印机名称
      "printer":printerName,
      "taskID": String(timer + 2) // 任务id 每个打印任务分配不同且唯一的ID guid
    },
    "version": "1.0"
  }
}

export {pddPrintData};
