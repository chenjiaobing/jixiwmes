import { getLodop } from '@/utils/printTailStroke/LodopFuncs'

let LODOP = null

export function lodopNewPage(data, template) {
  const printItems = JSON.parse(JSON.stringify(template.items))
  for (let y = 0; y < printItems.length; y++) {
    if (printItems[y].field) {
      const value = data[printItems[y].field]
      printItems[y].value = value != null && value != 'null' ? value : ''
    }
  }
  LODOP.NEWPAGE()
  for (let i = 0; i < printItems.length; i++) {
    const obj = printItems[i]
    if (obj.type == '竖线') {
      // LODOP.ADD_PRINT_LINE(obj.y, obj.x, (obj.y * 1 + obj.height * 1), (obj.x), 0, 1);
      LODOP.ADD_PRINT_LINE(obj.y, obj.x, (obj.y * 1 + obj.height * 1), (obj.x), obj.lineWidth ? 0 : 3, obj.lineWidth)
    } else if (obj.type == '横线') {
      // LODOP.ADD_PRINT_LINE((obj.y), (obj.x), (obj.y), ((obj.x * 1 + obj.width * 1)), 0, 1);
      LODOP.ADD_PRINT_LINE((obj.y), (obj.x), (obj.y), ((obj.x * 1 + obj.width * 1)), obj.lineWidth ? 0 : 3, obj.lineWidth)
    } else if (obj.type == '矩形') {
      LODOP.ADD_PRINT_SHAPE(2, (obj.y), (obj.x), obj.width, obj.height, 0, obj.boldWidth || 1)
    } else if (obj.type == '圆形') {
      LODOP.ADD_PRINT_SHAPE(3, (obj.y), (obj.x), obj.width, obj.height, 0, obj.boldWidth || 1)
    } else if (obj.type == '文本' || obj.type == '打印项') {
      // 反白功能
      // LODOP.ADD_PRINT_SHAPE(2,175,43,100,60,0,1,"#FF0000");//一个矩形设置颜色为#FF0000
      // LODOP.SET_PRINT_STYLEA(0,"FontColor","#0000FF"); //设置字体颜色
      // LODOP.ADD_PRINT_HTM(intTop,intLeft,intWidth,intHeight,strHtml)
      if (obj.antiWhite) {
        LODOP.ADD_PRINT_SHAPE(4, (obj.y), (obj.x), (obj.width), (obj.height), 0, 1, '#000000')// 一个矩形设置颜色为#FF0000
      }
      if (obj.alignItems) {
        // font-weight:${obj.bold ? '900' : 'normal'};
        LODOP.ADD_PRINT_HTM((obj.y), (obj.x), (obj.width), (obj.height),
          `<div
              style="display:flex;height: 100%;
                      font-weight:${obj.bold ? 'bolder' : 'normal'};
                      align-items: ${obj.alignItems};
                      font-size:${obj.fontSize}pt;
                      justify-content:${obj.textAlign};
                      color:${obj.antiWhite ? '#FFFFFF' : '#000000'};
                      font-family:'Microsoft YaHei';
                      "
           >${obj.value}</div>`)
        if (obj.bold) {
          LODOP.SET_PRINT_STYLEA(0, 'Bold', obj.bold ? 1 : 0)// 字体加粗
        }
        // LODOP.SET_PRINT_STYLEA(0,"FontColor","#FFFFFF"); //设置字体颜色
        // LODOP.SET_PRINT_STYLEA(0, "FontName", "微软雅黑");//设置字体
      } else {
        LODOP.ADD_PRINT_TEXT((obj.y), (obj.x), (obj.width), (obj.height), obj.value)
        if (obj.TextFrame) {
          LODOP.SET_PRINT_STYLEA(0, 'TextFrame', parseInt(obj.TextFrame))// 字体加粗
        }
        if (obj.fontSize) {
          LODOP.SET_PRINT_STYLEA(0, 'FontSize', obj.fontSize)// 设置字体大小，单位pt
        }
        if (obj.textAlign) {
          LODOP.SET_PRINT_STYLEA(0, 'Alignment', (obj.textAlign == 'center') ? 2 : (obj.textAlign == 'left' ? 1 : 3))// 设置对齐方式
        }
        LODOP.SET_PRINT_STYLEA(0, 'FontName', '微软雅黑')// 设置字体
        if (obj.bold) {
          LODOP.SET_PRINT_STYLEA(0, 'Bold', obj.bold ? 1 : 0)// 字体加粗
        }
      }
      // LODOP.ADD_PRINT_TEXT((obj.y), (obj.x), (obj.width), (obj.height), obj.value);
      // if (obj.TextFrame) {
      //   LODOP.SET_PRINT_STYLEA(0, "TextFrame", parseInt(obj.TextFrame));//字体加粗
      // }
      // if (obj.fontSize) {
      //   LODOP.SET_PRINT_STYLEA(0, "FontSize", obj.fontSize);//设置字体大小，单位pt
      // }
      // if (obj.textAlign) {
      //   LODOP.SET_PRINT_STYLEA(0, "Alignment", (obj.textAlign == "center") ? 2 : (obj.textAlign == "left" ? 1 : 3));//设置对齐方式
      // }
      // LODOP.SET_PRINT_STYLEA(0, "FontName", "微软雅黑");//设置字体
      // if (obj.bold) {
      //   LODOP.SET_PRINT_STYLEA(0, "Bold", obj.bold ? 1 : 0);//字体加粗
      // }
    } else if (obj.type == '图片') {
      const img = "<img border='0' src='" + obj.value + "'/>"
      LODOP.ADD_PRINT_IMAGE((obj.y), (obj.x), (obj.width), (obj.height), img)
      LODOP.SET_PRINT_STYLEA(0, 'Stretch', 1)// (可变形)扩展缩放模式
    } else if (obj.type == '条形码') {
      LODOP.ADD_PRINT_BARCODE((obj.y), (obj.x), (obj.width), (obj.height), '128B', obj.value)
      if (obj.Angle) {
        LODOP.SET_PRINT_STYLEA(0, 'Angle', obj.Angle)// 字体加粗
      }
    } else if (obj.type == '二维码') {
      LODOP.ADD_PRINT_BARCODE((obj.y), (obj.x), (obj.width), (obj.height), 'QRCode', obj.value)
    }
  }
}

export function lodopPrint(datas, template, taskName, printerName, callback) {
  LODOP = getLodop()
  if (LODOP == null) return false
  const width = template.width
  const height = template.height
  const backgroundImage = template.backgroundImage
  LODOP.PRINT_INITA('0mm', '0mm', width + 'mm', height + 'mm', taskName)
  LODOP.SET_PRINT_PAGESIZE(0, width + 'mm', height + 'mm', 'CreateCustomPage')
  if (backgroundImage) {
    LODOP.ADD_PRINT_SETUP_BKIMG("<img border='0'  src='" + backgroundImage + "'/>")
    LODOP.SET_SHOW_MODE('BKIMG_IN_PREVIEW', 1)
    LODOP.SET_SHOW_MODE('BKIMG_LEFT', 0)
    LODOP.SET_SHOW_MODE('BKIMG_TOP', 0)
  }
  for (let i = 0; i < datas.length; i++) {
    lodopNewPage(datas[i], template)
    if ((i + 1) % 30 == 0 || i == datas.length - 1) {
      LODOP.SET_PRINTER_INDEXA(printerName)
      LODOP.PRINT()
      LODOP.SET_PRINT_PAGESIZE(0, width + 'mm', height + 'mm', 'CreateCustomPage')
    }
  }
  if (callback) {
    callback()
  }
}

export function lodopPreview(datas, template, taskName) {
  LODOP = getLodop()
  if (LODOP == null) return
  const width = template.width
  const height = template.height
  const backgroundImage = template.backgroundImage
  LODOP.PRINT_INITA('0mm', '0mm', width + 'mm', height + 'mm', taskName)
  LODOP.SET_PRINT_PAGESIZE(0, width + 'mm', height + 'mm', 'CreateCustomPage')
  if (backgroundImage) {
    LODOP.ADD_PRINT_SETUP_BKIMG("<img border='0'  src='" + backgroundImage + "'/>")
    LODOP.SET_SHOW_MODE('BKIMG_IN_PREVIEW', 1)
    LODOP.SET_SHOW_MODE('BKIMG_LEFT', 0)
    LODOP.SET_SHOW_MODE('BKIMG_TOP', 0)
  }
  for (let i = 0; i < datas.length; i++) {
    lodopNewPage(datas[i], template)
  }
  /* 隐藏设置按钮 */
  LODOP.SET_SHOW_MODE('HIDE_PBUTTIN_PREVIEW', true)
  LODOP.SET_SHOW_MODE('HIDE_SBUTTIN_PREVIEW', true)
  /* 打印完自动关闭窗口 */
  LODOP.SET_PRINT_MODE('AUTO_CLOSE_PREWINDOW', true)
  LODOP.PREVIEW()
}

/**
 * 发起打印
 * @param datas 打印数据
 * @param template 打印模板
 * @param taskName 打印名称
 * @param mode 打印模式 - PREVIEW -打印预览, PRINT - 直接打印
 */
export function lodopDesignPreview(datas, template, taskName, mode = 'PREVIEW') {
  console.log('start print')
  LODOP = getLodop()
  if (LODOP == null) return
  // template = template || datas[0].printTemplate.content
  LODOP.PRINT_INITA('')
  for (let i = 0; i < datas.length; i++) {
    const printTemplate = datas[i].printTemplate.content
    const backgroundImage = printTemplate.backgroundImage
    const width = printTemplate.width
    const height = printTemplate.height
    LODOP.SET_PRINT_PAGESIZE(0, width + 'mm', height + 'mm', 'CreateCustomPage')
    if (backgroundImage) {
      LODOP.ADD_PRINT_SETUP_BKIMG("<img border='0'  src='" + backgroundImage + "'/>")
      LODOP.SET_SHOW_MODE('BKIMG_IN_PREVIEW', 1)
      LODOP.SET_SHOW_MODE('BKIMG_LEFT', 0)
      LODOP.SET_SHOW_MODE('BKIMG_TOP', 0)
    }
    // 统一配置总打印数
    datas[i].totalNumber = datas.length
    // 统一配置当前打印数
    datas[i].printNumber = i + 1
    lodopNewPage(datas[i], printTemplate)
  }
  // template = template || datas[0].printTemplate.content
  // var width = template.width;
  // var height = template.height;
  // var backgroundImage = template.backgroundImage;
  // LODOP.PRINT_INITA("0mm", "0mm", width + "mm", height + "mm", taskName);
  // LODOP.SET_PRINT_PAGESIZE(0, width + "mm", height + "mm", "CreateCustomPage");
  // if (backgroundImage) {
  //   LODOP.ADD_PRINT_SETUP_BKIMG("<img border='0'  src='" +  backgroundImage + "'/>");
  //   LODOP.SET_SHOW_MODE("BKIMG_IN_PREVIEW", 1);
  //   LODOP.SET_SHOW_MODE("BKIMG_LEFT", 0);
  //   LODOP.SET_SHOW_MODE("BKIMG_TOP", 0);
  // }
  // for (var i = 0; i < datas.length; i++) {
  //   // 统一配置总打印数
  //   datas[i].totalNumber = datas.length
  //   // 统一配置当前打印数
  //   datas[i].printNumber = i + 1
  //   lodopNewPage(datas[i],template);
  // }
  /* 打印完自动关闭窗口 */
  LODOP.SET_PRINT_MODE('AUTO_CLOSE_PREWINDOW', true)
  if (mode === 'PRINT_DESIGN') { // 打印设计
    LODOP.PRINT_DESIGN()
  } else if (mode === 'PRINT') { // 直接打印
    LODOP.PRINT()
  } else if (mode === 'PREVIEW') { // 打印预览
    LODOP.PREVIEW()
  }
}
